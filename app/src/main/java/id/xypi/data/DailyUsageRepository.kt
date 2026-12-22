package id.xypi.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private val Context.dailyUsageDataStore: DataStore<Preferences> by preferencesDataStore(name = "daily_usage")

class DailyUsageRepository(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val dailyDateKey = stringPreferencesKey("daily_date")
    private val dailyUsedKey = stringPreferencesKey("daily_used")
    private val dailyBonusKey = stringSetPreferencesKey("daily_bonus")

    val todayState: StateFlow<DailyUsageState> = appContext.dailyUsageDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> DailyLimitLogic.rolledOver(stateFrom(prefs), todayString()) }
        .stateIn(scope, SharingStarted.Eagerly, DailyUsageState(todayString()))

    private fun todayString(): String = LocalDate.now().toString()

    private fun stateFrom(prefs: Preferences): DailyUsageState = DailyUsageState(
        date = prefs[dailyDateKey].orEmpty(),
        usedSecondsByPackage = DailyLimitLogic.decodeUsedMap(prefs[dailyUsedKey].orEmpty()),
        bonusUsedPackages = prefs[dailyBonusKey].orEmpty(),
    )

    private fun writeState(prefs: MutablePreferences, state: DailyUsageState) {
        prefs[dailyDateKey] = state.date
        prefs[dailyUsedKey] = DailyLimitLogic.encodeUsedMap(state.usedSecondsByPackage)
        prefs[dailyBonusKey] = state.bonusUsedPackages
    }

    fun close() {
        scope.cancel()
    }

    suspend fun addUsedSeconds(deltaByPackage: Map<String, Long>) {
        appContext.dailyUsageDataStore.edit { prefs ->
            val state = DailyLimitLogic.rolledOver(stateFrom(prefs), todayString())
            val updated = DailyLimitLogic.credit(state, deltaByPackage)
            writeState(prefs, updated)
        }
    }

    suspend fun consumeBonus(packageName: String): Boolean {
        var consumed = false
        appContext.dailyUsageDataStore.edit { prefs ->
            val state = DailyLimitLogic.rolledOver(stateFrom(prefs), todayString())
            val updated = DailyLimitLogic.consumeBonus(state, packageName)
            if (updated != null) {
                consumed = true
                writeState(prefs, updated)
            } else {
                writeState(prefs, state)
            }
        }
        return consumed
    }
}
