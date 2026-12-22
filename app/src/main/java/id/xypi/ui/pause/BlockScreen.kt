package id.xypi.ui.pause

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.theme.XypiTheme

enum class BlockShowMode { DailyLimit, SessionExpired }

@Composable
fun BlockScreen(
    appLabel: String,
    usedMinutes: Int,
    limitMinutes: Int,
    bonusAvailable: Boolean,
    onBack: () -> Unit,
    onAddFiveMinutes: () -> Unit,
    onExtend: () -> Unit,
    mode: BlockShowMode,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, top = 64.dp, end = 32.dp, bottom = 32.dp),
    ) {
        Text(
            text = stringResource(R.string.limit_overlay_body, appLabel),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        if (mode == BlockShowMode.SessionExpired) {
            Text(
                text = stringResource(R.string.session_expired_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(32.dp))
            BlockActionButton(
                label = stringResource(R.string.session_extend),
                onClick = onExtend,
            )
            BlockActionButton(
                label = stringResource(R.string.session_exit),
                onClick = onBack,
            )
        } else {
            Text(
                text = stringResource(
                    R.string.limit_overlay_progress,
                    usedMinutes,
                    limitMinutes,
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(32.dp))
            BlockActionButton(
                label = stringResource(R.string.limit_back),
                onClick = onBack,
            )
            if (bonusAvailable) {
                BlockActionButton(
                    label = stringResource(R.string.limit_add_five),
                    onClick = onAddFiveMinutes,
                )
            }
        }
    }
}

@Composable
private fun BlockActionButton(
    label: String,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.onBackground,
        ),
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BlockScreenPreview() {
    XypiTheme(darkTheme = false) {
        BlockScreen(
            appLabel = "Instagram",
            usedMinutes = 30,
            limitMinutes = 30,
            bonusAvailable = true,
            onBack = {},
            onAddFiveMinutes = {},
            onExtend = {},
            mode = BlockShowMode.DailyLimit,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BlockScreenPreviewDark() {
    XypiTheme(darkTheme = true) {
        BlockScreen(
            appLabel = "Instagram",
            usedMinutes = 30,
            limitMinutes = 30,
            bonusAvailable = true,
            onBack = {},
            onAddFiveMinutes = {},
            onExtend = {},
            mode = BlockShowMode.DailyLimit,
        )
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun BlockScreenPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        BlockScreen(
            appLabel = "Instagram",
            usedMinutes = 30,
            limitMinutes = 30,
            bonusAvailable = true,
            onBack = {},
            onAddFiveMinutes = {},
            onExtend = {},
            mode = BlockShowMode.DailyLimit,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BlockScreenPreviewBonusUsed() {
    XypiTheme(darkTheme = false) {
        BlockScreen(
            appLabel = "Instagram",
            usedMinutes = 35,
            limitMinutes = 30,
            bonusAvailable = false,
            onBack = {},
            onAddFiveMinutes = {},
            onExtend = {},
            mode = BlockShowMode.DailyLimit,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BlockScreenPreviewSessionExpired() {
    XypiTheme(darkTheme = false) {
        BlockScreen(
            appLabel = "Instagram",
            usedMinutes = 0,
            limitMinutes = 0,
            bonusAvailable = false,
            onBack = {},
            onAddFiveMinutes = {},
            onExtend = {},
            mode = BlockShowMode.SessionExpired,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BlockScreenPreviewSessionExpiredDark() {
    XypiTheme(darkTheme = true) {
        BlockScreen(
            appLabel = "Instagram",
            usedMinutes = 0,
            limitMinutes = 0,
            bonusAvailable = false,
            onBack = {},
            onAddFiveMinutes = {},
            onExtend = {},
            mode = BlockShowMode.SessionExpired,
        )
    }
}
