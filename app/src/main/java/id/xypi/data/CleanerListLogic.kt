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
}
