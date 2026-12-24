package id.xypi.data

import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Process
import android.os.storage.StorageManager
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StorageStatsRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val storageStatsManager =
        context.applicationContext.getSystemService(StorageStatsManager::class.java)

    suspend fun cacheBytesByPackage(packageNames: Collection<String>): Map<String, Long?> =
        withContext(ioDispatcher) {
            val manager = storageStatsManager
                ?: return@withContext packageNames.distinct().associateWith { null }
            val user = Process.myUserHandle()
            // ponytail: sequential queries; parallelize if analysis latency becomes noticeable on device.
            packageNames.distinct().associateWith { packageName ->
                try {
                    manager.queryStatsForPackage(StorageManager.UUID_DEFAULT, packageName, user).cacheBytes
                } catch (e: IOException) {
                    null
                } catch (e: android.content.pm.PackageManager.NameNotFoundException) {
                    null
                } catch (e: SecurityException) {
                    null
                }
            }
        }
}
