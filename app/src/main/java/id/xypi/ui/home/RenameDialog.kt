package id.xypi.ui.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.components.SheetActionRow
import id.xypi.ui.components.XypiDialog
import id.xypi.ui.components.XypiTextField
import id.xypi.ui.theme.XypiTheme

@Composable
fun RenameDialog(
    initialLabel: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by remember(initialLabel) { mutableStateOf(initialLabel) }

    XypiDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.rename_title),
        modifier = modifier,
        content = {
            XypiTextField(
                value = text,
                onValueChange = { text = it },
                label = stringResource(R.string.rename_hint),
                helperText = stringResource(R.string.rename_clear_hint),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        actions = {
            SheetActionRow(
                label = stringResource(R.string.rename_save),
                onClick = { onSave(text) },
                showDivider = true,
            )
            SheetActionRow(
                label = stringResource(R.string.rename_cancel),
                onClick = onDismiss,
                emphasized = false,
            )
        },
    )
}

@Composable
private fun RenameDialogPreviewContent() {
    XypiTheme {
        RenameDialog(
            initialLabel = "WhatsApp",
            onSave = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun RenameDialogPreviewDark() {
    RenameDialogPreviewContent()
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640, fontScale = 2f)
@Composable
private fun RenameDialogPreviewLargeFont() {
    RenameDialogPreviewContent()
}
