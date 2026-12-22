package id.xypi.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.FontSizeOption
import id.xypi.data.UserAppSettingsLogic
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme

private enum class SettingsPage { Menu, Permissions, Limits, Pause, Rail, FontSize, Hidden }

@Composable
fun SettingsScreen(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    serviceRunning: Boolean,
    apps: List<AppEntry>,
    hiddenApps: List<AppEntry>,
    limits: Map<String, Int>,
    pauseDurationSeconds: Int,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onToggleServiceClick: () -> Unit,
    onSetLimit: (String, Int?) -> Unit,
    onSetPauseDuration: (Int) -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
    onFontSizeChange: (FontSizeOption) -> Unit,
    onUnhide: (AppEntry) -> Unit,
    onBack: () -> Unit,
    showSearchBar: Boolean,
    onToggleSearchBar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by remember { mutableStateOf(SettingsPage.Menu) }
    var limitEntry by remember { mutableStateOf<AppEntry?>(null) }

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
        hiddenApps = hiddenApps,
        limits = limits,
        pauseDurationSeconds = pauseDurationSeconds,
        railSide = railSide,
        fontSize = fontSize,
        customLabels = customLabels,
        onUsagePermissionClick = onUsagePermissionClick,
        onOverlayPermissionClick = onOverlayPermissionClick,
        onNotificationsPermissionClick = onNotificationsPermissionClick,
        onToggleServiceClick = onToggleServiceClick,
        onLimitClick = { limitEntry = it },
        onSetPauseDuration = onSetPauseDuration,
        onRailSideChange = onRailSideChange,
        onFontSizeChange = onFontSizeChange,
        onUnhide = onUnhide,
        onBack = onBack,
        showSearchBar = showSearchBar,
        onToggleSearchBar = onToggleSearchBar,
        modifier = modifier,
    )

    limitEntry?.let { entry ->
        LimitPickerDialog(
            appLabel = AppListLogic.displayLabel(entry, customLabels),
            currentMinutes = limits[entry.packageName],
            onDismiss = { limitEntry = null },
            onSave = { minutes ->
                onSetLimit(entry.packageName, minutes)
                limitEntry = null
            },
        )
    }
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
    hiddenApps: List<AppEntry>,
    limits: Map<String, Int>,
    pauseDurationSeconds: Int,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onToggleServiceClick: () -> Unit,
    onLimitClick: (AppEntry) -> Unit,
    onSetPauseDuration: (Int) -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
    onFontSizeChange: (FontSizeOption) -> Unit,
    onUnhide: (AppEntry) -> Unit,
    onBack: () -> Unit,
    showSearchBar: Boolean,
    onToggleSearchBar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    key(page) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(start = 32.dp, top = 32.dp, end = 32.dp, bottom = 32.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (page == SettingsPage.Menu) {
                            onBack()
                        } else {
                            onPageChange(SettingsPage.Menu)
                        }
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.limit_back),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = stringResource(pageTitleRes(page)),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(Modifier.height(16.dp))

            when (page) {
                SettingsPage.Menu -> MenuPage(
                    usageGranted = usageGranted,
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    limitsCount = limits.size,
                    hiddenCount = hiddenApps.size,
                    pauseDurationSeconds = pauseDurationSeconds,
                    railSide = railSide,
                    fontSize = fontSize,
                    showSearchBar = showSearchBar,
                    onPageChange = onPageChange,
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

                SettingsPage.Limits -> LimitsPage(
                    apps = apps,
                    limits = limits,
                    customLabels = customLabels,
                    onLimitClick = onLimitClick,
                )

                SettingsPage.Pause -> PausePage(
                    pauseDurationSeconds = pauseDurationSeconds,
                    onSetPauseDuration = onSetPauseDuration,
                )

                SettingsPage.Rail -> RailPage(
                    railSide = railSide,
                    onRailSideChange = onRailSideChange,
                )

                SettingsPage.FontSize -> FontSizePage(
                    fontSize = fontSize,
                    onFontSizeChange = onFontSizeChange,
                )

                SettingsPage.Hidden -> HiddenPage(
                    hiddenApps = hiddenApps,
                    customLabels = customLabels,
                    onUnhide = onUnhide,
                )
            }
        }
    }
}

