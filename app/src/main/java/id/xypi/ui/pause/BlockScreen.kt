package id.xypi.ui.pause

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.components.SheetActionRow
import id.xypi.ui.components.XypiDialog
import id.xypi.ui.theme.XypiTheme

@Composable
fun BlockScreen(
    appLabel: String,
    onExtend: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    XypiDialog(
        onDismissRequest = onExit,
        title = stringResource(R.string.limit_overlay_body, appLabel),
        modifier = modifier,
        content = {
            Text(
                text = stringResource(R.string.session_expired_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        actions = {
            SheetActionRow(
                label = stringResource(R.string.session_exit),
                onClick = onExit,
                showDivider = true,
            )
            SheetActionRow(
                label = stringResource(R.string.session_extend),
                onClick = onExtend,
                emphasized = false,
            )
        },
    )
}

// Catatan: Dialog tidak ter-render di preview statis; preview ini hanya menjaga kontrak kompilasi.
@Preview(showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun BlockScreenPreviewDark() {
    XypiTheme {
        BlockScreen(
            appLabel = "Instagram",
            onExtend = {},
            onExit = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640, fontScale = 2f)
@Composable
private fun BlockScreenPreviewLargeFont() {
    XypiTheme {
        BlockScreen(
            appLabel = "Instagram",
            onExtend = {},
            onExit = {},
        )
    }
}
