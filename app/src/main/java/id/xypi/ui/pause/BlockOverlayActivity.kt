package id.xypi.ui.pause

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import id.xypi.MainActivity
import id.xypi.data.AppPreferencesRepository
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme

class BlockOverlayActivity : ComponentActivity() {
    companion object {
        const val EXTRA_PACKAGE_NAME = "id.xypi.extra.PACKAGE_NAME"
        const val EXTRA_APP_LABEL = "id.xypi.extra.APP_LABEL"
        const val EXTRA_FROM_DRAWER = "id.xypi.extra.FROM_DRAWER"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        enableEdgeToEdge()
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        val appLabel = intent.getStringExtra(EXTRA_APP_LABEL)
            ?.takeIf { it.isNotBlank() }
            ?: packageName.ifBlank { "aplikasi" }
        val className = intent.getStringExtra(PauseActivity.EXTRA_CLASS_NAME).orEmpty()
        val profileKey = intent.getStringExtra(PauseActivity.EXTRA_PROFILE_KEY).orEmpty()
        val fromDrawer = intent.getBooleanExtra(EXTRA_FROM_DRAWER, false)
        setContent {
            val preferences = remember { AppPreferencesRepository(applicationContext) }
            DisposableEffect(preferences) {
                onDispose { preferences.close() }
            }
            val settings by preferences.settings.collectAsState()
            XypiFontScaleProvider(settings.fontSize) {
            XypiTheme {
                val leaveOverlay: () -> Unit = {
                    if (!fromDrawer) {
                        startActivity(
                            Intent(this@BlockOverlayActivity, MainActivity::class.java).addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP,
                            ),
                        )
                    }
                    finish()
                }
                BackHandler { leaveOverlay() }
                Box(Modifier.fillMaxSize()) {
                    BlockScreen(
                        appLabel = appLabel,
                        onExtend = {
                            startActivity(
                                Intent(this@BlockOverlayActivity, PauseActivity::class.java)
                                    .putExtra(PauseActivity.EXTRA_PACKAGE_NAME, packageName)
                                    .putExtra(PauseActivity.EXTRA_APP_LABEL, appLabel)
                                    .putExtra(PauseActivity.EXTRA_CLASS_NAME, className)
                                    .putExtra(PauseActivity.EXTRA_PROFILE_KEY, profileKey)
                                    .putExtra(
                                        PauseActivity.EXTRA_OPEN_TARGET,
                                        fromDrawer || className.isNotBlank(),
                                    ),
                            )
                            finish()
                        },
                        onExit = leaveOverlay,
                    )
                }
            }
            }
        }
    }
}
