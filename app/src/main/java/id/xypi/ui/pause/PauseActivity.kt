package id.xypi.ui.pause

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import id.xypi.data.AppEntry
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.AppRepository
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch

class PauseActivity : ComponentActivity() {
    companion object {
        const val EXTRA_PACKAGE_NAME = "id.xypi.extra.PACKAGE_NAME"
        const val EXTRA_CLASS_NAME = "id.xypi.extra.CLASS_NAME"
        const val EXTRA_PROFILE_KEY = "id.xypi.extra.PROFILE_KEY"
        const val EXTRA_APP_LABEL = "id.xypi.extra.APP_LABEL"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        val className = intent.getStringExtra(EXTRA_CLASS_NAME).orEmpty()
        val profileKey = intent.getStringExtra(EXTRA_PROFILE_KEY).orEmpty()
        val appLabel = intent.getStringExtra(EXTRA_APP_LABEL)
            ?.takeIf { it.isNotBlank() }
            ?: packageName.ifBlank { "aplikasi" }
        setContent {
            XypiTheme {
                val context = LocalContext.current
                val targetEntry = remember {
                    AppEntry(
                        packageName = packageName,
                        className = className,
                        label = appLabel,
                        profileKey = profileKey,
                    )
                }
                val appRepository = remember { AppRepository(context).also { it.start() } }
                DisposableEffect(appRepository) {
                    onDispose { appRepository.close() }
                }
                val preferences = remember { AppPreferencesRepository(context) }
                DisposableEffect(preferences) {
                    onDispose { preferences.close() }
                }
                val settings by preferences.settings.collectAsState()
                PauseScreen(
                    appLabel = appLabel,
                    durationSeconds = settings.pauseDurationSeconds,
                    onOpen = {
                        lifecycleScope.launch {
                            appRepository.launchAppAndWait(targetEntry)
                            finish()
                        }
                    },
                    onCancel = { finish() },
                )
            }
        }
    }
}
