package id.xypi.data

import android.content.Context
import android.os.SystemClock
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import id.xypi.limit.LimitService
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// Segmen memakai SystemClock.elapsedRealtime() agar tahan perubahan jam dinding.
data class SessionState(val remainingMs: Long, val segmentStartedAtElapsedMs: Long? = null)

data class SessionSnapshot(
    val states: Map<String, SessionState> = emptyMap(),
    val loaded: Boolean = false,
)

object SessionLogic {
    fun remainingMs(
        state: SessionState,
        nowElapsedMs: Long,
        trustRunningSegment: Boolean = true,
    ): Long {
        val segmentStart = state.segmentStartedAtElapsedMs
        if (!trustRunningSegment || segmentStart == null) return state.remainingMs
        val elapsed = (nowElapsedMs - segmentStart).coerceAtLeast(0L)
        val cap = state.remainingMs.coerceAtLeast(0L)
        return (cap - elapsed).coerceIn(0L, cap)
    }

    fun isActive(
        state: SessionState?,
        nowElapsedMs: Long,
        trustRunningSegment: Boolean = true,
    ): Boolean = state != null && remainingMs(state, nowElapsedMs, trustRunningSegment) > 0L

    fun grantedMinutesMs(minutes: Int): Long = minutes.coerceIn(1, 120) * 60_000L

    fun started(state: SessionState, nowElapsedMs: Long): SessionState =
        if (state.segmentStartedAtElapsedMs == null) {
            state.copy(segmentStartedAtElapsedMs = nowElapsedMs)
        } else {
            state
        }

    fun paused(state: SessionState, nowElapsedMs: Long): SessionState =
        SessionState(remainingMs(state, nowElapsedMs), null)

    // Service mulai ulang: segmen yang tercatat berjalan tidak bisa dipercaya, sisa waktu dibekukan.
    fun normalizedOnServiceStart(state: SessionState): SessionState =
        if (state.segmentStartedAtElapsedMs == null) {
            state
        } else {
            state.copy(segmentStartedAtElapsedMs = null)
        }
}

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "sessions")

class SessionRepository(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sessionStatesKey = stringPreferencesKey("session_states_v2")
    private val legacySessionExpiriesKey = stringPreferencesKey("session_expiries")

    val sessions: StateFlow<SessionSnapshot> = appContext.sessionDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> SessionSnapshot(decodeStates(prefs, System.currentTimeMillis()), loaded = true) }
        .stateIn(scope, SharingStarted.Eagerly, SessionSnapshot())

    suspend fun grantMinutes(packageName: String, minutes: Int) {
        // A stored session only blocks a new grant while the service actively tracks it and
        // elapsed time remains; stale untracked sessions must not lock the picker forever.
        val tracking = LimitService.isTracking
        appContext.sessionDataStore.edit { prefs ->
            val nowElapsedMs = SystemClock.elapsedRealtime()
            val current = decodeStates(prefs, System.currentTimeMillis())
            val previous = current[packageName]
            if (tracking && previous != null &&
                SessionLogic.remainingMs(previous, nowElapsedMs, trustRunningSegment = true) > 0L
            ) {
                return@edit
            }
            val next = SessionState(SessionLogic.grantedMinutesMs(minutes), null)
            prefs[sessionStatesKey] = encodeStates(current + (packageName to next))
        }
    }

    suspend fun startSegment(packageName: String, nowElapsedMs: Long) {
        // shortcut: segmen yang masih berjalan saat service mati tetap dihitung dari timestamp lamanya (drift kecil saat process death), perbaiki bila terukur mengganggu.
        updateSession(packageName) { state ->
            if (state == null || state.segmentStartedAtElapsedMs != null ||
                SessionLogic.remainingMs(state, nowElapsedMs) <= 0L
            ) {
                state
            } else {
                SessionLogic.started(state, nowElapsedMs)
            }
        }
    }

    suspend fun pauseSegment(packageName: String, nowElapsedMs: Long) {
        updateSession(packageName) { state ->
            if (state == null || state.segmentStartedAtElapsedMs == null) {
                state
            } else {
                SessionLogic.paused(state, nowElapsedMs)
            }
        }
    }

    // Saat service mulai: bekukan sisa sesi yang punya segmen berjalan. Tidak membuat key v2 bila belum ada.
    suspend fun normalizeForServiceStart() {
        appContext.sessionDataStore.edit { prefs ->
            val encoded = prefs[sessionStatesKey] ?: return@edit
            val current = decodeStates(encoded)
            val normalized = current.mapValues { (_, state) ->
                SessionLogic.normalizedOnServiceStart(state)
            }
            if (normalized != current) {
                prefs[sessionStatesKey] = encodeStates(normalized)
            }
        }
    }

    private suspend fun updateSession(
        packageName: String,
        transform: (SessionState?) -> SessionState?,
    ) {
        appContext.sessionDataStore.edit { prefs ->
            val current = decodeStates(prefs, System.currentTimeMillis())
            val previous = current[packageName]
            val next = transform(previous)
            val updated = when {
                next == previous -> current
                next == null -> current - packageName
                else -> current + (packageName to next)
            }
            if (updated != current) {
                prefs[sessionStatesKey] = encodeStates(updated)
            }
        }
    }

    private fun decodeStates(prefs: Preferences, nowMs: Long): Map<String, SessionState> {
        val encoded = prefs[sessionStatesKey]
        if (encoded != null) return decodeStates(encoded)
        return DailyLimitLogic.decodeUsedMap(prefs[legacySessionExpiriesKey].orEmpty())
            .mapNotNull { (pkg, expiryMs) ->
                val remaining = expiryMs - nowMs
                if (remaining > 0L) pkg to SessionState(remaining, null) else null
            }
            .toMap()
    }

    private fun decodeStates(encoded: String): Map<String, SessionState> {
        if (encoded.isEmpty()) return emptyMap()
        return encoded.lineSequence().mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 3) return@mapNotNull null
            val pkg = parts[0]
            if (pkg.isEmpty()) return@mapNotNull null
            val remaining = parts[1].toLongOrNull() ?: return@mapNotNull null
            val segmentStart = parts[2].toLongOrNull() ?: return@mapNotNull null
            pkg to SessionState(
                remainingMs = remaining.coerceAtLeast(0L),
                segmentStartedAtElapsedMs = segmentStart.takeIf { it > 0L },
            )
        }.toMap()
    }

    private fun encodeStates(states: Map<String, SessionState>): String =
        states.entries.joinToString("\n") { (pkg, state) ->
            "$pkg\t${state.remainingMs}\t${state.segmentStartedAtElapsedMs ?: 0L}"
        }

    fun close() {
        scope.cancel()
    }
}
