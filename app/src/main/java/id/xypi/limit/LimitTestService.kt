package id.xypi.limit

import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.Process
import android.util.Log
import androidx.core.app.NotificationCompat
import id.xypi.MainActivity
import id.xypi.R
import id.xypi.ui.pause.BlockOverlayActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class LimitTestService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tracker = ForegroundStintTracker()
    private val labelCache = mutableMapOf<String, String>()

    override fun onCreate() {
        super.onCreate()
        isRunning = true

        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.t1_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply { setShowBadge(false) }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification = buildNotification(R.string.t1_notification_text)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // specialUse hanya dikenal API 34+; 29-33 tidak boleh mengirim tipe yang tak dimengerti sistem.
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
            startForeground(NOTIFICATION_ID, notification, type)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        appendLog(this, "SERVICE_STARTED pid=${Process.myPid()}")

        scope.launch {
            var permissionMissing: Boolean? = null
            var screenOff = false
            var lastCurrent: String? = null
            var pollCount = 0

            while (isActive) {
                pollCount++
                val now = System.currentTimeMillis()

                if (!hasUsageAccess()) {
                    if (permissionMissing != true) {
                        appendLog(this@LimitTestService, "USAGE_PERMISSION_MISSING")
                        notify(R.string.t1_notification_no_permission)
                        permissionMissing = true
                    }
                    tracker.onForeground(null, now)
                    lastCurrent = null
                    heartbeat(pollCount, null, false)
                    delay(POLL_MS)
                    continue
                }
                if (permissionMissing == true) {
                    permissionMissing = false
                    notify(R.string.t1_notification_text)
                }

                val interactive = getSystemService(PowerManager::class.java).isInteractive
                if (!interactive) {
                    if (!screenOff) {
                        appendLog(this@LimitTestService, "SCREEN_OFF")
                        screenOff = true
                    }
                    tracker.onForeground(null, now)
                    lastCurrent = null
                    heartbeat(pollCount, null, true)
                    delay(POLL_MS)
                    continue
                }
                screenOff = false

                val current = readForeground(now)
                if (current != lastCurrent) {
                    appendLog(this@LimitTestService, "FOREGROUND ${current ?: "null"}")
                    lastCurrent = current
                }

                if (tracker.onForeground(current, now) && current != null) {
                    showOverlay(current)
                }
                heartbeat(pollCount, current, true)
                delay(POLL_MS)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        scope.cancel()
        appendLog(this, "SERVICE_STOPPED")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun heartbeat(pollCount: Int, foreground: String?, usage: Boolean) {
        if (pollCount % 15 == 0) {
            appendLog(this, "HEARTBEAT foreground=${foreground ?: "null"} usage=$usage")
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

    private fun readForeground(now: Long): String? {
        val usageStats = getSystemService(android.app.usage.UsageStatsManager::class.java) ?: return null
        val usageEvents = usageStats.queryEvents(now - EVENT_LOOKBACK_MS, now)
        val events = mutableListOf<ForegroundEvent>()
        val event = android.app.usage.UsageEvents.Event()
        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            if (event.eventType == android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED) {
                events.add(ForegroundEvent(event.packageName, event.timeStamp))
            }
        }
        return ForegroundDetector.foregroundPackage(events, packageName)
    }

    private fun showOverlay(pkg: String) {
        val label = labelCache.getOrPut(pkg) {
            try {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
            } catch (e: PackageManager.NameNotFoundException) {
                pkg
            }
        }
        appendLog(this, "OVERLAY_REQUEST pkg=$pkg label=$label elapsedMs=60000+")
        try {
            val intent = Intent(this, BlockOverlayActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(BlockOverlayActivity.EXTRA_PACKAGE_NAME, pkg)
                .putExtra(BlockOverlayActivity.EXTRA_APP_LABEL, label)
            startActivity(intent)
        } catch (e: Exception) {
            appendLog(this, "OVERLAY_FAIL ${e.message}")
        }
    }

    private fun notify(textRes: Int) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification(textRes))
    }

    private fun buildNotification(textRes: Int): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, LimitTestService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(getString(R.string.t1_notification_title))
            .setContentText(getString(textRes))
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .addAction(0, getString(R.string.t1_stop_service), stopIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "t1_limit_test"
        private const val POLL_MS = 2_000L
        private const val EVENT_LOOKBACK_MS = 5 * 60_000L
        private val TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        private val logLock = Any()

        const val ACTION_STOP = "id.xypi.action.STOP_T1"
        const val NOTIFICATION_ID = 1001

        @Volatile
        var isRunning: Boolean = false
            private set

        @JvmStatic
        fun appendLog(context: Context, line: String) {
            Log.d("XypiT1", line)
            val stamped = "${LocalDateTime.now().format(TIME_FORMAT)} $line\n"
            synchronized(logLock) {
                try {
                    File(context.filesDir, "t1-log.txt").appendText(stamped)
                } catch (e: Exception) {
                    Log.d("XypiT1", "LOG_FAIL ${e.message}")
                }
            }
        }
    }
}
