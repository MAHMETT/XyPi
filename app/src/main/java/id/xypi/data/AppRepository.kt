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

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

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
                _apps.value = loadApps()
            } catch (e: Exception) {
                Log.d("XypiApps", "Gagal memuat daftar aplikasi: $e")
            }
        }
    }

    suspend fun loadApps(): List<AppEntry> = withContext(ioDispatcher) {
        val users = try {
            launcherApps.profiles.ifEmpty { listOf(Process.myUserHandle()) }
        } catch (e: Exception) {
            listOf(Process.myUserHandle())
        }
        usersByProfileKey = users.associateBy { it.toString() }

        val entries = mutableListOf<AppEntry>()
        for (user in users) {
            try {
                for (info in launcherApps.getActivityList(null, user)) {
                    entries += info.toEntry(user)
                }
            } catch (e: Exception) {
                Log.d("XypiApps", "Gagal memuat profil $user: $e")
            }
        }
        AppListLogic.sortedApps(entries)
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
        scope.launch {
            try {
                withContext(ioDispatcher) {
                    val user = usersByProfileKey[entry.profileKey]
                        ?: launcherApps.profiles.firstOrNull { it.toString() == entry.profileKey }
                    if (user == null) {
                        Log.d("XypiApps", "Profil tidak ditemukan untuk ${entry.packageName}")
                        return@withContext
                    }
                    val info = launcherApps.getActivityList(entry.packageName, user)
                        .firstOrNull { it.componentName.className == entry.className }
                    if (info == null) {
                        Log.d("XypiApps", "Aplikasi tidak ditemukan: ${entry.packageName}/${entry.className}")
                        return@withContext
                    }
                    launcherApps.startMainActivity(info.componentName, user, null, null)
                }
            } catch (e: Exception) {
                Log.d("XypiApps", "Gagal membuka ${entry.packageName}: $e")
            }
        }
    }
}
