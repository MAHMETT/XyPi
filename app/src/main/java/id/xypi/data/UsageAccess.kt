package id.xypi.data

import android.app.AppOpsManager
import android.content.Context
import android.os.Build
import android.os.Process

internal fun Context.hasUsageAccessPermission(): Boolean {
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
