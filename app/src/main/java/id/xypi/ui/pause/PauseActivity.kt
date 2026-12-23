package id.xypi.ui.pause

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import id.xypi.MainActivity
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.AppRepository
import id.xypi.data.SessionRepository
import id.xypi.limit.LimitService
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch

class PauseActivity : ComponentActivity() {
    companion object {
        const val EXTRA_PACKAGE_NAME = "id.xypi.extra.PACKAGE_NAME"
        const val EXTRA_CLASS_NAME = "id.xypi.extra.CLASS_NAME"
        const val EXTRA_PROFILE_KEY = "id.xypi.extra.PROFILE_KEY"
        const val EXTRA_APP_LABEL = "id.xypi.extra.APP_LABEL"
        const val EXTRA_OPEN_TARGET = "id.xypi.extra.OPEN_TARGET"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        enableEdgeToEdge()
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        val className = intent.getStringExtra(EXTRA_CLASS_NAME).orEmpty()
        val profileKey = intent.getStringExtra(EXTRA_PROFILE_KEY).orEmpty()
        val appLabel = intent.getStringExtra(EXTRA_APP_LABEL)
            ?.takeIf { it.isNotBlank() }
            ?: packageName.ifBlank { getString(R.string.common_app_fallback) }
        val openTarget = intent.getBooleanExtra(EXTRA_OPEN_TARGET, false)
        setContent {
            val context = LocalContext.current
            val preferences = remember { AppPreferencesRepository(context) }
            DisposableEffect(preferences) {
                onDispose { preferences.close() }
            }
            val settings by preferences.settings.collectAsState()
            XypiFontScaleProvider(settings.fontSize) {
            XypiTheme {
                val targetEntry = remember {
                    AppEntry(
                        packageName = packageName,
                        className = className,
                        label = appLabel,
                        profileKey = profileKey,
                    )
                }
                val appRepository = remember { AppRepository.get(context) }
                val sessionRepository = remember { SessionRepository(context) }
                DisposableEffect(sessionRepository) {
                    onDispose { sessionRepository.close() }
                }
                Box(Modifier.fillMaxSize()) {
                    PauseScreen(
                        appLabel = appLabel,
                        onChoose = { minutes ->
                            lifecycleScope.launch {
                                sessionRepository.grantMinutes(packageName, minutes)
                                if (!LimitService.isRunning) {
                                    LimitService.start(context)
                                }
                                if (openTarget) {
                                    appRepository.launchAppAndWait(targetEntry)
                                }
                                finish()
                            }
                        },
                        onCancel = {
                            if (!openTarget) {
                                startActivity(
                                    Intent(this@PauseActivity, MainActivity::class.java).addFlags(
                                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TOP,
                                    ),
                                )
                            }
                            finish()
                        },
                    )
                }
            }
            }
        }
    }
}
