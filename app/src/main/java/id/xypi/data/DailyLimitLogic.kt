package id.xypi.data

data class DailyUsageState(
    val date: String,
    val usedSecondsByPackage: Map<String, Long> = emptyMap(),
    val bonusUsedPackages: Set<String> = emptySet(),
)

object DailyLimitLogic {
    fun rolledOver(state: DailyUsageState, today: String): DailyUsageState =
        if (state.date == today) state else DailyUsageState(today)

    fun effectiveLimitMinutes(limit: Int?, bonusUsed: Boolean): Int? {
        if (limit == null || limit <= 0) return null
        return if (bonusUsed) limit + 5 else limit
    }

    fun remainingSeconds(usedSeconds: Long, limitMinutes: Int?, bonusUsed: Boolean): Long? {
        val effective = effectiveLimitMinutes(limitMinutes, bonusUsed) ?: return null
        return maxOf(0L, effective * 60L - usedSeconds)
    }

    fun shouldBlock(usedSeconds: Long, limitMinutes: Int?, bonusUsed: Boolean): Boolean {
        val remaining = remainingSeconds(usedSeconds, limitMinutes, bonusUsed) ?: return false
        return remaining == 0L
    }

    fun credit(state: DailyUsageState, deltaByPackage: Map<String, Long>): DailyUsageState {
        if (deltaByPackage.all { it.value <= 0 }) return state
        val updated = state.usedSecondsByPackage.toMutableMap()
        for ((pkg, delta) in deltaByPackage) {
            if (delta <= 0) continue
            updated[pkg] = (updated[pkg] ?: 0L) + delta
        }
        return state.copy(usedSecondsByPackage = updated)
    }

    fun consumeBonus(state: DailyUsageState, packageName: String): DailyUsageState? {
        if (packageName in state.bonusUsedPackages) return null
        return state.copy(bonusUsedPackages = state.bonusUsedPackages + packageName)
    }

    fun encodeUsedMap(map: Map<String, Long>): String =
        map.entries.joinToString("\n") { (pkg, seconds) -> "$pkg\t$seconds" }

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
