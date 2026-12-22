package id.xypi.data

object UserAppSettingsLogic {
    val PAUSE_DURATIONS = listOf(5, 10, 20)

    fun normalizedPauseDuration(seconds: Int): Int =
        if (seconds in PAUSE_DURATIONS) seconds else 5
    fun toggledFavorite(current: List<String>, key: String, max: Int = 7): List<String>? =
        when {
            key in current -> current - key
            current.size >= max -> null
            else -> current + key
        }

    fun withHidden(settings: UserAppSettings, key: String, hidden: Boolean): UserAppSettings =
        if (hidden) {
            settings.copy(
                favoriteKeys = settings.favoriteKeys - key,
                hiddenKeys = settings.hiddenKeys + key,
            )
        } else {
            settings.copy(hiddenKeys = settings.hiddenKeys - key)
        }

    fun normalizedRailSide(raw: String): String =
        if (raw == "left") "left" else "right"

    fun normalizedFavoriteKeys(keys: List<String>): List<String> =
        keys.distinct().take(7)

    fun sanitizedLabel(raw: String): String =
        raw.replace(Regex("[\\t\\n\\r]"), " ").trim()

    fun encodeCustomLabels(map: Map<String, String>): String =
        map.entries.joinToString("\n") { (key, label) -> "$key\t${sanitizedLabel(label)}" }

    fun decodeCustomLabels(encoded: String): Map<String, String> {
        if (encoded.isEmpty()) return emptyMap()
        return encoded.lineSequence().mapNotNull { line ->
            val tab = line.indexOf('\t')
            if (tab <= 0) return@mapNotNull null
            val key = line.substring(0, tab)
            val label = line.substring(tab + 1)
            if (label.isBlank()) null else key to label
        }.toMap()
    }

    fun encodeLimitMap(map: Map<String, Int>): String =
        map.entries.joinToString("\n") { (pkg, minutes) -> "$pkg\t$minutes" }

    fun decodeLimitMap(encoded: String): Map<String, Int> {
        if (encoded.isEmpty()) return emptyMap()
        return encoded.lineSequence().mapNotNull { line ->
            val tab = line.indexOf('\t')
            if (tab <= 0) return@mapNotNull null
            val pkg = line.substring(0, tab)
            val minutes = line.substring(tab + 1).toIntOrNull()
            if (minutes == null || minutes !in 1..1440) null else pkg to minutes
        }.toMap()
    }
}
