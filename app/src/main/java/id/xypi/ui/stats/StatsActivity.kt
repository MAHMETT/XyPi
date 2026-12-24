package id.xypi.ui.stats

import android.os.Bundle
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
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.UsageRange
import id.xypi.data.UsageStatsLogic
import id.xypi.data.UsageStatsRepository
import id.xypi.data.UsageStatsSummary
import id.xypi.data.UserAppSettingsLogic
import id.xypi.data.hasUsageAccessPermission
import id.xypi.ui.settings.openUsageAccessSettings
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme

class StatsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val preferences = remember { AppPreferencesRepository(context) }
            val statsRepository = remember { UsageStatsRepository(context) }
            DisposableEffect(preferences) {
                onDispose { preferences.close() }
            }
            val settings by preferences.settings.collectAsState()

            XypiFontScaleProvider(settings.fontSize) {
                XypiTheme {
                    val lifecycleOwner = LocalLifecycleOwner.current
                    var hasUsagePermission by remember {
                        mutableStateOf(context.hasUsageAccessPermission())
                    }
                    var range by remember { mutableStateOf(UsageRange.Last24Hours) }
                    var summary by remember { mutableStateOf<UsageStatsSummary?>(null) }
                    var loading by remember { mutableStateOf(false) }
                    var loadFailed by remember { mutableStateOf(false) }
                    var reloadTick by remember { mutableIntStateOf(0) }

                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                hasUsagePermission = context.hasUsageAccessPermission()
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    val disturbingPackages = remember(settings.disturbingKeys) {
                        UserAppSettingsLogic.disturbingPackageNames(settings.disturbingKeys)
                    }
                    val customLabels = settings.customLabels

                    LaunchedEffect(range, hasUsagePermission, disturbingPackages, customLabels, reloadTick) {
                        loadFailed = false
                        if (!hasUsagePermission) {
                            summary = null
                            loading = false
                            return@LaunchedEffect
                        }
                        loading = true
                        summary = try {
                            statsRepository.loadSummary(range, disturbingPackages, customLabels)
                        } catch (e: Exception) {
                            Log.w("XypiStats", "loadSummary failed", e)
                            loadFailed = true
                            null
                        }
                        loading = false
                    }

                    val disturbingPercent = summary?.let {
                        UsageStatsLogic.disturbingPercent(it.disturbingSeconds, it.totalSeconds)
                    } ?: 0

                    StatsScreen(
                        hasUsagePermission = hasUsagePermission,
                        loading = loading,
                        summary = summary,
                        range = range,
                        disturbingPercent = disturbingPercent,
                        onRangeSelected = { range = it },
                        onUsagePermissionClick = { context.openUsageAccessSettings() },
                        onBack = { finish() },
                        loadFailed = loadFailed,
                        onRetryLoad = { reloadTick++ },
                    )
                }
            }
        }
    }
}
