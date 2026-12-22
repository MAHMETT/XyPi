package id.xypi.limit

data class ForegroundEvent(val packageName: String, val atMillis: Long)

object ForegroundDetector {
    fun foregroundPackage(events: List<ForegroundEvent>, ownPackage: String): String? {
        val last = events.sortedBy { it.atMillis }.lastOrNull() ?: return null
        return if (last.packageName == ownPackage) null else last.packageName
    }
}

class ForegroundStintTracker(private val thresholdMs: Long = 60_000L) {
    private var currentPackage: String? = null
    private var stintStartMs: Long = 0L
    private var shown = false

    fun onForeground(currentPackage: String?, nowMs: Long): Boolean {
        if (currentPackage == null) {
            this.currentPackage = null
            stintStartMs = nowMs
            shown = false
            return false
        }
        if (currentPackage != this.currentPackage) {
            this.currentPackage = currentPackage
            stintStartMs = nowMs
            shown = false
        }
        if (!shown && nowMs - stintStartMs >= thresholdMs) {
            shown = true
            return true
        }
        return false
    }
}
