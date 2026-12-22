package id.xypi.ui.pause

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.components.SectionTitle
import id.xypi.ui.components.TextAction
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@Composable
fun BlockScreen(
    appLabel: String,
    onExtend: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    XypiScaffold(
        modifier = modifier,
        topMargin = 64.dp,
    ) {
        SectionTitle(text = stringResource(R.string.limit_overlay_body, appLabel))
        Spacer(Modifier.height(Space.xs))
        Text(
            text = stringResource(R.string.session_expired_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Space.lg))
        TextAction(
            label = stringResource(R.string.session_extend),
            onClick = onExtend,
        )
        TextAction(
            label = stringResource(R.string.session_exit),
            onClick = onExit,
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
