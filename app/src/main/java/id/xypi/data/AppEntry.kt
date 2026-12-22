package id.xypi.data

data class AppEntry(
    val packageName: String,
    val className: String,
    val label: String,
    val profileKey: String,
    val isSystemApp: Boolean = false,
)
