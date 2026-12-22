package id.xypi.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@Composable
fun XypiDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = modifier,
            color = MaterialTheme.colorScheme.background,
            shape = XypiShapes.flat,
        ) {
            Column(
                modifier = Modifier
                    .padding(Space.lg)
                    .imePadding(),
            ) {
                SectionTitle(title)
                Spacer(Modifier.height(Space.sm))
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .weight(1f, fill = false),
                ) {
                    content()
                }
                Spacer(Modifier.height(Space.md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    content = actions,
                )
            }
        }
    }
}

// Catatan: Dialog tidak ter-render di preview statis; preview ini hanya menjaga kontrak kompilasi.
@Preview(showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun XypiDialogPreviewLight() {
    XypiTheme(darkTheme = false) {
        XypiDialog(
            onDismissRequest = {},
            title = "Buka Instagram?",
            content = {
                NoteText("Pilih durasi untuk membuka aplikasi ini.")
            },
            actions = {
                TextAction(label = "Buka", onClick = {})
                Spacer(Modifier.width(Space.xs))
                TextAction(label = "Tidak jadi", onClick = {})
            },
        )
    }
}
