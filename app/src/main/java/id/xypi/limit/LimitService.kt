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
import android.telecom.TelecomManager
import android.util.Log
import androidx.core.app.NotificationCompat
import id.xypi.MainActivity
import id.xypi.R
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.DailyLimitLogic
import id.xypi.data.DailyUsageRepository
import id.xypi.data.DailyUsageState
import id.xypi.data.SessionExpiryLogic
import id.xypi.data.SessionRepository
import id.xypi.data.UserAppSettings
import id.xypi.ui.pause.BlockOverlayActivity
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LimitService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var preferencesRepository: AppPreferencesRepository
    private lateinit var usageRepository: DailyUsageRepository
    private lateinit var sessionRepository: SessionRepository
    private val labelCache = mutableMapOf<String, String>()

    @Volatile
    private var settings: UserAppSettings = UserAppSettings()

    @Volatile
    private var todayState: DailyUsageState = DailyUsageState("")

    @Volatile
    private var sessions: Map<String, Long> = emptyMap()

    private var defaultDialerPackage: String? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        preferencesRepository = AppPreferencesRepository(this)
        usageRepository = DailyUsageRepository(this)
        sessionRepository = SessionRepository(this)
        defaultDialerPackage = try {
            getSystemService(TelecomManager::class.java)?.defaultDialerPackage
        } catch (e: Exception) {
            null
        }

        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.limit_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply { setShowBadge(false) }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification = buildNotification(R.string.limit_notification_text)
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
            preferencesRepository.settings.collect { settings = it }
        }
        scope.launch {
            usageRepository.todayState.collect { todayState = it }
        }
        scope.launch {
            sessionRepository.sessions.collect { sessions = it }
        }

        scope.launch {
            var permissionMissing: Boolean? = null
            var screenOff = false
            var lastForeground: String? = null
            var shownForPackage: String? = null
            var shownSessionForPackage: String? = null
            var pollCount = 0
            val pendingByPackage = mutableMapOf<String, Long>()
            var lastPollAt = System.currentTimeMillis()

            suspend fun flushPending() {
                if (pendingByPackage.isEmpty()) return
                val delta = pendingByPackage.toMap()
                pendingByPackage.clear()
                try {
                    usageRepository.addUsedSeconds(delta)
                } catch (e: Exception) {
                    appendLog(this@LimitService, "FLUSH_FAIL ${e.message}")
                }
            }

            while (isActive) {
                pollCount++
                val now = System.currentTimeMillis()

                if (!hasUsageAccess()) {
                    flushPending()
                    lastPollAt = now
                    if (permissionMissing != true) {
                        appendLog(this@LimitService, "USAGE_PERMISSION_MISSING")
                        notify(R.string.limit_notification_no_permission)
                        permissionMissing = true
                    }
                    shownForPackage = null
                    shownSessionForPackage = null
                    lastForeground = null
                    heartbeat(pollCount, null, false, 0L)
                    delay(POLL_MS)
                    continue
                }
                if (permissionMissing == true) {
                    permissionMissing = false
                    notify(R.string.limit_notification_text)
                }

                val interactive = getSystemService(PowerManager::class.java).isInteractive
                if (!interactive) {
                    flushPending()
                    lastPollAt = now
                    if (!screenOff) {
                        appendLog(this@LimitService, "SCREEN_OFF")
                        screenOff = true
                    }
                    shownForPackage = null
                    shownSessionForPackage = null
                    lastForeground = null
                    heartbeat(pollCount, null, true, 0L)
                    delay(POLL_MS)
                    continue
                }
                screenOff = false

                val current = readForeground(now)
                if (current != lastForeground) {
                    flushPending()
                    appendLog(this@LimitService, "FOREGROUND ${current ?: "null"}")
                    shownForPackage = null
                    shownSessionForPackage = null
                    lastForeground = current
                }

                if (current != null && !exemptPackage(current) && settings.limits.containsKey(current)) {
                    val deltaSec = ((now - lastPollAt) / 1000).coerceIn(0L, 10L)
                    if (deltaSec > 0) {
                        pendingByPackage[current] = (pendingByPackage[current] ?: 0L) + deltaSec
                    }
                }

                if (pollCount % 15 == 0) {
                    flushPending()
                }

                if (current != null && !exemptPackage(current)) {
                    val usedSec = (todayState.usedSecondsByPackage[current] ?: 0L) +
                        (pendingByPackage[current] ?: 0L)
                    val limit = settings.limits[current]
                    val bonusUsed = current in todayState.bonusUsedPackages
                    if (DailyLimitLogic.shouldBlock(usedSec, limit, bonusUsed)) {
                        if (shownForPackage != current) {
                            flushPending()
                            shownForPackage = current
                            val label = labelFor(current)
                            val limitMinutes = DailyLimitLogic.effectiveLimitMinutes(limit, bonusUsed)!!
                            appendLog(
                                this@LimitService,
                                "OVERLAY_REQUEST pkg=$current label=$label usedSec=$usedSec " +
                                    "limitMin=$limitMinutes bonus=$bonusUsed",
                            )
                            try {
                                val intent = Intent(this@LimitService, BlockOverlayActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    .putExtra(BlockOverlayActivity.EXTRA_MODE, "daily")
                                    .putExtra(BlockOverlayActivity.EXTRA_PACKAGE_NAME, current)
                                    .putExtra(BlockOverlayActivity.EXTRA_APP_LABEL, label)
                                    .putExtra(BlockOverlayActivity.EXTRA_USED_MINUTES, (usedSec / 60).toInt())
                                    .putExtra(BlockOverlayActivity.EXTRA_LIMIT_MINUTES, limitMinutes)
                                    .putExtra(BlockOverlayActivity.EXTRA_BONUS_AVAILABLE, !bonusUsed)
                                startActivity(intent)
                            } catch (e: Exception) {
                                appendLog(this@LimitService, "OVERLAY_FAIL ${e.message}")
                            }
                        }
                    } else if (isDisturbing(current) && shownSessionForPackage != current) {
                        val expiry = sessions[current]
                        if (!SessionExpiryLogic.isActive(expiry, now)) {
                            flushPending()
                            shownSessionForPackage = current
                            val label = labelFor(current)
                            val reason = if (expiry == null) "belumAda" else "berakhir"
                            appendLog(
                                this@LimitService,
                                "SESSION_REQUIRED pkg=$current label=$label alasan=$reason",
                            )
                            try {
                                val intent = Intent(
                                    this@LimitService,
                                    BlockOverlayActivity::class.java,
                                )
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    .putExtra(BlockOverlayActivity.EXTRA_MODE, "session")
                                    .putExtra(BlockOverlayActivity.EXTRA_PACKAGE_NAME, current)
                                    .putExtra(BlockOverlayActivity.EXTRA_APP_LABEL, label)
                                startActivity(intent)
                            } catch (e: Exception) {
                                appendLog(this@LimitService, "OVERLAY_FAIL ${e.message}")
                            }
                        }
                    }
                }

                val usedNow = current?.let {
                    (todayState.usedSecondsByPackage[it] ?: 0L) + (pendingByPackage[it] ?: 0L)
                } ?: 0L
                heartbeat(pollCount, current, true, usedNow)
                lastPollAt = now
                delay(POLL_MS)
            }
        }
    }

    private fun labelFor(pkg: String): String = labelCache.getOrPut(pkg) {
        try {
            packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(pkg, 0),
            ).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            pkg
        }
    }

    // disturbingKeys disimpan sebagai identityKey ("pkg/class/profile"); di sini hanya package yang diketahui.
    private fun isDisturbing(pkg: String): Boolean =
        settings.disturbingKeys.any { it == pkg || it.startsWith("$pkg/") }

    private fun exemptPackage(pkg: String): Boolean =
        pkg == packageName ||
            pkg == "com.android.settings" ||
            pkg == "com.android.incallui" ||
            pkg == "com.android.resolver" ||
            pkg == "com.android.systemui" ||
            pkg == defaultDialerPackage

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        scope.cancel()
        preferencesRepository.close()
        usageRepository.close()
        sessionRepository.close()
        appendLog(this, "SERVICE_STOPPED")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun heartbeat(pollCount: Int, foreground: String?, usage: Boolean, usedSec: Long) {
        if (pollCount % 15 == 0) {
            appendLog(
                this,
                "HEARTBEAT foreground=${foreground ?: "null"} usage=$usage usedSec=$usedSec",
            )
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
            Intent(this, LimitService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(getString(R.string.limit_notification_title))
            .setContentText(getString(textRes))
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .addAction(0, getString(R.string.limit_stop), stopIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "limit_monitor"
        private const val POLL_MS = 2_000L
        private const val EVENT_LOOKBACK_MS = 5 * 60_000L
        private val TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        private val logLock = Any()

        const val ACTION_STOP = "id.xypi.action.STOP_LIMIT"
        const val NOTIFICATION_ID = 1001

        @Volatile
        var isRunning: Boolean = false
            private set

        @JvmStatic
        fun appendLog(context: Context, line: String) {
            Log.d("XypiLimit", line)
            val stamped = "${LocalDateTime.now().format(TIME_FORMAT)} $line\n"
            synchronized(logLock) {
                try {
                    File(context.filesDir, "limit-log.txt").appendText(stamped)
                } catch (e: Exception) {
                    Log.d("XypiLimit", "LOG_FAIL ${e.message}")
                }
            }
        }
    }
}
