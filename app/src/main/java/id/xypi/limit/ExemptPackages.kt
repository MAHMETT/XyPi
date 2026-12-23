package id.xypi.limit

import android.content.Context
import android.telecom.TelecomManager

// Paket yang tidak pernah dijeda: launcher sendiri, telepon, kontak, Pengaturan, sistem.
object ExemptPackages {
    private val FIXED = setOf(
        "com.android.settings",
        "com.android.incallui",
        "com.android.resolver",
        "com.android.systemui",
        "com.android.contacts",
    )

    fun isExempt(packageName: String, ownPackage: String, defaultDialerPackage: String?): Boolean =
        packageName == ownPackage ||
            packageName in FIXED ||
            (defaultDialerPackage != null && packageName == defaultDialerPackage)

    fun defaultDialerPackage(context: Context): String? = try {
        context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage
    } catch (e: Exception) {
        null
    }
}
