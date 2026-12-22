package id.xypi.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.theme.XypiTheme

@Composable
fun TestControlScreen(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    serviceRunning: Boolean,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onToggleServiceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.t1_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        PermissionRow(
            label = R.string.t1_usage_permission,
            granted = usageGranted,
            onClick = onUsagePermissionClick,
        )
        PermissionRow(
            label = R.string.t1_overlay_permission,
            granted = overlayGranted,
            onClick = onOverlayPermissionClick,
        )
        PermissionRow(
            label = R.string.t1_notification_permission,
            granted = notificationsGranted,
            onClick = onNotificationsPermissionClick,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.t1_usage_rationale),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.t1_overlay_rationale),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        TextButton(
            onClick = onToggleServiceClick,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = stringResource(
                    if (serviceRunning) R.string.t1_stop_service else R.string.t1_start_service,
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun PermissionRow(
    @StringRes label: Int,
    granted: Boolean,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TextButton(
            onClick = onClick,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier
                .weight(1f, fill = false)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = stringResource(if (granted) R.string.status_active else R.string.status_inactive),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (granted) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (granted) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TestControlScreenPreview() {
    XypiTheme(darkTheme = false) {
        TestControlScreen(
            usageGranted = true,
            overlayGranted = true,
            notificationsGranted = true,
            serviceRunning = true,
            onUsagePermissionClick = {},
            onOverlayPermissionClick = {},
            onNotificationsPermissionClick = {},
            onToggleServiceClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TestControlScreenPreviewDark() {
    XypiTheme(darkTheme = true) {
        TestControlScreen(
            usageGranted = false,
            overlayGranted = false,
            notificationsGranted = false,
            serviceRunning = false,
            onUsagePermissionClick = {},
            onOverlayPermissionClick = {},
            onNotificationsPermissionClick = {},
            onToggleServiceClick = {},
        )
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun TestControlScreenPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        TestControlScreen(
            usageGranted = true,
            overlayGranted = true,
            notificationsGranted = true,
            serviceRunning = true,
            onUsagePermissionClick = {},
            onOverlayPermissionClick = {},
            onNotificationsPermissionClick = {},
            onToggleServiceClick = {},
        )
    }
}
