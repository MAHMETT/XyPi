package id.xypi.data

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

object AccessibilityEnabledChecker {
    fun isEnabled(context: Context, service: ComponentName): Boolean =
        enabledFromManager(context, service) || enabledFromSetting(context, service)

    private fun enabledFromManager(context: Context, service: ComponentName): Boolean = try {
        val manager = context.getSystemService(AccessibilityManager::class.java)
        manager?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            ?.any { info ->
                val si = info.resolveInfo?.serviceInfo ?: return@any false
                if (si.packageName != service.packageName) return@any false
                val className = if (si.name.startsWith(".")) {
                    si.packageName + si.name
                } else {
                    si.name
                }
                className == service.className
            } ?: false
    } catch (e: Exception) {
        false
    }

    private fun enabledFromSetting(context: Context, service: ComponentName): Boolean = try {
        val raw = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        )
        if (raw.isNullOrEmpty()) return false
        val long = service.flattenToString()
        val short = service.flattenToShortString()
        raw.split(':').any { it == long || it == short }
    } catch (e: Exception) {
        false
    }
}
