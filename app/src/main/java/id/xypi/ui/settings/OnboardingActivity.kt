package id.xypi.ui.settings

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import id.xypi.data.AccessibilityEnabledChecker
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.AppRepository
import id.xypi.data.gated
import id.xypi.data.hasUsageAccessPermission
import id.xypi.limit.CleanerAccessibilityService
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch

class OnboardingActivity : ComponentActivity() {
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
            val settingsLoaded by preferences.isSettingsLoaded.collectAsState()

            XypiFontScaleProvider(settings.fontSize) {
            XypiTheme {
                val lifecycleOwner = LocalLifecycleOwner.current

                val appRepository = remember { AppRepository.get(context) }
                val loadState by appRepository.loadState.collectAsState()

                var isDefaultLauncher by remember { mutableStateOf(checkDefaultLauncher()) }
                var usageGranted by remember { mutableStateOf(hasUsageAccessPermission()) }
                var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
                var notificationsGranted by remember { mutableStateOf(hasNotificationPermission()) }
                var accessibilityGranted by remember {
                    mutableStateOf(isAccessibilityServiceEnabled(context))
                }

                fun refresh() {
                    isDefaultLauncher = checkDefaultLauncher()
                    usageGranted = hasUsageAccessPermission()
                    overlayGranted = Settings.canDrawOverlays(context)
                    notificationsGranted = hasNotificationPermission()
                    accessibilityGranted = isAccessibilityServiceEnabled(context)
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
                val defaultLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult(),
                ) { refresh() }

                fun requestDefault() {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val roleManager = getSystemService(RoleManager::class.java)
                        if (roleManager != null &&
                            roleManager.isRoleAvailable(RoleManager.ROLE_HOME)
                        ) {
                            try {
                                defaultLauncher.launch(
                                    roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME),
                                )
                                return
                            } catch (e: Exception) {
                                // Jatuh ke layar pengaturan Home bawaan.
                            }
                        }
                    }
                    try {
                        startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                    } catch (e: Exception) {
                        openFallbackSettings()
                    }
                }

                val uiLoadState = loadState.gated(settingsLoaded)
                val appsForUi = (uiLoadState as? AppLoadState.Loaded)?.apps ?: emptyList()
                val visibleApps = remember(appsForUi, settings.hiddenKeys) {
                    AppListLogic.visibleApps(appsForUi, settings.hiddenKeys)
                }

                OnboardingScreen(
                    apps = visibleApps,
                    customLabels = settings.customLabels,
                    isDefaultLauncher = isDefaultLauncher,
                    usageGranted = usageGranted,
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    accessibilityGranted = accessibilityGranted,
                    onRequestDefaultLauncher = { requestDefault() },
                    onUsagePermissionClick = { openUsageAccessSettings() },
                    onOverlayPermissionClick = { openOverlaySettings() },
                    onNotificationsPermissionClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onAccessibilityPermissionClick = { openAccessibilitySettings() },
                    onFinish = { favoriteKeys, disturbingKeys ->
                        lifecycleScope.launch {
                            preferences.replaceFavorites(favoriteKeys)
                            preferences.replaceDisturbing(disturbingKeys)
                            preferences.setOnboardingCompleted(true)
                            finish()
                        }
                    },
                    loadState = uiLoadState,
                    onRetryLoadApps = { appRepository.retryLoad() },
                )
            }
            }
        }
    }

    private fun checkDefaultLauncher(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java) ?: return false
            return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == packageName
    }
}

private fun isAccessibilityServiceEnabled(context: Context): Boolean =
    AccessibilityEnabledChecker.isEnabled(
        context,
        ComponentName(context, CleanerAccessibilityService::class.java),
    )

internal fun Context.hasNotificationPermission(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
}

internal fun Context.openUsageAccessSettings() {
    try {
        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    } catch (e: Exception) {
        openFallbackSettings()
    }
}

internal fun Context.openOverlaySettings() {
    try {
        startActivity(
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName"),
            ),
        )
    } catch (e: Exception) {
        openFallbackSettings()
    }
}

internal fun Context.openFallbackSettings() {
    try {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    } catch (e: Exception) {
        // Tidak ada layar pengaturan yang bisa dibuka.
    }
}
