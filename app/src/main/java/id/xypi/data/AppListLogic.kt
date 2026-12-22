package id.xypi.data

import java.util.Locale

object AppListLogic {
    fun sectionKey(label: String): String {
        val first = label.firstOrNull() ?: return "#"
        return if (first.isLetter()) first.uppercaseChar().toString() else "#"
    }

    fun sectionRank(key: String): Int = when (key) {
        "★" -> 0
        "#" -> 1
        else -> 2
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

    // Terapkan hasil query satu paket (tambah/ubah): hapus entri lama paket+profil itu, gabung yang baru.
    fun replacedPackage(
        current: List<AppEntry>,
        packageName: String,
        profileKey: String,
        fresh: List<AppEntry>,
    ): List<AppEntry> = sortedApps(
        current.filterNot { it.packageName == packageName && it.profileKey == profileKey } + fresh,
    )

    fun withoutPackage(
        current: List<AppEntry>,
        packageName: String,
        profileKey: String,
    ): List<AppEntry> =
        current.filterNot { it.packageName == packageName && it.profileKey == profileKey }

    fun filterApps(
        sortedApps: List<AppEntry>,
        query: String,
        customLabels: Map<String, String>,
    ): List<AppEntry> {
        val needle = query.trim().lowercase(Locale.ROOT)
        if (needle.isEmpty()) return sortedApps
        return sortedApps.filter { entry ->
            displayLabel(entry, customLabels).lowercase(Locale.ROOT).contains(needle) ||
                entry.packageName.lowercase(Locale.ROOT).contains(needle)
        }
    }

    fun searchApps(
        apps: List<AppEntry>,
        query: String,
        customLabels: Map<String, String>,
    ): List<AppEntry> {
        if (query.trim().isEmpty()) return apps
        return filterApps(sortedApps(apps), query, customLabels)
    }
}