private fun pageTitleRes(page: SettingsPage): Int = when (page) {
    SettingsPage.Menu -> R.string.settings_title
    SettingsPage.Permissions -> R.string.settings_permissions_title
    SettingsPage.Limits -> R.string.settings_limits_title
    SettingsPage.Pause -> R.string.settings_pause_title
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
    pauseDurationSeconds: Int,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    showSearchBar: Boolean,
    onPageChange: (SettingsPage) -> Unit,
    onToggleSearchBar: () -> Unit,
) {
    val activePermissions = listOf(usageGranted, overlayGranted, notificationsGranted).count { it }
    MenuRow(
        label = stringResource(R.string.settings_permissions_title),
        summary = stringResource(R.string.settings_permissions_summary, activePermissions),
        onClick = { onPageChange(SettingsPage.Permissions) },
    )
    MenuRow(
        label = stringResource(R.string.settings_limits_title),
        summary = stringResource(R.string.settings_limits_count, limitsCount),
        onClick = { onPageChange(SettingsPage.Limits) },
    )
    MenuRow(
        label = stringResource(R.string.settings_pause_title),
        summary = stringResource(R.string.settings_pause_seconds, pauseDurationSeconds),
        onClick = { onPageChange(SettingsPage.Pause) },
    )
    MenuRow(
        label = stringResource(R.string.settings_rail_title),
        summary = stringResource(
            if (railSide == AlphabetRailSide.Right) {
                R.string.settings_rail_right
            } else {
                R.string.settings_rail_left
            },
        ),
        onClick = { onPageChange(SettingsPage.Rail) },
    )
    MenuRow(
        label = stringResource(R.string.settings_menu_font_size),
        summary = fontSizeLabel(fontSize),
        onClick = { onPageChange(SettingsPage.FontSize) },
    )
    SettingsRow(
        label = stringResource(R.string.settings_search_bar),
        status = stringResource(
            if (showSearchBar) R.string.status_active else R.string.status_inactive,
        ),
        active = showSearchBar,
        onClick = onToggleSearchBar,
        labelStyle = MaterialTheme.typography.titleLarge,
    )
    MenuRow(
        label = stringResource(R.string.settings_hidden_title),
        summary = stringResource(R.string.settings_limits_count, hiddenCount),
        onClick = { onPageChange(SettingsPage.Hidden) },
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
        SettingsRow(
            label = stringResource(R.string.limit_notification_title),
            status = stringResource(R.string.status_active),
            active = true,
            onClick = onToggleServiceClick,
        )
    } else {
        SettingsRow(
            label = stringResource(R.string.settings_service_inactive),
            status = null,
            active = false,
            onClick = onToggleServiceClick,
        )
    }
    SettingsRow(
        label = stringResource(R.string.settings_usage_permission),
        status = permissionStatus(usageGranted),
        active = usageGranted,
        onClick = onUsagePermissionClick,
    )
    Rationale(R.string.t1_usage_rationale)
    SettingsRow(
        label = stringResource(R.string.settings_overlay_permission),
        status = permissionStatus(overlayGranted),
        active = overlayGranted,
        onClick = onOverlayPermissionClick,
    )
    Rationale(R.string.t1_overlay_rationale)
    SettingsRow(
        label = stringResource(R.string.settings_notifications_permission),
        status = permissionStatus(notificationsGranted),
        active = notificationsGranted,
        onClick = onNotificationsPermissionClick,
    )
}

@Composable
private fun LimitsPage(
    apps: List<AppEntry>,
    limits: Map<String, Int>,
    customLabels: Map<String, String>,
    onLimitClick: (AppEntry) -> Unit,
) {
    if (apps.isEmpty()) {
        MutedText(R.string.drawer_empty)
    } else {
        apps.forEach { entry ->
            val limitMinutes = limits[entry.packageName]
            SettingsRow(
                label = AppListLogic.displayLabel(entry, customLabels),
                status = if (limitMinutes == null) {
                    stringResource(R.string.settings_no_limit)
                } else {
                    stringResource(R.string.settings_limit_minutes, limitMinutes)
                },
                active = limitMinutes != null,
                onClick = { onLimitClick(entry) },
                labelStyle = MaterialTheme.typography.headlineSmall,
            )
        }
    }
}

@Composable
private fun PausePage(
    pauseDurationSeconds: Int,
    onSetPauseDuration: (Int) -> Unit,
) {
    UserAppSettingsLogic.PAUSE_DURATIONS.forEach { seconds ->
        val selected = seconds == pauseDurationSeconds
        SettingsRow(
            label = stringResource(R.string.settings_pause_seconds, seconds),
            status = if (selected) stringResource(R.string.status_active) else null,
            active = selected,
            onClick = { onSetPauseDuration(seconds) },
        )
    }
}

