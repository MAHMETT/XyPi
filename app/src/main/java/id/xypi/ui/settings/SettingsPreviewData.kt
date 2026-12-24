package id.xypi.ui.settings

import id.xypi.data.AppEntry

internal fun previewEntry(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)

internal val SettingsPreviewApps = listOf(
    previewEntry("Instagram"),
    previewEntry("WhatsApp"),
)

internal val SettingsPreviewAllApps = listOf(
    previewEntry("Chrome"),
    previewEntry("Instagram"),
    previewEntry("WhatsApp"),
)

internal val PreviewHiddenKeys = setOf(SettingsPreviewAllApps[0].identityKey())
