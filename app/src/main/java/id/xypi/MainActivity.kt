package id.xypi

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.AppRepository
import id.xypi.data.DailyLimitLogic
import id.xypi.data.DailyUsageRepository
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.drawer.AppDrawerScreen
import id.xypi.ui.home.AppContextMenuSheet
import id.xypi.ui.home.HomeScreen
import id.xypi.ui.home.RenameDialog
import id.xypi.ui.pause.BlockOverlayActivity
import id.xypi.ui.pause.PauseActivity
import id.xypi.ui.settings.OnboardingActivity
import id.xypi.ui.settings.SettingsActivity
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XypiTheme {
                val context = LocalContext.current
                val appRepository = remember { AppRepository(context).also { it.start() } }
                DisposableEffect(appRepository) {
                    onDispose { appRepository.close() }
                }
                val apps by appRepository.apps.collectAsState()

                val preferences = remember { AppPreferencesRepository(context) }
                DisposableEffect(preferences) {
                    onDispose { preferences.close() }
                }
                val settings by preferences.settings.collectAsState()
                val settingsLoaded by preferences.isSettingsLoaded.collectAsState()
                val dailyUsageRepository = remember { DailyUsageRepository(context) }
                DisposableEffect(dailyUsageRepository) {
                    onDispose { dailyUsageRepository.close() }
                }
                val dailyState by dailyUsageRepository.todayState.collectAsState()
                var onboardingLaunched by remember { mutableStateOf(false) }
                LaunchedEffect(settingsLoaded, settings.onboardingCompleted) {
                    if (settingsLoaded && !settings.onboardingCompleted && !onboardingLaunched) {
                        onboardingLaunched = true
                        context.startActivity(Intent(context, OnboardingActivity::class.java))
                    }
                }
                val customLabels = settings.customLabels
                val favorites = remember(apps, settings) {
                    settings.favoriteKeys
                        .mapNotNull { key -> apps.find { it.identityKey() == key } }
                        .take(AppPreferencesRepository.MAX_FAVORITES)
                }
                val visibleApps = remember(apps, settings) {
                    AppListLogic.visibleApps(apps, settings.hiddenKeys)
                }
                val scope = rememberCoroutineScope()
                var showDrawer by remember { mutableStateOf(false) }
                var menuEntry by remember { mutableStateOf<AppEntry?>(null) }
                var renameEntry by remember { mutableStateOf<AppEntry?>(null) }

                fun openEntry(entry: AppEntry) {
                    if (entry.identityKey() in settings.disturbingKeys) {
                        val displayLabel = AppListLogic.displayLabel(entry, customLabels)
                        val pkg = entry.packageName
                        // shortcut: pending service (≤30 dtk) belum terlihat di snapshot; diterima.
                        val used = dailyState.usedSecondsByPackage[pkg] ?: 0L
                        val limit = settings.limits[pkg]
                        val bonus = pkg in dailyState.bonusUsedPackages
                        if (DailyLimitLogic.shouldBlock(used, limit, bonus)) {
                            val intent = Intent(context, BlockOverlayActivity::class.java).apply {
                                putExtra(BlockOverlayActivity.EXTRA_MODE, "daily")
                                putExtra(BlockOverlayActivity.EXTRA_PACKAGE_NAME, pkg)
                                putExtra(BlockOverlayActivity.EXTRA_APP_LABEL, displayLabel)
                                putExtra(BlockOverlayActivity.EXTRA_USED_MINUTES, (used / 60).toInt())
                                putExtra(
                                    BlockOverlayActivity.EXTRA_LIMIT_MINUTES,
                                    DailyLimitLogic.effectiveLimitMinutes(limit, bonus)!!,
                                )
                                putExtra(BlockOverlayActivity.EXTRA_BONUS_AVAILABLE, !bonus)
                            }
                            context.startActivity(intent)
                        } else {
                            val intent = Intent(context, PauseActivity::class.java).apply {
                                putExtra(PauseActivity.EXTRA_PACKAGE_NAME, entry.packageName)
                                putExtra(PauseActivity.EXTRA_CLASS_NAME, entry.className)
                                putExtra(PauseActivity.EXTRA_PROFILE_KEY, entry.profileKey)
                                putExtra(PauseActivity.EXTRA_APP_LABEL, displayLabel)
                                putExtra(PauseActivity.EXTRA_OPEN_TARGET, true)
                            }
                            context.startActivity(intent)
                        }
                    } else {
                        appRepository.launchApp(entry)
                    }
                }

                XypiFontScaleProvider(settings.fontSize) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize()) {
                    if (showDrawer) {
                        BackHandler { showDrawer = false }
                        AppDrawerScreen(
                            apps = visibleApps,
                            customLabels = customLabels,
                            onAppClick = { openEntry(it) },
                            onAppLongPress = { menuEntry = it },
                            modifier = Modifier.fillMaxSize(),
                            railSide = if (settings.railSide == "left") {
                                AlphabetRailSide.Left
                            } else {
                                AlphabetRailSide.Right
                            },
                        )
                    } else {
                    Column(Modifier.fillMaxSize()) {
                        HomeScreen(
                            favorites = favorites,
                            customLabels = customLabels,
                            onFavoriteClick = { openEntry(it) },
                            onFavoriteLongPress = { menuEntry = it },
                            onSwipeUp = { showDrawer = true },
                            onOpenSettings = {
                                context.startActivity(Intent(context, SettingsActivity::class.java))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    }
                    menuEntry?.let { entry ->
                        val isFavorite = entry.identityKey() in settings.favoriteKeys
                        AppContextMenuSheet(
                            displayLabel = AppListLogic.displayLabel(entry, customLabels),
                            isFavorite = isFavorite,
                            favoriteActionEnabled = isFavorite ||
                                settings.favoriteKeys.size < AppPreferencesRepository.MAX_FAVORITES,
                            isDisturbing = entry.identityKey() in settings.disturbingKeys,
                            onToggleFavorite = {
                                scope.launch { preferences.toggleFavorite(entry) }
                                menuEntry = null
                            },
                            onRenameClick = {
                                menuEntry = null
                                renameEntry = entry
                            },
                            onHideClick = {
                                scope.launch { preferences.setHidden(entry, true) }
                                menuEntry = null
                            },
                            onToggleDisturbing = {
                                scope.launch { preferences.toggleDisturbing(entry) }
                                menuEntry = null
                            },
                            onAppInfoClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${entry.packageName}"),
                                )
                                try {
                                    startActivity(intent)
                                } catch (e: Exception) {
                                    startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                                menuEntry = null
                            },
                            onDismiss = { menuEntry = null },
                            modifier = Modifier,
                        )
                    }
                    renameEntry?.let { entry ->
                        RenameDialog(
                            initialLabel = AppListLogic.displayLabel(entry, customLabels),
                            onSave = { label ->
                                scope.launch { preferences.setCustomLabel(entry, label) }
                                renameEntry = null
                            },
                            onDismiss = { renameEntry = null },
                            modifier = Modifier,
                        )
                    }
                    }
                }
                }
            }
        }
    }
}
