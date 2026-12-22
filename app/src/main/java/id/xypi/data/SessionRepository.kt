package id.xypi.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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

data class SessionState(val remainingMs: Long, val segmentStartedAtMs: Long? = null)

object SessionLogic {
    fun remainingMs(state: SessionState, nowMs: Long): Long {
        val segmentStart = state.segmentStartedAtMs ?: return state.remainingMs
        return (state.remainingMs - (nowMs - segmentStart)).coerceAtLeast(0L)
    }

    fun isActive(state: SessionState?, nowMs: Long): Boolean =
        state != null && remainingMs(state, nowMs) > 0L

    fun grantedMinutesMs(minutes: Int): Long = minutes.coerceIn(1, 120) * 60_000L

    fun started(state: SessionState, nowMs: Long): SessionState =
        if (state.segmentStartedAtMs == null) state.copy(segmentStartedAtMs = nowMs) else state

    fun paused(state: SessionState, nowMs: Long): SessionState =
        SessionState(remainingMs(state, nowMs), null)
}

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "sessions")

class SessionRepository(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sessionStatesKey = stringPreferencesKey("session_states_v2")
    private val legacySessionExpiriesKey = stringPreferencesKey("session_expiries")

    val sessions: StateFlow<Map<String, SessionState>> = appContext.sessionDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> decodeStates(prefs, System.currentTimeMillis()) }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    suspend fun grantMinutes(packageName: String, minutes: Int) {
        updateSession(packageName) { SessionState(SessionLogic.grantedMinutesMs(minutes), null) }
    }

    suspend fun startSegment(packageName: String, nowMs: Long) {
        // shortcut: segmen yang masih berjalan saat service mati tetap dihitung dari timestamp lamanya (drift kecil saat process death), perbaiki bila terukur mengganggu.
        updateSession(packageName) { state ->
            if (state == null || state.segmentStartedAtMs != null ||
                SessionLogic.remainingMs(state, nowMs) <= 0L
            ) {
                state
            } else {
                SessionLogic.started(state, nowMs)
            }
        }
    }

    suspend fun pauseSegment(packageName: String, nowMs: Long) {
        updateSession(packageName) { state ->
            if (state == null || state.segmentStartedAtMs == null) {
                state
            } else {
                SessionLogic.paused(state, nowMs)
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
                segmentStartedAtMs = segmentStart.takeIf { it > 0L },
            )
        }.toMap()
    }

    private fun encodeStates(states: Map<String, SessionState>): String =
        states.entries.joinToString("\n") { (pkg, state) ->
            "$pkg\t${state.remainingMs}\t${state.segmentStartedAtMs ?: 0L}"
        }

    fun close() {
        scope.cancel()
    }
}
