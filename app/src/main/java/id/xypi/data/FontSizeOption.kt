package id.xypi.data

enum class FontSizeOption(val factor: Float, val storageKey: String) {
    Small(0.85f, "small"),
    Normal(1.0f, "normal"),
    Large(1.15f, "large"),
    ExtraLarge(1.3f, "extra_large");

    companion object {
        fun fromStorageKey(raw: String?): FontSizeOption =
            entries.firstOrNull { it.storageKey == raw } ?: Normal
    }
}
