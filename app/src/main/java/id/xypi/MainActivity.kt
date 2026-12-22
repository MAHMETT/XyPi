package id.xypi

import android.app.AppOpsManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.xypi.data.AppRepository
import id.xypi.limit.LimitTestService
import id.xypi.ui.home.HomeScreen
import id.xypi.ui.settings.TestControlScreen
import id.xypi.ui.theme.XypiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XypiTheme {
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current

                val appRepository = remember { AppRepository(context).also { it.start() } }
                DisposableEffect(appRepository) {
                    onDispose { appRepository.close() }
                }
                val apps by appRepository.apps.collectAsState()

                var usageGranted by remember { mutableStateOf(hasUsageAccess()) }
                var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
                var notificationsGranted by remember { mutableStateOf(hasNotificationPermission()) }
                var serviceRunning by remember { mutableStateOf(LimitTestService.isRunning) }

                fun refresh() {
                    usageGranted = hasUsageAccess()
                    overlayGranted = Settings.canDrawOverlays(context)
                    notificationsGranted = hasNotificationPermission()
                    serviceRunning = LimitTestService.isRunning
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

                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.fillMaxSize()) {
                        HomeScreen(Modifier.weight(1f))
                        TestControlScreen(
                            usageGranted = usageGranted,
                            overlayGranted = overlayGranted,
                            notificationsGranted = notificationsGranted,
                            serviceRunning = serviceRunning,
                            onUsagePermissionClick = {
                                val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                                try {
                                    startActivity(intent)
                                } catch (e: Exception) {
                                    startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                            },
                            onOverlayPermissionClick = {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:$packageName"),
                                )
                                try {
                                    startActivity(intent)
                                } catch (e: Exception) {
                                    startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                            },
                            onNotificationsPermissionClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            onToggleServiceClick = {
                                if (serviceRunning) {
                                    LimitTestService.appendLog(context, "TOGGLE_STOP")
                                    stopService(Intent(context, LimitTestService::class.java))
                                    serviceRunning = false
                                } else {
                                    LimitTestService.appendLog(context, "TOGGLE_START")
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !notificationsGranted
                                    ) {
                                        notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    ContextCompat.startForegroundService(
                                        context,
                                        Intent(context, LimitTestService::class.java),
                                    )
                                    serviceRunning = true
                                }
                            },
                            modifier = Modifier,
                        )
                    }
                }
            }
        }
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = getSystemService(AppOpsManager::class.java) ?: return false
        val uid = Process.myUid()
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, uid, packageName)
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, uid, packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }
}
