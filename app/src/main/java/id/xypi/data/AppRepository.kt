package id.xypi.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val appContext = context.applicationContext
    private val launcherApps: LauncherApps = appContext.getSystemService(LauncherApps::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _loadState = MutableStateFlow<AppLoadState>(AppLoadState.Loading)
    val loadState: StateFlow<AppLoadState> = _loadState.asStateFlow()

    @Volatile
    private var usersByProfileKey: Map<String, UserHandle> = emptyMap()

    private var started = false

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) = refreshAsync()
        override fun onPackageAdded(packageName: String, user: UserHandle) = refreshAsync()
        override fun onPackageChanged(packageName: String, user: UserHandle) = refreshAsync()
        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) = refreshAsync()

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) = refreshAsync()

        override fun onPackagesSuspended(packageNames: Array<out String>, user: UserHandle) = refreshAsync()
        override fun onPackagesUnsuspended(packageNames: Array<out String>, user: UserHandle) = refreshAsync()
    }

    fun start() {
        if (started) return
        started = true
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        refreshAsync()
    }

    fun close() {
        if (started) {
            started = false
            launcherApps.unregisterCallback(callback)
        }
        scope.cancel()
    }

    fun refreshAsync() {
        scope.launch {
            try {
                loadApps()
            } catch (e: Exception) {
                Log.d("XypiApps", "Gagal memuat daftar aplikasi: $e")
                _loadState.value = AppLoadState.Failed
            }
        }
    }

    fun retryLoad() {
        _loadState.value = AppLoadState.Loading
        refreshAsync()
    }

    suspend fun loadApps(): List<AppEntry> = withContext(ioDispatcher) {
        val users = try {
            launcherApps.profiles.ifEmpty { listOf(Process.myUserHandle()) }
        } catch (e: Exception) {
            listOf(Process.myUserHandle())
        }
        usersByProfileKey = users.associateBy { it.toString() }

        val results = users.map { user ->
            try {
                Result.success(
                    launcherApps.getActivityList(null, user).map { it.toEntry(user) },
                )
            } catch (e: Exception) {
                Log.d("XypiApps", "Gagal memuat profil $user: $e")
                Result.failure(e)
            }
        }
        val reduced = AppLoadLogic.reduce(results)
        val sorted = AppListLogic.sortedApps(
            (reduced as? AppLoadState.Loaded)?.apps.orEmpty(),
        )
        _loadState.value = when (reduced) {
            is AppLoadState.Loaded -> reduced.copy(apps = sorted)
            else -> reduced
        }
        // Penanda pengukuran performa (logcat): kapan daftar pertama kali siap tampil.
        Log.d("XypiPerf", "list-loaded elapsed=${android.os.SystemClock.elapsedRealtime()} apps=${sorted.size}")
        sorted
    }

    private fun LauncherActivityInfo.toEntry(user: UserHandle): AppEntry {
        val component = componentName
        val pkg = component.packageName
        // SDK 37.2 stub launders LauncherActivityInfo.label; loadLabel(PackageManager) is not in the stub.
        val label = try {
            label?.toString().orEmpty()
        } catch (e: Exception) {
            ""
        }.ifBlank { pkg }
        return AppEntry(
            packageName = pkg,
            className = component.className,
            label = label,
            profileKey = user.toString(),
            isSystemApp = (applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
        )
    }

    fun launchApp(entry: AppEntry) {
        scope.launch { launchAppAndWait(entry) }
    }

    suspend fun launchAppAndWait(entry: AppEntry): Boolean = try {
        withContext(ioDispatcher) {
            val user = usersByProfileKey[entry.profileKey]
                ?: launcherApps.profiles.firstOrNull { it.toString() == entry.profileKey }
            if (user == null) {
                Log.d("XypiApps", "Profil tidak ditemukan untuk ${entry.packageName}")
                return@withContext false
            }
            val info = launcherApps.getActivityList(entry.packageName, user)
                .firstOrNull { it.componentName.className == entry.className }
            if (info == null) {
                Log.d("XypiApps", "Aplikasi tidak ditemukan: ${entry.packageName}/${entry.className}")
                return@withContext false
            }
            launcherApps.startMainActivity(info.componentName, user, null, null)
            true
        }
    } catch (e: Exception) {
        Log.d("XypiApps", "Gagal membuka ${entry.packageName}: $e")
        false
    }
}
