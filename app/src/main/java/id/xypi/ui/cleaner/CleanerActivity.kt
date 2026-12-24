package id.xypi.ui.cleaner

import android.os.Bundle
import android.os.Process
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.AppRepository
import id.xypi.data.CleanerListLogic
import id.xypi.data.CleanerRow
import id.xypi.data.StorageStatsRepository
import id.xypi.data.gated
import id.xypi.data.hasUsageAccessPermission
import id.xypi.ui.settings.openUsageAccessSettings
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CleanerActivity : ComponentActivity() {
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
                    val storageStatsRepository = remember { StorageStatsRepository(context) }

                    var usageGranted by remember {
                        mutableStateOf(context.hasUsageAccessPermission())
                    }
                    var computing by remember { mutableStateOf(false) }
                    var cacheByPackage by remember { mutableStateOf<Map<String, Long?>?>(null) }
                    var measuredPackages by remember { mutableStateOf<List<String>?>(null) }
                    var recomputeTick by remember { mutableIntStateOf(0) }

                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                usageGranted = context.hasUsageAccessPermission()
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    val uiLoadState = loadState.gated(settingsLoaded)
                    val appsForUi = (uiLoadState as? AppLoadState.Loaded)?.apps ?: emptyList()
                    // Profil utama = profil proses ini; AppRepository menyimpan user.toString().
                    val myProfileKey = remember { Process.myUserHandle().toString() }
                    val packagesToMeasure = remember(appsForUi, settings.hiddenKeys, myProfileKey) {
                        AppListLogic.visibleApps(appsForUi, settings.hiddenKeys)
                            .filter { it.profileKey == myProfileKey }
                            .map { it.packageName }
                            .distinct()
                    }

                    LaunchedEffect(usageGranted, packagesToMeasure, recomputeTick) {
                        if (!usageGranted) {
                            cacheByPackage = null
                            measuredPackages = null
                            computing = false
                            return@LaunchedEffect
                        }
                        computing = true
                        cacheByPackage = try {
                            storageStatsRepository.cacheBytesByPackage(packagesToMeasure)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.w("XypiCleaner", "cacheBytesByPackage failed", e)
                            null
                        }
                        measuredPackages = packagesToMeasure
                        computing = false
                    }

                    // Daftar paket berubah tetapi hasil ukur belum cocok: tetap di state menghitung, bukan gagal sesaat.
                    val measuring = computing || measuredPackages != packagesToMeasure

                    val cacheMap = cacheByPackage
                    val rows = remember(uiLoadState, settings.hiddenKeys, cacheMap, myProfileKey) {
                        val loaded = uiLoadState as? AppLoadState.Loaded
                        if (loaded == null) {
                            emptyList<CleanerRow>()
                        } else {
                            CleanerListLogic.cleanerRows(
                                apps = loaded.apps,
                                hiddenKeys = settings.hiddenKeys,
                                cacheByPackage = cacheMap ?: emptyMap(),
                                myProfileKey = myProfileKey,
                            )
                        }
                    }

                    CleanerScreen(
                        loadState = uiLoadState,
                        usageGranted = usageGranted,
                        computing = measuring,
                        rows = rows,
                        excludedKeys = settings.cleanerExcludedKeys,
                        customLabels = settings.customLabels,
                        onBack = { finish() },
                        onRetryLoadApps = { appRepository.retryLoad() },
                        onOpenUsageSettings = { context.openUsageAccessSettings() },
                        onRetryCompute = { recomputeTick++ },
                        onToggleExcluded = { entry ->
                            lifecycleScope.launch { preferences.toggleCleanerExcluded(entry) }
                        },
                    )
                }
            }
        }
    }
}
