package id.xypi.ui.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.GroupedCard
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.SectionHeader
import id.xypi.ui.components.SwitchRow
import id.xypi.ui.components.ValueRow
import id.xypi.ui.theme.Space

@Composable
internal fun PermissionsPage(
    serviceRunning: Boolean,
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    accessibilityGranted: Boolean,
    onToggleServiceClick: () -> Unit,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onAccessibilityPermissionClick: () -> Unit,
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
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_permission_accessibility),
            value = permissionStatus(accessibilityGranted),
            onClick = onAccessibilityPermissionClick,
        )
    }
    Spacer(Modifier.height(Space.xs))
    SectionFooter(text = stringResource(R.string.t1_usage_rationale))
    Spacer(Modifier.height(Space.xs))
    SectionFooter(text = stringResource(R.string.t1_overlay_rationale))
}

@Composable
internal fun permissionStatus(granted: Boolean): String =
    stringResource(if (granted) R.string.status_active else R.string.status_inactive)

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
