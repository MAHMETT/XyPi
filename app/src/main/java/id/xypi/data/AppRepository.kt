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
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class AppRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val appContext = context.applicationContext
    private val launcherApps: LauncherApps = appContext.getSystemService(LauncherApps::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val cacheFile = File(appContext.filesDir, "app-list-cache.tsv")

    private val _loadState = MutableStateFlow<AppLoadState>(AppLoadState.Loading)
    val loadState: StateFlow<AppLoadState> = _loadState.asStateFlow()

    // Semua mutasi daftar (sweep penuh & delta per paket) diserialisasi lewat mutex ini
    // agar hasil tidak pernah terbit di luar urutan kejadian.
    private val mutex = Mutex()
    private var debounceJob: Job? = null

    @Volatile
    private var usersByProfileKey: Map<String, UserHandle> = emptyMap()

    private var started = false

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) =
            applyDelta(packageName, user, removed = true)

        override fun onPackageAdded(packageName: String, user: UserHandle) =
            applyDelta(packageName, user, removed = false)

        override fun onPackageChanged(packageName: String, user: UserHandle) =
            applyDelta(packageName, user, removed = false)

        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) = refreshDebounced()

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) = refreshDebounced()

        override fun onPackagesSuspended(packageNames: Array<out String>, user: UserHandle) =
            refreshDebounced()

        override fun onPackagesUnsuspended(packageNames: Array<out String>, user: UserHandle) =
            refreshDebounced()
    }

    fun start() {
        if (started) return
        started = true
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        scope.launch {
            mutex.withLock {
                // Cache disk tampil dulu (kalau ada), baru sweep penuh di background.
                loadCachedSnapshot()?.let { publish(AppListLogic.sortedApps(it)) }
                runSweep()
            }
        }
    }

    // Tidak ada close(): instance tunggal seumur proses (lihat get). Callback & scope
    // mengikuti masa hidup proses launcher yang memang selalu hidup.

    fun refreshAsync() {
        scope.launch {
            mutex.withLock { runSweep() }
        }
    }

    fun retryLoad() {
        _loadState.value = AppLoadState.Loading
        refreshAsync()
    }

    private fun refreshDebounced() {
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(DEBOUNCE_MS)
            mutex.withLock { runSweep() }
        }
    }

    private fun applyDelta(packageName: String, user: UserHandle, removed: Boolean) {
        scope.launch {
            mutex.withLock {
                val state = _loadState.value as? AppLoadState.Loaded
                if (state == null) {
                    runSweep()
                    return@withLock
                }
                val current = state.apps
                val updated = try {
                    withContext(ioDispatcher) {
                        currentCoroutineContext().ensureActive()
                        if (removed) {
                            AppListLogic.replacedPackage(current, packageName, user.toString(), emptyList())
                        } else {
                            val fresh = launcherApps.getActivityList(packageName, user)
                                .map { it.toEntry(user) }
                            AppListLogic.replacedPackage(current, packageName, user.toString(), fresh)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.d("XypiApps", "Delta $packageName gagal, sweep penuh: $e")
                    null
                }
                if (updated == null) {
                    runSweep()
                } else if (updated != current) {
                    publish(updated, state.partialFailure)
                    if (!state.partialFailure) persist(updated)
                }
            }
        }
    }

    private suspend fun runSweep() {
        try {
            loadApps()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d("XypiApps", "Gagal memuat daftar aplikasi: $e")
            // Daftar dari cache tetap tampil bila sudah ada; error hanya bila belum pernah berhasil.
            if (_loadState.value !is AppLoadState.Loaded) {
                _loadState.value = AppLoadState.Failed
            }
        }
    }

    private suspend fun loadApps(): List<AppEntry> = withContext(ioDispatcher) {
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
        currentCoroutineContext().ensureActive()
        when (reduced) {
            is AppLoadState.Loaded -> {
                publish(sorted, reduced.partialFailure)
                if (!reduced.partialFailure) persistLocked(sorted)
            }
            else -> if (_loadState.value !is AppLoadState.Loaded) {
                _loadState.value = reduced
            }
        }
        sorted
    }

    private fun publish(apps: List<AppEntry>, partialFailure: Boolean = false) {
        _loadState.value = AppLoadState.Loaded(apps, partialFailure)
        // Penanda pengukuran performa (logcat): kapan daftar pertama kali siap tampil.
        Log.d("XypiPerf", "list-loaded elapsed=${android.os.SystemClock.elapsedRealtime()} apps=${apps.size}")
    }

    private suspend fun loadCachedSnapshot(): List<AppEntry>? = withContext(ioDispatcher) {
        try {
            if (!cacheFile.exists()) {
                null
            } else {
                AppListCacheCodec.decode(cacheFile.readText())
            }
        } catch (e: Exception) {
            Log.d("XypiApps", "Cache daftar tidak terbaca, bangun ulang: $e")
            null
        }
    }

    private suspend fun persist(apps: List<AppEntry>) = withContext(ioDispatcher) {
        persistLocked(apps)
    }

    // Dipanggil dari dalam withContext(ioDispatcher) maupun dari mutex; tulis via file sementara + rename.
    private suspend fun persistLocked(apps: List<AppEntry>) = persistMutex.withLock {
        try {
            val tmp = File(appContext.filesDir, "app-list-cache.tsv.tmp")
            tmp.writeText(AppListCacheCodec.encode(apps))
            if (!tmp.renameTo(cacheFile)) {
                cacheFile.writeText(AppListCacheCodec.encode(apps))
                tmp.delete()
            }
        } catch (e: Exception) {
            Log.d("XypiApps", "Gagal menyimpan cache daftar: $e")
        }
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

    companion object {
        private const val DEBOUNCE_MS = 300L

        // File cache dipakai bersama; serialisasi tulis.
        private val persistMutex = Mutex()

        @Volatile
        private var instance: AppRepository? = null

        // Satu instance untuk semua activity: callback LauncherApps terdaftar sekali,
        // sweep/cache tidak digandakan tiap activity dibuat.
        fun get(context: Context): AppRepository = instance ?: synchronized(this) {
            instance ?: AppRepository(context).also { it.start(); instance = it }
        }
    }
}
