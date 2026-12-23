package id.xypi.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.BackHeader
import id.xypi.ui.components.HiddenNoLockDialog
import id.xypi.ui.components.NoteText
import id.xypi.ui.components.SectionTitle
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.TextRow
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.rememberHiddenGate
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme

private enum class SettingsPage { Menu, Permissions, Limits, Rail, FontSize, Hidden }

@Composable
fun SettingsScreen(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    serviceRunning: Boolean,
    apps: List<AppEntry>,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    hiddenCount: Int,
    disturbingKeys: Set<String>,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onToggleServiceClick: () -> Unit,
    onToggleLimitActive: (AppEntry) -> Unit,
    onSetHidden: (AppEntry, Boolean) -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
    onFontSizeChange: (FontSizeOption) -> Unit,
    onBack: () -> Unit,
    showSearchBar: Boolean,
    onToggleSearchBar: () -> Unit,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by remember { mutableStateOf(SettingsPage.Menu) }

    BackHandler(enabled = page != SettingsPage.Menu) {
        page = SettingsPage.Menu
    }

    SettingsContent(
        page = page,
        onPageChange = { page = it },
        usageGranted = usageGranted,
        overlayGranted = overlayGranted,
        notificationsGranted = notificationsGranted,
        serviceRunning = serviceRunning,
        apps = apps,
        allApps = allApps,
        hiddenKeys = hiddenKeys,
        hiddenCount = hiddenCount,
        disturbingKeys = disturbingKeys,
        railSide = railSide,
        fontSize = fontSize,
        customLabels = customLabels,
        onUsagePermissionClick = onUsagePermissionClick,
        onOverlayPermissionClick = onOverlayPermissionClick,
        onNotificationsPermissionClick = onNotificationsPermissionClick,
        onToggleServiceClick = onToggleServiceClick,
        onToggleLimitActive = onToggleLimitActive,
        onSetHidden = onSetHidden,
        onRailSideChange = onRailSideChange,
        onFontSizeChange = onFontSizeChange,
        onBack = onBack,
        showSearchBar = showSearchBar,
        onToggleSearchBar = onToggleSearchBar,
        loadState = loadState,
        onRetryLoadApps = onRetryLoadApps,
        modifier = modifier,
    )
}

