package id.xypi

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.AppRepository
import id.xypi.data.SessionLogic
import id.xypi.data.SessionRepository
import id.xypi.data.UserAppSettingsLogic
import id.xypi.data.gated
import id.xypi.limit.ExemptPackages
import id.xypi.limit.LimitService
import id.xypi.ui.cleaner.CleanerActivity
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.drawer.AppDrawerScreen
import id.xypi.ui.home.AppContextMenuSheet
import id.xypi.ui.home.RenameDialog
import id.xypi.ui.pause.BlockOverlayActivity
import id.xypi.ui.pause.PauseActivity
import id.xypi.ui.settings.OnboardingActivity
import id.xypi.ui.settings.SettingsActivity
import id.xypi.ui.stats.StatsActivity
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.launch

private const val OPEN_ENTRY_DEBOUNCE_MS = 600L

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XypiTheme {
                val context = LocalContext.current
                val appRepository = remember { AppRepository.get(context) }
                val loadState by appRepository.loadState.collectAsState()

                val preferences = remember { AppPreferencesRepository(context) }
                DisposableEffect(preferences) {
                    onDispose { preferences.close() }
                }
                val settings by preferences.settings.collectAsState()
                val settingsLoaded by preferences.isSettingsLoaded.collectAsState()

                val sessionRepository = remember { SessionRepository(context) }
                DisposableEffect(sessionRepository) {
                    onDispose { sessionRepository.close() }
                }
                val sessions by sessionRepository.sessions.collectAsState()

                // Nomor darurat/telepon bisa berubah saat pengguna mengganti aplikasi telepon.
                var defaultDialerPackage by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) {
                    defaultDialerPackage = ExemptPackages.defaultDialerPackage(context)
                }
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            defaultDialerPackage = ExemptPackages.defaultDialerPackage(context)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                // Penanda TTFD untuk Macrobenchmark: selesai setelah daftar benar-benar tampil. Tanpa efek visual.
                var fullyDrawnReported by remember { mutableStateOf(false) }
                LaunchedEffect(loadState, settingsLoaded) {
                    if (!fullyDrawnReported && settingsLoaded &&
                        loadState is AppLoadState.Loaded && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    ) {
                        fullyDrawnReported = true
                        reportFullyDrawn()
                    }
                }
                var onboardingLaunched by remember { mutableStateOf(false) }
                LaunchedEffect(settingsLoaded, settings.onboardingCompleted) {
                    if (settingsLoaded && !settings.onboardingCompleted && !onboardingLaunched) {
                        onboardingLaunched = true
                        context.startActivity(Intent(context, OnboardingActivity::class.java))
                    }
                }
                val customLabels = settings.customLabels
                val disturbingPackages = remember(settings.disturbingKeys) {
                    UserAppSettingsLogic.disturbingPackageNames(settings.disturbingKeys)
                }
                val uiLoadState = loadState.gated(settingsLoaded)
                val appsForUi = (uiLoadState as? AppLoadState.Loaded)?.apps ?: emptyList()
                val visibleApps = remember(appsForUi, settings) {
                    AppListLogic.visibleApps(appsForUi, settings.hiddenKeys)
                }
                val hiddenApps = remember(appsForUi, settings) {
                    appsForUi.filter { it.identityKey() in settings.hiddenKeys }
                }
                val favorites = remember(appsForUi, settings) {
                    settings.favoriteKeys
                        .mapNotNull { key -> visibleApps.find { it.identityKey() == key } }
                        .take(AppPreferencesRepository.MAX_FAVORITES)
                }
                val scope = rememberCoroutineScope()
                var menuEntry by remember { mutableStateOf<AppEntry?>(null) }
                var renameEntry by remember { mutableStateOf<AppEntry?>(null) }
                var lastOpenEntryElapsedMs by remember { mutableStateOf(0L) }

                fun openEntry(entry: AppEntry) {
                    val tapElapsedMs = SystemClock.elapsedRealtime()
                    if (tapElapsedMs - lastOpenEntryElapsedMs < OPEN_ENTRY_DEBOUNCE_MS) return
                    if (!settingsLoaded) return
                    val snapshot = sessions
                    val isExempt = ExemptPackages.isExempt(
                        entry.packageName,
                        context.packageName,
                        defaultDialerPackage,
                    )
                    val isDisturbing = entry.packageName in disturbingPackages
                    if (!snapshot.loaded && (!isDisturbing || isExempt)) return
                    lastOpenEntryElapsedMs = tapElapsedMs

                    if (isExempt) {
                        appRepository.launchApp(entry)
                        return
                    }
                    if (!isDisturbing) {
                        appRepository.launchApp(entry)
                        return
                    }
                    val nowElapsedMs = SystemClock.elapsedRealtime()
                    val trustRunningSegment = LimitService.isTracking
                    val state = if (snapshot.loaded) snapshot.states[entry.packageName] else null
                    val displayLabel = AppListLogic.displayLabel(entry, customLabels)
                    when {
                        state == null -> {
                            val intent = Intent(context, PauseActivity::class.java).apply {
                                putExtra(PauseActivity.EXTRA_PACKAGE_NAME, entry.packageName)
                                putExtra(PauseActivity.EXTRA_CLASS_NAME, entry.className)
                                putExtra(PauseActivity.EXTRA_PROFILE_KEY, entry.profileKey)
                                putExtra(PauseActivity.EXTRA_APP_LABEL, displayLabel)
                                putExtra(PauseActivity.EXTRA_OPEN_TARGET, true)
                            }
                            context.startActivity(intent)
                        }
                        trustRunningSegment &&
                            SessionLogic.isActive(state, nowElapsedMs, trustRunningSegment) -> {
                            appRepository.launchApp(entry)
                        }
                        else -> {
                            val intent = Intent(context, BlockOverlayActivity::class.java).apply {
                                putExtra(BlockOverlayActivity.EXTRA_PACKAGE_NAME, entry.packageName)
                                putExtra(BlockOverlayActivity.EXTRA_APP_LABEL, displayLabel)
                                putExtra(BlockOverlayActivity.EXTRA_FROM_DRAWER, true)
                                putExtra(PauseActivity.EXTRA_CLASS_NAME, entry.className)
                                putExtra(PauseActivity.EXTRA_PROFILE_KEY, entry.profileKey)
                            }
                            context.startActivity(intent)
                        }
                    }
                }

                XypiFontScaleProvider(settings.fontSize) {
                // BackHandler kosong menelan back di akar launcher agar tidak finish lalu diluncurkan ulang sistem (kedip close/open).
                BackHandler(enabled = true) { }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppDrawerScreen(
                        apps = visibleApps,
                        favorites = favorites,
                        hiddenApps = hiddenApps,
                        customLabels = customLabels,
                        loadState = uiLoadState,
                        onRetryLoadApps = { appRepository.retryLoad() },
                        onAppClick = { openEntry(it) },
                        onAppLongPress = { menuEntry = it },
                        onOpenSettings = {
                            context.startActivity(Intent(context, SettingsActivity::class.java))
                        },
                        showSearchBar = settings.showSearchBar,
                        onOpenStats = {
                            startActivity(Intent(this, StatsActivity::class.java))
                        },
                        onOpenCleaner = {
                            startActivity(Intent(this, CleanerActivity::class.java))
                        },
                        modifier = Modifier.fillMaxSize(),
                        railSide = if (settings.railSide == "left") {
                            AlphabetRailSide.Left
                        } else {
                            AlphabetRailSide.Right
                        },
                    )
                    menuEntry?.let { entry ->
                        val isFavorite = entry.identityKey() in settings.favoriteKeys
                        AppContextMenuSheet(
                            displayLabel = AppListLogic.displayLabel(entry, customLabels),
                            isFavorite = isFavorite,
                            favoriteActionEnabled = isFavorite ||
                                settings.favoriteKeys.size < AppPreferencesRepository.MAX_FAVORITES,
                            isDisturbing = entry.packageName in disturbingPackages,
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
