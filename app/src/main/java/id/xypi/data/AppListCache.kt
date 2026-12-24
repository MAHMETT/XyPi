package id.xypi.data

// Codec snapshot daftar aplikasi untuk cache disk: satu aplikasi per baris,
// kolom dipisah tab (package, class, profile, label terakhir agar label bertab
// tetap utuh). Format lama 5 kolom (kolom ke-4 sistem 0/1, label di kolom ke-5)
// masih dibaca agar cache lama tidak dibuang. Baris rusak di mana pun
// membatalkan seluruh snapshot (null) sehingga pemanggil membangun ulang dari sweep penuh.
object AppListCacheCodec {
    fun encode(apps: List<AppEntry>): String = apps.joinToString("\n") { entry ->
        listOf(
            entry.packageName,
            entry.className,
            entry.profileKey,
            entry.label.replace('\t', ' ').replace('\n', ' '),
        ).joinToString("\t")
    }

    fun decode(text: String): List<AppEntry>? {
        if (text.isBlank()) return null
        val result = mutableListOf<AppEntry>()
        for (line in text.lineSequence()) {
            if (line.isBlank()) continue
            val parts = line.split("\t", limit = 5)
            val label = when (parts.size) {
                4 -> parts[3]
                5 -> parts[4]
                else -> return null
            }
            if (parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) return null
            result += AppEntry(
                packageName = parts[0],
                className = parts[1],
                label = label,
                profileKey = parts[2],
            )
        }
        return result.ifEmpty { null }
    }
}
