package id.xypi.data

import android.content.pm.PackageManager

internal fun resolveApplicationLabel(pm: PackageManager, pkg: String): String = try {
    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
} catch (e: Exception) {
    pkg
}
