package id.xypi.ui.cleaner

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.os.Environment
import android.os.Process
import android.os.StatFs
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import id.xypi.R
import id.xypi.data.AccessibilityEnabledChecker
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.AppRepository
import id.xypi.data.CleanerAutomationLogic
import id.xypi.data.CleanerListLogic
import id.xypi.data.CleanerRow
import id.xypi.data.StorageStatsRepository
import id.xypi.data.gated
import id.xypi.data.hasUsageAccessPermission
import id.xypi.limit.CleanerAccessibilityService
import id.xypi.limit.CleanerRunCoordinator
import id.xypi.limit.CleanerRunResult
import id.xypi.limit.CleanerRunState
import id.xypi.limit.CleanerRunStatus
import id.xypi.limit.cleanedTotalBytes
import id.xypi.ui.settings.openAccessibilitySettings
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
                    val runState by CleanerRunCoordinator.state.collectAsState()

                    var usageGranted by remember {
                        mutableStateOf(context.hasUsageAccessPermission())
                    }
                    var accessibilityEnabled by remember {
                        mutableStateOf(isAccessibilityEnabled(context))
                    }
                    var computing by remember { mutableStateOf(false) }
                    var cacheByPackage by remember { mutableStateOf<Map<String, Long?>?>(null) }
                    var measuredPackages by remember { mutableStateOf<List<String>?>(null) }
                    var recomputeTick by remember { mutableIntStateOf(0) }
                    var resumeTick by remember { mutableIntStateOf(0) }
                    var showPermissionModal by rememberSaveable { mutableStateOf(false) }
                    var pendingStart by rememberSaveable { mutableStateOf(false) }
                    var runTotal by rememberSaveable { mutableIntStateOf(0) }
                    var doneStats by remember { mutableStateOf<CleanerDoneStats?>(null) }
                    var consumedFinished by remember { mutableStateOf<List<CleanerRunResult>?>(null) }

                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                usageGranted = context.hasUsageAccessPermission()
                                accessibilityEnabled = isAccessibilityEnabled(context)
                                // Jeda takeover dideteksi service (layar pindah ke aplikasi lain); kembali ke cleaner
                                // adalah persinggahan normal antar-aplikasi, jadi tidak menjeda. Pengguna menghentikan lewat Hentikan.
                                resumeTick++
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

                    // Service yang membuka Info aplikasi target pertama dan setiap target berikutnya.
                    fun startRun() {
                        val baseRows = rows
                        if (baseRows.isEmpty()) return
                        lifecycleScope.launch {
                            val packages = baseRows
                                .filter { CleanerListLogic.isCleanable(it, settings.cleanerExcludedKeys) }
                                .map { it.entry.packageName }
                                .distinct()
                            val fresh = if (packages.isEmpty()) {
                                emptyMap()
                            } else {
                                try {
                                    storageStatsRepository.cacheBytesByPackage(packages)
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Log.w("XypiCleaner", "refresh cacheBytesByPackage failed", e)
                                    emptyMap()
                                }
                            }
                            if (fresh.isNotEmpty()) {
                                cacheByPackage = cacheByPackage?.let { it + fresh } ?: fresh
                            }
                            val refreshedRows = baseRows.map { row ->
                                if (row.entry.packageName in fresh) {
                                    row.copy(cacheBytes = fresh[row.entry.packageName])
                                } else {
                                    row
                                }
                            }
                            val queue = CleanerAutomationLogic.buildRunQueue(
                                refreshedRows,
                                settings.cleanerExcludedKeys,
                            )
                            if (queue.isEmpty()) return@launch
                            runTotal = queue.size
                            CleanerRunCoordinator.start(queue)
                        }
                    }

                    LaunchedEffect(resumeTick) {
                        if (resumeTick == 0) return@LaunchedEffect
                        val state = CleanerRunCoordinator.state.value
                        when {
                            pendingStart && accessibilityEnabled && state is CleanerRunState.Idle -> {
                                pendingStart = false
                                startRun()
                            }
                            pendingStart && !accessibilityEnabled -> pendingStart = false
                            // Interrupted sengaja tidak auto-start: izin aktif lagi saat kembali
                            // hanya mereset dan menghitung ulang; pengguna menekan Bersihkan lagi.
                            accessibilityEnabled && state is CleanerRunState.Interrupted -> {
                                CleanerRunCoordinator.reset()
                                recomputeTick++
                            }
                        }
                    }

                    LaunchedEffect(runState) {
                        when (val state = runState) {
                            is CleanerRunState.Finished -> {
                                if (consumedFinished !== state.results) {
                                    consumedFinished = state.results
                                    doneStats = computeDoneStats(state.results)
                                }
                            }
                            is CleanerRunState.Stopped -> {
                                // Stop sengaja tanpa modal (lean terkonfirmasi).
                                CleanerRunCoordinator.reset()
                                recomputeTick++
                            }
                            else -> Unit
                        }
                    }

                    val interruptedText = when (val state = runState) {
                        is CleanerRunState.Interrupted -> {
                            val done = state.resultsSoFar.count {
                                it.status != CleanerRunStatus.UNKNOWN
                            }
                            pluralStringResource(
                                R.plurals.cleaner_access_interrupted,
                                runTotal,
                                done,
                                runTotal,
                            )
                        }
                        else -> null
                    }

                    CleanerScreen(
                        loadState = uiLoadState,
                        usageGranted = usageGranted,
                        computing = measuring,
                        rows = rows,
                        excludedKeys = settings.cleanerExcludedKeys,
                        customLabels = settings.customLabels,
                        runState = runState,
                        permissionModalVisible = showPermissionModal ||
                            runState is CleanerRunState.Interrupted,
                        interruptedText = interruptedText,
                        doneStats = doneStats,
                        onBack = { finish() },
                        onRetryLoadApps = { appRepository.retryLoad() },
                        onOpenUsageSettings = { context.openUsageAccessSettings() },
                        onRetryCompute = { recomputeTick++ },
                        onToggleExcluded = { entry ->
                            lifecycleScope.launch { preferences.toggleCleanerExcluded(entry) }
                        },
                        onCleanClick = {
                            if (accessibilityEnabled) {
                                startRun()
                            } else {
                                showPermissionModal = true
                            }
                        },
                        onPauseRun = { CleanerRunCoordinator.pauseByTakeover() },
                        onStopRun = { CleanerRunCoordinator.stop() },
                        onResumeRun = { CleanerRunCoordinator.resume() },
                        onPermissionConfirm = {
                            if (CleanerRunCoordinator.state.value is CleanerRunState.Interrupted) {
                                context.openAccessibilitySettings()
                            } else {
                                showPermissionModal = false
                                pendingStart = true
                                context.openAccessibilitySettings()
                            }
                        },
                        onPermissionDismiss = {
                            if (CleanerRunCoordinator.state.value is CleanerRunState.Interrupted) {
                                CleanerRunCoordinator.reset()
                                recomputeTick++
                            } else {
                                showPermissionModal = false
                            }
                        },
                        onDoneDismiss = {
                            doneStats = null
                            CleanerRunCoordinator.reset()
                            recomputeTick++
                        },
                    )
                }
            }
        }
    }
}

private fun isAccessibilityEnabled(context: Context): Boolean =
    AccessibilityEnabledChecker.isEnabled(
        context,
        ComponentName(context, CleanerAccessibilityService::class.java),
    )

private fun computeDoneStats(results: List<CleanerRunResult>): CleanerDoneStats {
    val freeBytes = try {
        StatFs(Environment.getDataDirectory().path).availableBytes
    } catch (e: Exception) {
        null
    }
    return CleanerDoneStats(
        cleanedBytes = cleanedTotalBytes(results),
        freeBytes = freeBytes,
        partialCount = results.size - results.count { it.status == CleanerRunStatus.VERIFIED_TAP },
        totalCount = results.size,
    )
}
