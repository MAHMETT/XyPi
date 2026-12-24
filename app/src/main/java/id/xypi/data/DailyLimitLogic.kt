package id.xypi.data

object DailyLimitLogic {
    fun decodeUsedMap(encoded: String): Map<String, Long> {
        if (encoded.isEmpty()) return emptyMap()
        return encoded.lineSequence().mapNotNull { line ->
            val tab = line.indexOf('\t')
            if (tab <= 0) return@mapNotNull null
            val pkg = line.substring(0, tab)
            val seconds = line.substring(tab + 1).toLongOrNull()
            if (seconds == null || seconds <= 0L) null else pkg to seconds
        }.toMap()
    }
}
