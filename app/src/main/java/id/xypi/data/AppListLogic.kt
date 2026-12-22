package id.xypi.data

import java.util.Locale

object AppListLogic {
    fun sectionKey(label: String): String {
        val first = label.firstOrNull() ?: return "#"
        return if (first.isLetter()) first.uppercaseChar().toString() else "#"
    }

    fun sortedApps(apps: List<AppEntry>): List<AppEntry> =
        apps.distinctBy { Triple(it.packageName, it.className, it.profileKey) }
            .sortedWith(
                compareBy<AppEntry> { it.label.lowercase(Locale.ROOT) }
                    .thenBy { it.packageName }
                    .thenBy { it.className },
            )

    fun displayLabel(entry: AppEntry, customLabels: Map<String, String>): String =
        customLabels[entry.identityKey()]?.ifBlank { null } ?: entry.label

    fun visibleApps(apps: List<AppEntry>, hiddenKeys: Set<String>): List<AppEntry> =
        apps.filter { it.identityKey() !in hiddenKeys }
}
