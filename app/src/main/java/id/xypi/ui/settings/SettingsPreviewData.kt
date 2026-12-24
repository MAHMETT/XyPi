package id.xypi.ui.settings

import id.xypi.ui.components.previewEntry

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
