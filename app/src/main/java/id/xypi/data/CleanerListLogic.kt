package id.xypi.data

import java.util.Locale

data class CleanerRow(
    val entry: AppEntry,
    val cacheBytes: Long?,
)

object CleanerListLogic {
    fun cleanerRows(
        apps: List<AppEntry>,
        hiddenKeys: Set<String>,
        cacheByPackage: Map<String, Long?>,
        myProfileKey: String,
    ): List<CleanerRow> =
        AppListLogic.visibleApps(apps, hiddenKeys)
            .filter { it.profileKey == myProfileKey }
            .distinctBy { Triple(it.packageName, it.className, it.profileKey) }
            .map { entry -> CleanerRow(entry, cacheByPackage[entry.packageName]) }
            .sortedWith(
                compareBy<CleanerRow> { sortBucket(it.cacheBytes) }
                    .thenByDescending { it.cacheBytes ?: 0L }
                    .thenBy { it.entry.label.lowercase(Locale.ROOT) }
                    .thenBy { it.entry.packageName }
                    .thenBy { it.entry.className },
            )

    private fun sortBucket(bytes: Long?): Int = when {
        bytes == null -> 2
        bytes <= 0L -> 1
        else -> 0
    }

    fun isChecked(row: CleanerRow, excludedKeys: Set<String>): Boolean =
        row.entry.identityKey() !in excludedKeys

    fun totalCheckedCacheBytes(rows: List<CleanerRow>, excludedKeys: Set<String>): Long =
        rows.filter { isChecked(it, excludedKeys) }.sumOf { it.cacheBytes ?: 0L }

    fun isCleanable(row: CleanerRow, excludedKeys: Set<String>): Boolean =
        isChecked(row, excludedKeys) && row.cacheBytes != null && row.cacheBytes > 0L

    fun prunePendingVerified(
        pending: Map<String, Long>,
        fresh: Map<String, Long?>,
    ): Map<String, Long> = pending.filter { (packageName, beforeBytes) ->
        val afterBytes = fresh[packageName]
        afterBytes == null || afterBytes >= beforeBytes
    }

    fun mergePolledDropped(
        fresh: Map<String, Long?>,
        polledDropped: Map<String, Long>,
    ): Pair<Map<String, Long?>, Map<String, Long>> {
        if (polledDropped.isEmpty()) return fresh to emptyMap()
        val display = fresh.toMutableMap()
        val remaining = mutableMapOf<String, Long>()
        for ((packageName, dropped) in polledDropped) {
            val freshBytes = fresh[packageName]
            when {
                freshBytes == null -> {
                    display[packageName] = null
                    remaining[packageName] = dropped
                }
                freshBytes > dropped -> {
                    display[packageName] = dropped
                    remaining[packageName] = dropped
                }
                else -> {
                    display[packageName] = freshBytes
                }
            }
        }
        return display to remaining
    }
}