@Composable
private fun RailPage(
    railSide: AlphabetRailSide,
    onRailSideChange: (AlphabetRailSide) -> Unit,
) {
    val rightSelected = railSide == AlphabetRailSide.Right
    SettingsRow(
        label = stringResource(R.string.settings_rail_right),
        status = if (rightSelected) stringResource(R.string.status_active) else null,
        active = rightSelected,
        onClick = { onRailSideChange(AlphabetRailSide.Right) },
    )
    SettingsRow(
        label = stringResource(R.string.settings_rail_left),
        status = if (!rightSelected) stringResource(R.string.status_active) else null,
        active = !rightSelected,
        onClick = { onRailSideChange(AlphabetRailSide.Left) },
    )
}

@Composable
private fun FontSizePage(
    fontSize: FontSizeOption,
    onFontSizeChange: (FontSizeOption) -> Unit,
) {
    Text(
        text = stringResource(R.string.settings_font_size_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
    FontSizeOption.entries.forEach { option ->
        val selected = option == fontSize
        SettingsRow(
            label = fontSizeLabel(option),
            status = if (selected) stringResource(R.string.status_active) else null,
            active = selected,
            onClick = { onFontSizeChange(option) },
        )
    }
    Text(
        text = stringResource(R.string.settings_font_size_preview_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 32.dp, bottom = 8.dp),
    )
    val density = LocalDensity.current
    val selectedOption = fontSize
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density * (selectedOption.factor / fontSize.factor),
            fontScale = density.fontScale,
        ),
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = stringResource(R.string.settings_font_size_preview_app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.settings_font_size_preview_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                text = stringResource(R.string.settings_font_size_preview_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun HiddenPage(
    hiddenApps: List<AppEntry>,
    customLabels: Map<String, String>,
    onUnhide: (AppEntry) -> Unit,
) {
    if (hiddenApps.isEmpty()) {
        MutedText(R.string.settings_hidden_empty)
    } else {
        hiddenApps.forEach { entry ->
            SettingsRow(
                label = AppListLogic.displayLabel(entry, customLabels),
                status = stringResource(R.string.settings_unhide),
                active = false,
                onClick = { onUnhide(entry) },
                labelStyle = MaterialTheme.typography.headlineSmall,
            )
        }
    }
}

@Composable
private fun MenuRow(
    label: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .background(if (pressed) MaterialTheme.colorScheme.outline else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Rationale(textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun MutedText(textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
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

@Composable
private fun SettingsRow(
    label: String,
    status: String?,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelStyle: TextStyle? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .background(if (pressed) MaterialTheme.colorScheme.outline else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = label,
            style = labelStyle ?: MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = if (status == null) Int.MAX_VALUE else 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (status != null) {
            Text(
                text = status,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (active) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
            )
        }
    }
}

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

private val PreviewHiddenApps = listOf(
    previewEntry("Chrome"),
)

@Composable
private fun SettingsPreviewContent(
    page: SettingsPage,
    fontSize: FontSizeOption,
) {
    SettingsContent(
        page = page,
        onPageChange = {},
        usageGranted = true,
        overlayGranted = false,
        notificationsGranted = true,
        serviceRunning = true,
        apps = PreviewApps,
        hiddenApps = PreviewHiddenApps,
        limits = mapOf(PreviewApps[0].packageName to 30),
        pauseDurationSeconds = 10,
        railSide = AlphabetRailSide.Right,
        fontSize = fontSize,
        customLabels = mapOf(PreviewApps[1].identityKey() to "WhatsApp Bisnis"),
        onUsagePermissionClick = {},
        onOverlayPermissionClick = {},
        onNotificationsPermissionClick = {},
        onToggleServiceClick = {},
        onLimitClick = {},
        onSetPauseDuration = {},
        onRailSideChange = {},
        onFontSizeChange = {},
        onUnhide = {},
        onBack = {},
        showSearchBar = true,
        onToggleSearchBar = {},
    )
}

@Composable
private fun SettingsPreview(
    darkTheme: Boolean,
    page: SettingsPage,
    fontSize: FontSizeOption,
) {
    XypiFontScaleProvider(fontSize) {
        XypiTheme(darkTheme = darkTheme) {
            SettingsPreviewContent(page = page, fontSize = fontSize)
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