@Composable
private fun SettingsContent(
    page: SettingsPage,
    onPageChange: (SettingsPage) -> Unit,
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    serviceRunning: Boolean,
    apps: List<AppEntry>,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    hiddenCount: Int,
    disturbingKeys: Set<String>,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onToggleServiceClick: () -> Unit,
    onToggleLimitActive: (AppEntry) -> Unit,
    onSetHidden: (AppEntry, Boolean) -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
    onFontSizeChange: (FontSizeOption) -> Unit,
    onBack: () -> Unit,
    showSearchBar: Boolean,
    onToggleSearchBar: () -> Unit,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showNoLockDialog by remember { mutableStateOf(false) }
    val triggerHiddenGate = rememberHiddenGate(
        onOpen = { onPageChange(SettingsPage.Hidden) },
        onNoLock = { showNoLockDialog = true },
    )
    key(page) {
        if (page == SettingsPage.Limits || page == SettingsPage.Hidden) {
            // Daftar panjang: satu LazyColumn (header ikut item pertama) agar hanya baris terlihat yang disusun.
            XypiScaffold(modifier = modifier, scrollable = false) {
                val header: @Composable () -> Unit = {
                    BackHeader(
                        title = stringResource(pageTitleRes(page)),
                        onBack = { onPageChange(SettingsPage.Menu) },
                    )
                    Spacer(Modifier.height(Space.sm))
                }
                if (page == SettingsPage.Limits) {
                    LimitsPage(
                        header = header,
                        loadState = loadState,
                        apps = apps,
                        disturbingKeys = disturbingKeys,
                        customLabels = customLabels,
                        onToggleLimitActive = onToggleLimitActive,
                        onRetryLoadApps = onRetryLoadApps,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    HiddenPage(
                        header = header,
                        loadState = loadState,
                        allApps = allApps,
                        hiddenKeys = hiddenKeys,
                        customLabels = customLabels,
                        onSetHidden = onSetHidden,
                        onRetryLoadApps = onRetryLoadApps,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
        XypiScaffold(modifier = modifier) {
            BackHeader(
                title = stringResource(pageTitleRes(page)),
                onBack = {
                    if (page == SettingsPage.Menu) {
                        onBack()
                    } else {
                        onPageChange(SettingsPage.Menu)
                    }
                },
            )
            Spacer(Modifier.height(Space.sm))

            when (page) {
                SettingsPage.Menu -> MenuPage(
                    usageGranted = usageGranted,
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    limitsCount = disturbingKeys.size,
                    hiddenCount = hiddenCount,
                    railSide = railSide,
                    fontSize = fontSize,
                    showSearchBar = showSearchBar,
                    onPageChange = onPageChange,
                    onHiddenClick = triggerHiddenGate,
                    onToggleSearchBar = onToggleSearchBar,
                )

                SettingsPage.Permissions -> PermissionsPage(
                    serviceRunning = serviceRunning,
                    usageGranted = usageGranted,
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    onToggleServiceClick = onToggleServiceClick,
                    onUsagePermissionClick = onUsagePermissionClick,
                    onOverlayPermissionClick = onOverlayPermissionClick,
                    onNotificationsPermissionClick = onNotificationsPermissionClick,
                )

                SettingsPage.Limits -> Unit

                SettingsPage.Rail -> RailPage(
                    railSide = railSide,
                    onRailSideChange = onRailSideChange,
                )

                SettingsPage.FontSize -> FontSizePage(
                    fontSize = fontSize,
                    onFontSizeChange = onFontSizeChange,
                )

                SettingsPage.Hidden -> Unit
            }
        }
        }
    }
    if (showNoLockDialog) {
        HiddenNoLockDialog(onDismiss = { showNoLockDialog = false })
    }
}

private fun pageTitleRes(page: SettingsPage): Int = when (page) {
    SettingsPage.Menu -> R.string.settings_title
    SettingsPage.Permissions -> R.string.settings_permissions_title
    SettingsPage.Limits -> R.string.settings_limits_title
    SettingsPage.Rail -> R.string.settings_rail_title
    SettingsPage.FontSize -> R.string.settings_menu_font_size
    SettingsPage.Hidden -> R.string.settings_hidden_title
}

@Composable
private fun MenuPage(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    limitsCount: Int,
    hiddenCount: Int,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    showSearchBar: Boolean,
    onPageChange: (SettingsPage) -> Unit,
    onHiddenClick: () -> Unit,
    onToggleSearchBar: () -> Unit,
) {
    val activePermissions = listOf(usageGranted, overlayGranted, notificationsGranted).count { it }
    TextRow(
        label = stringResource(R.string.settings_permissions_title),
        labelStyle = MaterialTheme.typography.titleLarge,
        caption = stringResource(R.string.settings_permissions_summary, activePermissions),
        onClick = { onPageChange(SettingsPage.Permissions) },
        labelMaxLines = 2,
    )
    TextRow(
        label = stringResource(R.string.settings_limits_title),
        labelStyle = MaterialTheme.typography.titleLarge,
        caption = stringResource(R.string.settings_limits_count, limitsCount),
        onClick = { onPageChange(SettingsPage.Limits) },
        labelMaxLines = 2,
    )
    TextRow(
        label = stringResource(R.string.settings_rail_title),
        labelStyle = MaterialTheme.typography.titleLarge,
        caption = stringResource(
            if (railSide == AlphabetRailSide.Right) {
                R.string.settings_rail_right
            } else {
                R.string.settings_rail_left
            },
        ),
        onClick = { onPageChange(SettingsPage.Rail) },
        labelMaxLines = 2,
    )
    TextRow(
        label = stringResource(R.string.settings_menu_font_size),
        labelStyle = MaterialTheme.typography.titleLarge,
        caption = fontSizeLabel(fontSize),
        onClick = { onPageChange(SettingsPage.FontSize) },
        labelMaxLines = 2,
    )
    TextRow(
        label = stringResource(R.string.settings_search_bar),
        labelStyle = MaterialTheme.typography.titleLarge,
        statusText = stringResource(
            if (showSearchBar) R.string.status_active else R.string.status_inactive,
        ),
        statusActive = showSearchBar,
        onClick = onToggleSearchBar,
        labelMaxLines = 2,
    )
    TextRow(
        label = stringResource(R.string.settings_hidden_title),
        labelStyle = MaterialTheme.typography.titleLarge,
        caption = stringResource(R.string.settings_limits_count, hiddenCount),
        onClick = onHiddenClick,
        labelMaxLines = 2,
    )
}

@Composable
private fun PermissionsPage(
    serviceRunning: Boolean,
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    onToggleServiceClick: () -> Unit,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
) {
    if (serviceRunning) {
        TextRow(
            label = stringResource(R.string.limit_notification_title),
            labelStyle = MaterialTheme.typography.bodyLarge,
            statusText = stringResource(R.string.status_active),
            statusActive = true,
            onClick = onToggleServiceClick,
            labelMaxLines = 2,
        )
    } else {
        TextRow(
            label = stringResource(R.string.settings_service_inactive),
            labelStyle = MaterialTheme.typography.bodyLarge,
            onClick = onToggleServiceClick,
            labelMaxLines = Int.MAX_VALUE,
        )
    }
    TextRow(
        label = stringResource(R.string.settings_usage_permission),
        labelStyle = MaterialTheme.typography.bodyLarge,
        statusText = permissionStatus(usageGranted),
        statusActive = usageGranted,
        onClick = onUsagePermissionClick,
        labelMaxLines = 2,
    )
    NoteText(
        text = stringResource(R.string.t1_usage_rationale),
        modifier = Modifier.padding(bottom = Space.xs),
    )
    TextRow(
        label = stringResource(R.string.settings_overlay_permission),
        labelStyle = MaterialTheme.typography.bodyLarge,
        statusText = permissionStatus(overlayGranted),
        statusActive = overlayGranted,
        onClick = onOverlayPermissionClick,
        labelMaxLines = 2,
    )
    NoteText(
        text = stringResource(R.string.t1_overlay_rationale),
        modifier = Modifier.padding(bottom = Space.xs),
    )
    TextRow(
        label = stringResource(R.string.settings_notifications_permission),
        labelStyle = MaterialTheme.typography.bodyLarge,
        statusText = permissionStatus(notificationsGranted),
        statusActive = notificationsGranted,
        onClick = onNotificationsPermissionClick,
        labelMaxLines = 2,
    )
}

@Composable
private fun LimitsPage(
    header: @Composable () -> Unit,
    loadState: AppLoadState,
    apps: List<AppEntry>,
    disturbingKeys: Set<String>,
    customLabels: Map<String, String>,
    onToggleLimitActive: (AppEntry) -> Unit,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item(contentType = "header") {
            Column {
                header()
                NoteText(
                    text = stringResource(R.string.settings_limits_intro),
                    modifier = Modifier.padding(bottom = Space.xs),
                )
            }
        }
        when (loadState) {
            AppLoadState.Loading -> item(contentType = "message") {
                StateMessage(text = stringResource(R.string.common_loading_apps))
            }

            AppLoadState.Failed -> item(contentType = "message") {
                StateMessage(
                    text = stringResource(R.string.common_load_failed_apps),
                    actionLabel = stringResource(R.string.common_retry),
                    onAction = onRetryLoadApps,
                )
            }

            is AppLoadState.Loaded -> {
                if (apps.isEmpty()) {
                    item(contentType = "message") {
                        NoteText(text = stringResource(R.string.drawer_empty))
                    }
                } else {
                    items(
                        items = apps,
                        key = { it.identityKey() },
                        contentType = { "app" },
                    ) { entry ->
                        val active = entry.identityKey() in disturbingKeys
                        TextRow(
                            label = AppListLogic.displayLabel(entry, customLabels),
                            labelStyle = MaterialTheme.typography.headlineSmall,
                            statusText = stringResource(
                                if (active) R.string.status_active else R.string.status_inactive,
                            ),
                            statusActive = active,
                            onClick = { onToggleLimitActive(entry) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RailPage(
    railSide: AlphabetRailSide,
    onRailSideChange: (AlphabetRailSide) -> Unit,
) {
    val rightSelected = railSide == AlphabetRailSide.Right
    TextRow(
        label = stringResource(R.string.settings_rail_right),
        labelStyle = MaterialTheme.typography.bodyLarge,
        statusText = if (rightSelected) stringResource(R.string.status_active) else null,
        statusActive = rightSelected,
        onClick = { onRailSideChange(AlphabetRailSide.Right) },
        labelMaxLines = 2,
    )
    TextRow(
        label = stringResource(R.string.settings_rail_left),
        labelStyle = MaterialTheme.typography.bodyLarge,
        statusText = if (!rightSelected) stringResource(R.string.status_active) else null,
        statusActive = !rightSelected,
        onClick = { onRailSideChange(AlphabetRailSide.Left) },
        labelMaxLines = 2,
    )
}

@Composable
private fun FontSizePage(
    fontSize: FontSizeOption,
    onFontSizeChange: (FontSizeOption) -> Unit,
) {
    var selectedOption by remember(fontSize) { mutableStateOf(fontSize) }
    NoteText(
        text = stringResource(R.string.settings_font_size_body),
        modifier = Modifier.padding(bottom = Space.xs),
    )
    FontSizeOption.entries.forEach { option ->
        val selected = option == selectedOption
        TextRow(
            label = fontSizeLabel(option),
            labelStyle = MaterialTheme.typography.bodyLarge,
            statusText = if (selected) stringResource(R.string.status_active) else null,
            statusActive = selected,
            onClick = {
                selectedOption = option
                onFontSizeChange(option)
            },
            labelMaxLines = 2,
        )
    }
    SectionTitle(
        text = stringResource(R.string.settings_font_size_preview_title),
        modifier = Modifier.padding(top = Space.lg, bottom = Space.xs),
    )
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density * (selectedOption.factor / fontSize.factor),
            fontScale = density.fontScale,
        ),
    ) {
        Column(modifier = Modifier.padding(vertical = Space.xs)) {
            Text(
                text = stringResource(R.string.settings_font_size_preview_app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.settings_font_size_preview_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = Space.xs),
            )
            Text(
                text = stringResource(R.string.settings_font_size_preview_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Space.xs),
            )
        }
    }
}

@Composable
private fun HiddenPage(
    header: @Composable () -> Unit,
    loadState: AppLoadState,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    customLabels: Map<String, String>,
    onSetHidden: (AppEntry, Boolean) -> Unit,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item(contentType = "header") {
            Column {
                header()
                NoteText(
                    text = stringResource(R.string.settings_hidden_intro),
                    modifier = Modifier.padding(bottom = Space.xs),
                )
            }
        }
        when (loadState) {
            AppLoadState.Loading -> item(contentType = "message") {
                StateMessage(text = stringResource(R.string.common_loading_apps))
            }

            AppLoadState.Failed -> item(contentType = "message") {
                StateMessage(
                    text = stringResource(R.string.common_load_failed_apps),
                    actionLabel = stringResource(R.string.common_retry),
                    onAction = onRetryLoadApps,
                )
            }

            is AppLoadState.Loaded -> {
                if (allApps.isEmpty()) {
                    item(contentType = "message") {
                        NoteText(text = stringResource(R.string.drawer_empty))
                    }
                } else {
                    items(
                        items = allApps,
                        key = { it.identityKey() },
                        contentType = { "app" },
                    ) { entry ->
                        val hidden = entry.identityKey() in hiddenKeys
                        TextRow(
                            label = AppListLogic.displayLabel(entry, customLabels),
                            labelStyle = MaterialTheme.typography.headlineSmall,
                            statusText = stringResource(
                                if (hidden) R.string.status_hidden else R.string.status_visible,
                            ),
                            statusActive = hidden,
                            onClick = { onSetHidden(entry, !hidden) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun permissionStatus(granted: Boolean): String =
    stringResource(if (granted) R.string.status_active else R.string.status_inactive)

@Composable
private fun fontSizeLabel(option: FontSizeOption): String = stringResource(
    when (option) {
        FontSizeOption.Small -> R.string.font_size_small
        FontSizeOption.Normal -> R.string.font_size_normal
        FontSizeOption.Large -> R.string.font_size_large
        FontSizeOption.ExtraLarge -> R.string.font_size_extra_large
    },
)

private fun previewEntry(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)

private val PreviewApps = listOf(
    previewEntry("Instagram"),
    previewEntry("WhatsApp"),
)

private val PreviewAllApps = listOf(
    previewEntry("Chrome"),
    previewEntry("Instagram"),
    previewEntry("WhatsApp"),
)

private val PreviewHiddenKeys = setOf(PreviewAllApps[0].identityKey())

@Composable
private fun SettingsPreviewContent(
    page: SettingsPage,
    fontSize: FontSizeOption,
    loadState: AppLoadState,
) {
    SettingsContent(
        page = page,
        onPageChange = {},
        usageGranted = true,
        overlayGranted = false,
        notificationsGranted = true,
        serviceRunning = true,
        apps = PreviewApps,
        allApps = PreviewAllApps,
        hiddenKeys = PreviewHiddenKeys,
        hiddenCount = PreviewHiddenKeys.size,
        disturbingKeys = setOf(PreviewApps[0].identityKey()),
        railSide = AlphabetRailSide.Right,
        fontSize = fontSize,
        customLabels = mapOf(PreviewApps[1].identityKey() to "WhatsApp Bisnis"),
        onUsagePermissionClick = {},
        onOverlayPermissionClick = {},
        onNotificationsPermissionClick = {},
        onToggleServiceClick = {},
        onToggleLimitActive = {},
        onSetHidden = { _, _ -> },
        onRailSideChange = {},
        onFontSizeChange = {},
        onBack = {},
        showSearchBar = true,
        onToggleSearchBar = {},
        loadState = loadState,
        onRetryLoadApps = {},
    )
}

@Composable
private fun SettingsPreview(
    darkTheme: Boolean,
    page: SettingsPage,
    fontSize: FontSizeOption,
    loadState: AppLoadState = AppLoadState.Loaded(PreviewApps),
) {
    XypiFontScaleProvider(fontSize) {
        XypiTheme(darkTheme = darkTheme) {
            SettingsPreviewContent(page = page, fontSize = fontSize, loadState = loadState)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLight() {
    SettingsPreview(darkTheme = false, page = SettingsPage.Menu, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewDark() {
    SettingsPreview(darkTheme = true, page = SettingsPage.FontSize, fontSize = FontSizeOption.Large)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewLargeFont() {
    SettingsPreview(darkTheme = false, page = SettingsPage.Menu, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLimitsLight() {
    SettingsPreview(darkTheme = false, page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLimitsDark() {
    SettingsPreview(darkTheme = true, page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewLimitsLargeFont() {
    SettingsPreview(darkTheme = false, page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenLight() {
    SettingsPreview(darkTheme = false, page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenDark() {
    SettingsPreview(darkTheme = true, page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewHiddenLargeFont() {
    SettingsPreview(darkTheme = false, page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenFailed() {
    SettingsPreview(
        darkTheme = false,
        page = SettingsPage.Hidden,
        fontSize = FontSizeOption.Normal,
        loadState = AppLoadState.Failed,
    )
}
