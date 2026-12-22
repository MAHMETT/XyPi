package id.xypi.limit

import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.Process
import android.telecom.TelecomManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import id.xypi.MainActivity
import id.xypi.R
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.SessionLogic
import id.xypi.data.SessionRepository
import id.xypi.data.SessionState
import id.xypi.data.UserAppSettings
import id.xypi.ui.pause.BlockOverlayActivity
import id.xypi.ui.pause.PauseActivity
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LimitService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var preferencesRepository: AppPreferencesRepository
    private lateinit var sessionRepository: SessionRepository
    private val labelCache = mutableMapOf<String, String>()

    @Volatile
    private var settings: UserAppSettings = UserAppSettings()

    @Volatile
    private var sessions: Map<String, SessionState> = emptyMap()

    private var defaultDialerPackage: String? = null

    // Token bangun dari ACTION_SCREEN_ON; loop tidur di sini saat layar mati (tanpa polling).
    private val screenWake = Channel<Unit>(Channel.CONFLATED)
    private val screenOnReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            screenWake.trySend(Unit)
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        preferencesRepository = AppPreferencesRepository(this)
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

        ContextCompat.registerReceiver(
            this,
            screenOnReceiver,
            IntentFilter(Intent.ACTION_SCREEN_ON),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        scope.launch {
            preferencesRepository.settings.collect { settings = it }
        }
        scope.launch {
            sessionRepository.sessions.collect { sessions = it }
        }

        scope.launch {
            var permissionMissing: Boolean? = null
            var screenOff = false
            var lastForeground: String? = null
            var shownSessionForPackage: String? = null
            var pollCount = 0

            while (isActive) {
                pollCount++
                val now = System.currentTimeMillis()

                // Layar mati: jangan polling sama sekali; tidur sampai ACTION_SCREEN_ON.
                val interactive = getSystemService(PowerManager::class.java).isInteractive
                if (!interactive) {
                    if (!screenOff) {
                        appendLog(this@LimitService, "SCREEN_OFF")
                        lastForeground?.let { prev ->
                            if (sessions[prev]?.segmentStartedAtMs != null) {
                                sessionRepository.pauseSegment(prev, now)
                            }
                        }
                        screenOff = true
                    }
                    shownSessionForPackage = null
                    lastForeground = null
                    while (screenWake.tryReceive().isSuccess) {
                        // Buang token lama agar tidak langsung bangun di suspend berikutnya.
                    }
                    screenWake.receive()
                    screenOff = false
                    continue
                }
                screenOff = false

                if (!hasUsageAccess()) {
                    if (permissionMissing != true) {
                        appendLog(this@LimitService, "USAGE_PERMISSION_MISSING")
                        notify(R.string.limit_notification_no_permission)
                        permissionMissing = true
                    }
                    shownSessionForPackage = null
                    lastForeground = null
                    heartbeat(pollCount, null, false)
                    delay(POLL_MS)
                    continue
                }
                if (permissionMissing == true) {
                    permissionMissing = false
                    notify(R.string.limit_notification_text)
                }

                // Tanpa aplikasi pengganggu terpasang tidak ada yang perlu dipantau.
                val reading = if (settings.disturbingKeys.isEmpty()) null else readForeground(now)
                val current = when {
                    reading == null -> null
                    reading.second -> reading.first
                    else -> lastForeground
                }
                if (current != lastForeground) {
                    appendLog(this@LimitService, "FOREGROUND ${current ?: "null"}")
                    lastForeground?.let { prev ->
                        if (sessions[prev]?.segmentStartedAtMs != null) {
                            sessionRepository.pauseSegment(prev, now)
                        }
                    }
                    shownSessionForPackage = null
                    lastForeground = current
                }

                // Segmen berjalan hanya dihitung selama aplikasi pengganggu benar-benar di depan.
                val state = current?.let { sessions[it] }
                if (current != null && !exemptPackage(current) && isDisturbing(current) &&
                    state != null && state.segmentStartedAtMs == null &&
                    SessionLogic.remainingMs(state, now) > 0L
                ) {
                    sessionRepository.startSegment(current, now)
                }

                if (current != null && !exemptPackage(current) && isDisturbing(current) &&
                    shownSessionForPackage != current
                ) {
                    if (state == null) {
                        shownSessionForPackage = current
                        val label = labelFor(current)
                        appendLog(
                            this@LimitService,
                            "SESSION_REQUIRED pkg=$current label=$label alasan=belumAda",
                        )
                        try {
                            val intent = Intent(
                                this@LimitService,
                                PauseActivity::class.java,
                            )
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                .putExtra(PauseActivity.EXTRA_PACKAGE_NAME, current)
                                .putExtra(PauseActivity.EXTRA_APP_LABEL, label)
                                .putExtra(PauseActivity.EXTRA_CLASS_NAME, "")
                                .putExtra(PauseActivity.EXTRA_PROFILE_KEY, "")
                                .putExtra(PauseActivity.EXTRA_OPEN_TARGET, false)
                            startActivity(intent)
                        } catch (e: Exception) {
                            appendLog(this@LimitService, "OVERLAY_FAIL ${e.message}")
                        }
                    } else if (SessionLogic.remainingMs(state, now) == 0L) {
                        sessionRepository.pauseSegment(current, now)
                        shownSessionForPackage = current
                        val label = labelFor(current)
                        appendLog(
                            this@LimitService,
                            "SESSION_REQUIRED pkg=$current label=$label alasan=berakhir",
                        )
                        try {
                            val intent = Intent(
                                this@LimitService,
                                BlockOverlayActivity::class.java,
                            )
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                .putExtra(BlockOverlayActivity.EXTRA_PACKAGE_NAME, current)
                                .putExtra(BlockOverlayActivity.EXTRA_APP_LABEL, label)
                            startActivity(intent)
                        } catch (e: Exception) {
                            appendLog(this@LimitService, "OVERLAY_FAIL ${e.message}")
                        }
                    }
                }

                heartbeat(pollCount, current, true)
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
        unregisterReceiver(screenOnReceiver)
        scope.cancel()
        preferencesRepository.close()
        sessionRepository.close()
        appendLog(this, "SERVICE_STOPPED")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun heartbeat(pollCount: Int, foreground: String?, usage: Boolean) {
        if (pollCount % 15 == 0) {
            appendLog(
                this,
                "HEARTBEAT foreground=${foreground ?: "null"} usage=$usage",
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

    private fun readForeground(now: Long): Pair<String?, Boolean> {
        val usageStats = getSystemService(android.app.usage.UsageStatsManager::class.java)
            ?: return null to false
        val usageEvents = usageStats.queryEvents(now - EVENT_LOOKBACK_MS, now)
        val events = mutableListOf<ForegroundEvent>()
        val event = android.app.usage.UsageEvents.Event()
        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            if (event.eventType == android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED) {
                events.add(ForegroundEvent(event.packageName, event.timeStamp))
            }
        }
        if (events.isEmpty()) return null to false
        return ForegroundDetector.foregroundPackage(events, packageName) to true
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
