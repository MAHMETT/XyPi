package id.xypi.limit

data class ForegroundEvent(val packageName: String, val atMillis: Long)

object ForegroundDetector {
    fun foregroundPackage(events: List<ForegroundEvent>, ownPackage: String): String? {
        val last = events.sortedBy { it.atMillis }.lastOrNull() ?: return null
        return if (last.packageName == ownPackage) null else last.packageName
    }
}
