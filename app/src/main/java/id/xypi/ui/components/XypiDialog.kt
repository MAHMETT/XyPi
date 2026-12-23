package id.xypi.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@Composable
fun XypiDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
    actions: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Space.md),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = modifier
                    .widthIn(max = Sizes.dialogMaxWidth)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = XypiShapes.dialog,
            ) {
                Column(
                    modifier = Modifier
                        .padding(Sizes.pageMargin)
                        .imePadding(),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(Space.sm))
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .weight(1f, fill = false),
                    ) {
                        content()
                    }
                    Spacer(Modifier.height(Space.md))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Space.xs),
                        horizontalAlignment = Alignment.End,
                    ) {
                        actions()
                    }
                }
            }
        }
    }
}

// Catatan: Dialog tidak ter-render di preview statis; preview ini hanya menjaga kontrak kompilasi.
@Preview(showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun XypiDialogPreviewDark() {
    XypiTheme {
        XypiDialog(
            onDismissRequest = {},
            title = "Buka Instagram?",
            content = {
                NoteText("Pilih durasi untuk membuka aplikasi ini.")
            },
            actions = {
                TextAction(label = "Tidak jadi", onClick = {})
                TextAction(label = "Buka", onClick = {}, emphasized = false)
            },
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640, fontScale = 2f)
@Composable
private fun XypiDialogPreviewLargeFont() {
    XypiTheme {
        XypiDialog(
            onDismissRequest = {},
            title = "Buka Instagram?",
            content = {
                NoteText("Pilih durasi untuk membuka aplikasi ini.")
            },
            actions = {
                TextAction(label = "Tidak jadi", onClick = {})
                TextAction(label = "Buka", onClick = {}, emphasized = false)
            },
        )
    }
}
