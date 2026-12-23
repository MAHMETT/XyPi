package id.xypi.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.BackHeader
import id.xypi.ui.components.CheckRow
import id.xypi.ui.components.GroupedCard
import id.xypi.ui.components.HiddenNoLockDialog
import id.xypi.ui.components.PageTitle
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.SectionHeader
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.SwitchRow
import id.xypi.ui.components.ValueRow
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.rememberHiddenGate
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiShapes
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
                val title = stringResource(pageTitleRes(page))
                val backLabel = stringResource(R.string.settings_title)
                val onSubpageBack: () -> Unit = { onPageChange(SettingsPage.Menu) }
                if (page == SettingsPage.Limits) {
                    LimitsPage(
                        title = title,
                        backLabel = backLabel,
                        onBack = onSubpageBack,
                        helperText = stringResource(R.string.settings_limits_intro),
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
                        title = title,
                        backLabel = backLabel,
                        onBack = onSubpageBack,
                        helperText = stringResource(R.string.settings_hidden_intro),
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
                val backLabel = if (page == SettingsPage.Menu) {
                    stringResource(R.string.onboarding_back)
                } else {
                    stringResource(R.string.settings_title)
                }
                val helperText = if (page == SettingsPage.FontSize) {
                    stringResource(R.string.settings_font_size_body)
                } else {
                    null
                }
                SettingsHeader(
                    title = stringResource(pageTitleRes(page)),
                    backLabel = backLabel,
                    onBack = {
                        if (page == SettingsPage.Menu) {
                            onBack()
                        } else {
                            onPageChange(SettingsPage.Menu)
                        }
                    },
                    supportingText = helperText,
                )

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
private fun SettingsHeader(
    title: String,
    backLabel: String,
    onBack: () -> Unit,
    supportingText: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        BackHeader(onBack = onBack, label = backLabel)
        Spacer(Modifier.height(Space.xs))
        PageTitle(text = title)
        if (supportingText != null) {
            Spacer(Modifier.height(Space.xs))
            SectionFooter(text = supportingText)
        }
        Spacer(Modifier.height(Space.md))
    }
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
    SectionHeader(text = stringResource(R.string.settings_section_general))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        ValueRow(
            label = stringResource(R.string.settings_permissions_title),
            value = stringResource(R.string.settings_permissions_summary, activePermissions),
            onClick = { onPageChange(SettingsPage.Permissions) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_limits_title),
            value = stringResource(R.string.settings_limits_count, limitsCount),
            onClick = { onPageChange(SettingsPage.Limits) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_hidden_title),
            value = stringResource(R.string.settings_limits_count, hiddenCount),
            onClick = onHiddenClick,
        )
    }
    Spacer(Modifier.height(Space.lg))
    SectionHeader(text = stringResource(R.string.settings_section_appearance))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        SwitchRow(
            label = stringResource(R.string.settings_search_bar),
            checked = showSearchBar,
            onCheckedChange = { onToggleSearchBar() },
            stateDescriptionText = stringResource(
                if (showSearchBar) R.string.status_active else R.string.status_inactive,
            ),
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_rail_title),
            value = stringResource(
                if (railSide == AlphabetRailSide.Right) {
                    R.string.settings_rail_right
                } else {
                    R.string.settings_rail_left
                },
            ),
            onClick = { onPageChange(SettingsPage.Rail) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_menu_font_size),
            value = fontSizeLabel(fontSize),
            onClick = { onPageChange(SettingsPage.FontSize) },
        )
    }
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
    SectionHeader(text = stringResource(R.string.settings_section_service))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        SwitchRow(
            label = stringResource(R.string.settings_service_title),
            checked = serviceRunning,
            onCheckedChange = { onToggleServiceClick() },
            stateDescriptionText = stringResource(
                if (serviceRunning) R.string.status_active else R.string.status_inactive,
            ),
        )
    }
    if (!serviceRunning) {
        Spacer(Modifier.height(Space.xs))
        SectionFooter(text = stringResource(R.string.settings_service_inactive))
    }
    Spacer(Modifier.height(Space.lg))
    SectionHeader(text = stringResource(R.string.settings_section_permissions))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        ValueRow(
            label = stringResource(R.string.settings_usage_permission),
            value = permissionStatus(usageGranted),
            onClick = onUsagePermissionClick,
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_overlay_permission),
            value = permissionStatus(overlayGranted),
            onClick = onOverlayPermissionClick,
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_notifications_permission),
            value = permissionStatus(notificationsGranted),
            onClick = onNotificationsPermissionClick,
        )
    }
    Spacer(Modifier.height(Space.xs))
    SectionFooter(text = stringResource(R.string.t1_usage_rationale))
    Spacer(Modifier.height(Space.xs))
    SectionFooter(text = stringResource(R.string.t1_overlay_rationale))
}

private fun listRowShape(index: Int, count: Int): Shape = when {
    count <= 1 -> XypiShapes.card
    index == 0 -> XypiShapes.cardTop
    index == count - 1 -> XypiShapes.cardBottom
    else -> XypiShapes.flat
}

