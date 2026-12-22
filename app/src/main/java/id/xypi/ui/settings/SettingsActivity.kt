package id.xypi.ui.settings

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.AppRepository
import id.xypi.limit.LimitService
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val preferences = remember { AppPreferencesRepository(context) }
            DisposableEffect(preferences) {
                onDispose { preferences.close() }
            }
            val settings by preferences.settings.collectAsState()

            XypiFontScaleProvider(settings.fontSize) {
            XypiTheme {
                val lifecycleOwner = LocalLifecycleOwner.current

                val appRepository = remember { AppRepository(context).also { it.start() } }
                DisposableEffect(appRepository) {
                    onDispose { appRepository.close() }
                }
                val loadState by appRepository.loadState.collectAsState()

                var usageGranted by remember { mutableStateOf(hasUsageAccessPermission()) }
                var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
                var notificationsGranted by remember { mutableStateOf(hasNotificationPermission()) }
                var serviceRunning by remember { mutableStateOf(LimitService.isRunning) }

                fun refresh() {
                    usageGranted = hasUsageAccessPermission()
                    overlayGranted = Settings.canDrawOverlays(context)
                    notificationsGranted = hasNotificationPermission()
                    serviceRunning = LimitService.isRunning
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) refresh()
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                val notificationLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission(),
                ) { refresh() }

                val appsForUi = (loadState as? AppLoadState.Loaded)?.apps ?: emptyList()
                val hiddenKeys = settings.hiddenKeys
                val visibleApps = remember(appsForUi, hiddenKeys) {
                    AppListLogic.visibleApps(appsForUi, hiddenKeys)
                }
                val hiddenApps = remember(appsForUi, hiddenKeys) {
                    appsForUi.filter { it.identityKey() in hiddenKeys }
                }

                SettingsScreen(
                    usageGranted = usageGranted,
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    serviceRunning = serviceRunning,
                    apps = visibleApps,
                    hiddenApps = hiddenApps,
                    disturbingKeys = settings.disturbingKeys,
                    railSide = if (settings.railSide == "left") {
                        AlphabetRailSide.Left
                    } else {
                        AlphabetRailSide.Right
                    },
                    fontSize = settings.fontSize,
                    customLabels = settings.customLabels,
                    onUsagePermissionClick = { openUsageAccessSettings() },
                    onOverlayPermissionClick = { openOverlaySettings() },
                    onNotificationsPermissionClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onToggleServiceClick = {
                        if (serviceRunning) {
                            LimitService.appendLog(context, "TOGGLE_STOP")
                            stopService(Intent(context, LimitService::class.java))
                            serviceRunning = false
                        } else {
                            LimitService.appendLog(context, "TOGGLE_START")
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !notificationsGranted
                            ) {
                                notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            }
                            ContextCompat.startForegroundService(
                                context,
                                Intent(context, LimitService::class.java),
                            )
                            serviceRunning = true
                        }
                    },
                    onToggleLimitActive = { entry ->
                        lifecycleScope.launch { preferences.toggleDisturbing(entry) }
                    },
                    onRailSideChange = { side ->
                        lifecycleScope.launch {
                            preferences.setRailSide(
                                if (side == AlphabetRailSide.Left) "left" else "right",
                            )
                        }
                    },
                    onFontSizeChange = { option ->
                        lifecycleScope.launch { preferences.setFontSizeOption(option) }
                    },
                    onUnhide = { entry ->
                        lifecycleScope.launch { preferences.setHidden(entry, false) }
                    },
                    onBack = { finish() },
                    showSearchBar = settings.showSearchBar,
                    onToggleSearchBar = {
                        lifecycleScope.launch {
                            preferences.setShowSearchBar(!settings.showSearchBar)
                        }
                    },
                    loadState = loadState,
                    onRetryLoadApps = { appRepository.retryLoad() },
                )
            }
            }
        }
    }
}
