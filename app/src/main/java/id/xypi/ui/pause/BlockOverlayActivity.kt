package id.xypi.ui.pause

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.lifecycleScope
import id.xypi.MainActivity
import id.xypi.data.DailyUsageRepository
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch

class BlockOverlayActivity : ComponentActivity() {
    companion object {
        const val EXTRA_PACKAGE_NAME = "id.xypi.extra.PACKAGE_NAME"
        const val EXTRA_APP_LABEL = "id.xypi.extra.APP_LABEL"
        const val EXTRA_USED_MINUTES = "id.xypi.extra.USED_MINUTES"
        const val EXTRA_LIMIT_MINUTES = "id.xypi.extra.LIMIT_MINUTES"
        const val EXTRA_BONUS_AVAILABLE = "id.xypi.extra.BONUS_AVAILABLE"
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
        setContent {
            XypiTheme {
                val dailyUsageRepository = remember {
                    DailyUsageRepository(applicationContext)
                }
                DisposableEffect(dailyUsageRepository) {
                    onDispose { dailyUsageRepository.close() }
                }
                BlockScreen(
                    appLabel = appLabel,
                    usedMinutes = usedMinutes,
                    limitMinutes = limitMinutes,
                    bonusAvailable = bonusAvailable,
                    onBack = {
                        startActivity(
                            Intent(this, MainActivity::class.java).addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP,
                            ),
                        )
                        finish()
                    },
                    onAddFiveMinutes = {
                        lifecycleScope.launch {
                            val granted = dailyUsageRepository.consumeBonus(packageName)
                            if (granted) finish()
                        }
                    },
                )
            }
        }
    }
}
