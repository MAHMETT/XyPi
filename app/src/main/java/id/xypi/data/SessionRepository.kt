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

object SessionExpiryLogic {
    fun isActive(expiryMs: Long?, nowMs: Long): Boolean = expiryMs != null && expiryMs > nowMs

    fun expiryFrom(nowMs: Long, minutes: Int): Long = nowMs + minutes.coerceIn(1, 120) * 60_000L
}

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "sessions")

class SessionRepository(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sessionExpiriesKey = stringPreferencesKey("session_expiries")

    val sessions: StateFlow<Map<String, Long>> = appContext.sessionDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> DailyLimitLogic.decodeUsedMap(prefs[sessionExpiriesKey].orEmpty()) }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    suspend fun grantMinutes(packageName: String, minutes: Int): Long {
        val expiry = SessionExpiryLogic.expiryFrom(System.currentTimeMillis(), minutes)
        appContext.sessionDataStore.edit { prefs ->
            val updated = DailyLimitLogic.decodeUsedMap(prefs[sessionExpiriesKey].orEmpty()).toMutableMap()
            updated[packageName] = expiry
            prefs[sessionExpiriesKey] = DailyLimitLogic.encodeUsedMap(updated)
        }
        return expiry
    }

    fun close() {
        scope.cancel()
    }
}
