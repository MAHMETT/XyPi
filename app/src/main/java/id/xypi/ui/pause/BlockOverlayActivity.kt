package id.xypi.ui.pause

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.lifecycleScope
import id.xypi.MainActivity
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.DailyUsageRepository
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch

class BlockOverlayActivity : ComponentActivity() {
    companion object {
        const val EXTRA_PACKAGE_NAME = "id.xypi.extra.PACKAGE_NAME"
        const val EXTRA_APP_LABEL = "id.xypi.extra.APP_LABEL"
        const val EXTRA_USED_MINUTES = "id.xypi.extra.USED_MINUTES"
        const val EXTRA_LIMIT_MINUTES = "id.xypi.extra.LIMIT_MINUTES"
        const val EXTRA_BONUS_AVAILABLE = "id.xypi.extra.BONUS_AVAILABLE"
        const val EXTRA_MODE = "id.xypi.extra.MODE"
        const val MODE_DAILY = "daily"
        const val MODE_SESSION = "session"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        val appLabel = intent.getStringExtra(EXTRA_APP_LABEL)
            ?.takeIf { it.isNotBlank() }
            ?: packageName.ifBlank { "aplikasi" }
        val usedMinutes = intent.getIntExtra(EXTRA_USED_MINUTES, 0)
        val limitMinutes = intent.getIntExtra(EXTRA_LIMIT_MINUTES, 0)
        val bonusAvailable = intent.getBooleanExtra(EXTRA_BONUS_AVAILABLE, false)
        val mode = if (intent.getStringExtra(EXTRA_MODE) == MODE_SESSION) {
            BlockShowMode.SessionExpired
        } else {
            BlockShowMode.DailyLimit
        }
        setContent {
            val preferences = remember { AppPreferencesRepository(applicationContext) }
            DisposableEffect(preferences) {
                onDispose { preferences.close() }
            }
            val settings by preferences.settings.collectAsState()
            XypiFontScaleProvider(settings.fontSize) {
            XypiTheme {
                val dailyUsageRepository = remember {
                    DailyUsageRepository(applicationContext)
                }
                DisposableEffect(dailyUsageRepository) {
                    onDispose { dailyUsageRepository.close() }
                }
                val leaveOverlay: () -> Unit = {
                    startActivity(
                        Intent(this@BlockOverlayActivity, MainActivity::class.java).addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP,
                        ),
                    )
                    finish()
                }
                BackHandler { leaveOverlay() }
                BlockScreen(
                    appLabel = appLabel,
                    usedMinutes = usedMinutes,
                    limitMinutes = limitMinutes,
                    bonusAvailable = bonusAvailable,
                    onBack = leaveOverlay,
                    onAddFiveMinutes = {
                        lifecycleScope.launch {
                            val granted = dailyUsageRepository.consumeBonus(packageName)
                            if (granted) finish()
                        }
                    },
                    onExtend = {
                        startActivity(
                            Intent(this, PauseActivity::class.java)
                                .putExtra(PauseActivity.EXTRA_PACKAGE_NAME, packageName)
                                .putExtra(PauseActivity.EXTRA_APP_LABEL, appLabel)
                                .putExtra(PauseActivity.EXTRA_CLASS_NAME, "")
                                .putExtra(PauseActivity.EXTRA_PROFILE_KEY, "")
                                .putExtra(PauseActivity.EXTRA_OPEN_TARGET, false),
                        )
                        finish()
                    },
                    mode = mode,
                )
            }
            }
        }
    }
}
