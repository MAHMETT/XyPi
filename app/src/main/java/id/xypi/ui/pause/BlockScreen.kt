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

@Composable
fun BlockScreen(
    appLabel: String,
    onExtend: () -> Unit,
    onExit: () -> Unit,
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
            onClick = onExit,
        )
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

@Composable
private fun BlockScreenPreviewContent(darkTheme: Boolean) {
    XypiTheme(darkTheme = darkTheme) {
        BlockScreen(
            appLabel = "Instagram",
            onExtend = {},
            onExit = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BlockScreenPreview() {
    BlockScreenPreviewContent(darkTheme = false)
}

@Preview(showBackground = true)
@Composable
private fun BlockScreenPreviewDark() {
    BlockScreenPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun BlockScreenPreviewLargeFont() {
    BlockScreenPreviewContent(darkTheme = false)
}
