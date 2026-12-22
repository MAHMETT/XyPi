package id.xypi.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class UserAppSettings(
    val favoriteKeys: List<String> = emptyList(),
    val hiddenKeys: Set<String> = emptySet(),
    val disturbingKeys: Set<String> = emptySet(),
    val customLabels: Map<String, String> = emptyMap(),
    val pauseDurationSeconds: Int = 5,
    val limits: Map<String, Int> = emptyMap(),
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_app_settings")

class AppPreferencesRepository(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val favoriteKeysKey = stringPreferencesKey("favorite_keys")
    private val hiddenKeysKey = stringSetPreferencesKey("hidden_keys")
    private val disturbingKeysKey = stringSetPreferencesKey("disturbing_keys")
    private val customLabelsKey = stringPreferencesKey("custom_labels")
    private val pauseDurationSecondsKey = intPreferencesKey("pause_duration_seconds")
    private val appLimitsKey = stringPreferencesKey("app_limits")

    val settings: StateFlow<UserAppSettings> = appContext.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> prefs.toUserSettings() }
        .stateIn(scope, SharingStarted.Eagerly, UserAppSettings())

    private fun Preferences.toUserSettings(): UserAppSettings = UserAppSettings(
        favoriteKeys = this[favoriteKeysKey]?.split("\n")?.filter { it.isNotBlank() } ?: emptyList(),
        hiddenKeys = this[hiddenKeysKey].orEmpty(),
        disturbingKeys = this[disturbingKeysKey].orEmpty(),
        customLabels = UserAppSettingsLogic.decodeCustomLabels(this[customLabelsKey].orEmpty()),
        pauseDurationSeconds = UserAppSettingsLogic.normalizedPauseDuration(
            this[pauseDurationSecondsKey] ?: 5,
        ),
        limits = UserAppSettingsLogic.decodeLimitMap(this[appLimitsKey].orEmpty()),
    )

    fun close() {
        scope.cancel()
    }

    suspend fun toggleFavorite(entry: AppEntry): Boolean {
        val key = entry.identityKey()
        var changed = false
        appContext.dataStore.edit { prefs ->
            val current = prefs[favoriteKeysKey]?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
            val updated = UserAppSettingsLogic.toggledFavorite(current, key, MAX_FAVORITES)
            if (updated != null) {
                prefs[favoriteKeysKey] = updated.joinToString("\n")
                changed = true
            }
        }
        return changed
    }

    suspend fun setHidden(entry: AppEntry, hidden: Boolean) {
        val key = entry.identityKey()
        appContext.dataStore.edit { prefs ->
            val current = prefs.toUserSettings()
            val updated = UserAppSettingsLogic.withHidden(current, key, hidden)
            prefs[favoriteKeysKey] = updated.favoriteKeys.joinToString("\n")
            prefs[hiddenKeysKey] = updated.hiddenKeys
        }
    }

    suspend fun toggleDisturbing(entry: AppEntry) {
        val key = entry.identityKey()
        appContext.dataStore.edit { prefs ->
            val current = prefs[disturbingKeysKey].orEmpty()
            prefs[disturbingKeysKey] = if (key in current) current - key else current + key
        }
    }

    suspend fun setCustomLabel(entry: AppEntry, rawLabel: String) {
        val key = entry.identityKey()
        appContext.dataStore.edit { prefs ->
            val labels = UserAppSettingsLogic.decodeCustomLabels(prefs[customLabelsKey].orEmpty()).toMutableMap()
            val clean = UserAppSettingsLogic.sanitizedLabel(rawLabel)
            if (clean.isEmpty()) labels.remove(key) else labels[key] = clean
            prefs[customLabelsKey] = UserAppSettingsLogic.encodeCustomLabels(labels)
        }
    }

    suspend fun setPauseDurationSeconds(seconds: Int) {
        appContext.dataStore.edit { prefs ->
            prefs[pauseDurationSecondsKey] = UserAppSettingsLogic.normalizedPauseDuration(seconds)
        }
    }

    suspend fun setLimitMinutes(packageName: String, minutes: Int?) {
        appContext.dataStore.edit { prefs ->
            val limits = UserAppSettingsLogic.decodeLimitMap(prefs[appLimitsKey].orEmpty()).toMutableMap()
            if (minutes == null || minutes <= 0) {
                limits.remove(packageName)
            } else {
                limits[packageName] = minutes.coerceIn(1, 1440)
            }
            prefs[appLimitsKey] = UserAppSettingsLogic.encodeLimitMap(limits)
        }
    }

    companion object {
        const val MAX_FAVORITES = 7
    }
}
