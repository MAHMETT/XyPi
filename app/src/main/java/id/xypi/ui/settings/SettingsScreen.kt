package id.xypi.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.UserAppSettingsLogic
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.theme.XypiTheme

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
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onToggleServiceClick: () -> Unit,
    onSetLimit: (String, Int?) -> Unit,
    onSetPauseDuration: (Int) -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
    onUnhide: (AppEntry) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var limitEntry by remember { mutableStateOf<AppEntry?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, top = 32.dp, end = 32.dp, bottom = 32.dp),
    ) {
        TextButton(
            onClick = onBack,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = stringResource(R.string.limit_back),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        SectionTitle(R.string.settings_permissions_title)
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

        SectionTitle(R.string.settings_limits_title)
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
                    onClick = { limitEntry = entry },
                )
            }
        }

        SectionTitle(R.string.settings_pause_title)
        UserAppSettingsLogic.PAUSE_DURATIONS.forEach { seconds ->
            val selected = seconds == pauseDurationSeconds
            SettingsRow(
                label = stringResource(R.string.settings_pause_seconds, seconds),
                status = if (selected) stringResource(R.string.status_active) else null,
                active = selected,
                onClick = { onSetPauseDuration(seconds) },
            )
        }

        SectionTitle(R.string.settings_rail_title)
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

        SectionTitle(R.string.settings_hidden_title)
        if (hiddenApps.isEmpty()) {
            MutedText(R.string.settings_hidden_empty)
        } else {
            hiddenApps.forEach { entry ->
                SettingsRow(
                    label = AppListLogic.displayLabel(entry, customLabels),
                    status = stringResource(R.string.settings_unhide),
                    active = false,
                    onClick = { onUnhide(entry) },
                )
            }
        }
    }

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
private fun SectionTitle(titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 32.dp, bottom = 8.dp),
    )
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
private fun SettingsRow(
    label: String,
    status: String?,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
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
            style = MaterialTheme.typography.bodyLarge,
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
private fun SettingsPreviewContent() {
    SettingsScreen(
        usageGranted = true,
        overlayGranted = false,
        notificationsGranted = true,
        serviceRunning = true,
        apps = PreviewApps,
        hiddenApps = PreviewHiddenApps,
        limits = mapOf(PreviewApps[0].packageName to 30),
        pauseDurationSeconds = 10,
        railSide = AlphabetRailSide.Right,
        customLabels = mapOf(PreviewApps[1].identityKey() to "WhatsApp Bisnis"),
        onUsagePermissionClick = {},
        onOverlayPermissionClick = {},
        onNotificationsPermissionClick = {},
        onToggleServiceClick = {},
        onSetLimit = { _, _ -> },
        onSetPauseDuration = {},
        onRailSideChange = {},
        onUnhide = {},
        onBack = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLight() {
    XypiTheme(darkTheme = false) {
        SettingsPreviewContent()
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewDark() {
    XypiTheme(darkTheme = true) {
        SettingsPreviewContent()
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        SettingsPreviewContent()
    }
}
