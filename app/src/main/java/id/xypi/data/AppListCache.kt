package id.xypi.data

// Codec snapshot daftar aplikasi untuk cache disk: satu aplikasi per baris,
// kolom dipisah tab (package, class, profile, sistem 0/1, label terakhir agar
// label bertab tetap utuh). Baris rusak di mana pun membatalkan seluruh
// snapshot (null) sehingga pemanggil membangun ulang dari sweep penuh.
object AppListCacheCodec {
    fun encode(apps: List<AppEntry>): String = apps.joinToString("\n") { entry ->
        listOf(
            entry.packageName,
            entry.className,
            entry.profileKey,
            if (entry.isSystemApp) "1" else "0",
            entry.label.replace('\t', ' ').replace('\n', ' '),
        ).joinToString("\t")
    }

    fun decode(text: String): List<AppEntry>? {
        if (text.isBlank()) return null
        val result = mutableListOf<AppEntry>()
        for (line in text.lineSequence()) {
            if (line.isBlank()) continue
            val parts = line.split("\t", limit = 5)
            if (
                parts.size < 5 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()
            ) return null
            result += AppEntry(
                packageName = parts[0],
                className = parts[1],
                label = parts[4],
                profileKey = parts[2],
                isSystemApp = parts[3] == "1",
            )
        }
        return result.ifEmpty { null }
    }
}
