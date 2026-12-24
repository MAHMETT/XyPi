package id.xypi.ui.components

import id.xypi.data.AppEntry

internal fun previewEntry(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)