@Composable
private fun LimitsPage(
    title: String,
    backLabel: String,
    onBack: () -> Unit,
    helperText: String,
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
            SettingsHeader(
                title = title,
                backLabel = backLabel,
                onBack = onBack,
                supportingText = helperText,
            )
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
                        StateMessage(text = stringResource(R.string.drawer_empty))
                    }
                } else {
                    itemsIndexed(
                        items = apps,
                        key = { _, entry -> entry.identityKey() },
                        contentType = { _, _ -> "app" },
                    ) { index, entry ->
                        val active = entry.identityKey() in disturbingKeys
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = listRowShape(index, apps.size),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            SwitchRow(
                                label = AppListLogic.displayLabel(entry, customLabels),
                                checked = active,
                                onCheckedChange = { onToggleLimitActive(entry) },
                                stateDescriptionText = stringResource(
                                    if (active) R.string.status_active else R.string.status_inactive,
                                ),
                                labelMaxLines = 1,
                                showDivider = index != apps.lastIndex,
                            )
                        }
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
    GroupedCard(modifier = Modifier.selectableGroup()) {
        CheckRow(
            label = stringResource(R.string.settings_rail_right),
            selected = rightSelected,
            onClick = { onRailSideChange(AlphabetRailSide.Right) },
            role = Role.RadioButton,
            showDivider = true,
        )
        CheckRow(
            label = stringResource(R.string.settings_rail_left),
            selected = !rightSelected,
            onClick = { onRailSideChange(AlphabetRailSide.Left) },
            role = Role.RadioButton,
        )
    }
}

@Composable
private fun FontSizePage(
    fontSize: FontSizeOption,
    onFontSizeChange: (FontSizeOption) -> Unit,
) {
    var selectedOption by remember(fontSize) { mutableStateOf(fontSize) }
    GroupedCard(modifier = Modifier.selectableGroup()) {
        FontSizeOption.entries.forEachIndexed { index, option ->
            CheckRow(
                label = fontSizeLabel(option),
                selected = option == selectedOption,
                onClick = {
                    selectedOption = option
                    onFontSizeChange(option)
                },
                role = Role.RadioButton,
                showDivider = index != FontSizeOption.entries.lastIndex,
            )
        }
    }
    Spacer(Modifier.height(Space.lg))
    SectionHeader(text = stringResource(R.string.settings_font_size_preview_title))
    Spacer(Modifier.height(Space.xs))
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density * (selectedOption.factor / fontSize.factor),
            fontScale = density.fontScale,
        ),
    ) {
        GroupedCard {
            Column(modifier = Modifier.padding(Sizes.pageMargin)) {
                Text(
                    text = stringResource(R.string.settings_font_size_preview_app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    text = stringResource(R.string.settings_font_size_preview_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    text = stringResource(R.string.settings_font_size_preview_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HiddenPage(
    title: String,
    backLabel: String,
    onBack: () -> Unit,
    helperText: String,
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
            SettingsHeader(
                title = title,
                backLabel = backLabel,
                onBack = onBack,
                supportingText = helperText,
            )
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
                        Column {
                            StateMessage(text = stringResource(R.string.settings_hidden_empty))
                            Spacer(Modifier.height(Space.xs))
                            SectionFooter(text = stringResource(R.string.hidden_empty_hint))
                        }
                    }
                } else {
                    itemsIndexed(
                        items = allApps,
                        key = { _, entry -> entry.identityKey() },
                        contentType = { _, _ -> "app" },
                    ) { index, entry ->
                        val hidden = entry.identityKey() in hiddenKeys
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = listRowShape(index, allApps.size),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            SwitchRow(
                                label = AppListLogic.displayLabel(entry, customLabels),
                                checked = hidden,
                                onCheckedChange = { checked -> onSetHidden(entry, checked) },
                                stateDescriptionText = stringResource(
                                    if (hidden) R.string.status_hidden else R.string.status_visible,
                                ),
                                labelMaxLines = 1,
                                showDivider = index != allApps.lastIndex,
                            )
                        }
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
    page: SettingsPage,
    fontSize: FontSizeOption,
    loadState: AppLoadState = AppLoadState.Loaded(PreviewApps),
) {
    XypiFontScaleProvider(fontSize) {
        XypiTheme {
            SettingsPreviewContent(page = page, fontSize = fontSize, loadState = loadState)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewMenuDark() {
    SettingsPreview(page = SettingsPage.Menu, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewMenuLargeFont() {
    SettingsPreview(page = SettingsPage.Menu, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewPermissionsDark() {
    SettingsPreview(page = SettingsPage.Permissions, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewPermissionsLargeFont() {
    SettingsPreview(page = SettingsPage.Permissions, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLimitsDark() {
    SettingsPreview(page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewLimitsLargeFont() {
    SettingsPreview(page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLimitsFailed() {
    SettingsPreview(
        page = SettingsPage.Limits,
        fontSize = FontSizeOption.Normal,
        loadState = AppLoadState.Failed,
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewRailDark() {
    SettingsPreview(page = SettingsPage.Rail, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewRailLargeFont() {
    SettingsPreview(page = SettingsPage.Rail, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewFontSizeDark() {
    SettingsPreview(page = SettingsPage.FontSize, fontSize = FontSizeOption.Large)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewFontSizeLargeFont() {
    SettingsPreview(page = SettingsPage.FontSize, fontSize = FontSizeOption.Large)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenDark() {
    SettingsPreview(page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewHiddenLargeFont() {
    SettingsPreview(page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenFailed() {
    SettingsPreview(
        page = SettingsPage.Hidden,
        fontSize = FontSizeOption.Normal,
        loadState = AppLoadState.Failed,
    )
}
