package id.xypi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@Composable
fun StateMessage(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    textAlign: TextAlign = TextAlign.Start,
) {
    Column(modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = textAlign,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(Space.sm))
            TextAction(label = actionLabel, onClick = onAction)
        }
    }
}

@Composable
private fun StateMessagePreviewContent() {
    XypiTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            StateMessage(
                text = "Belum ada pemakaian tercatat.",
                actionLabel = "Buka Pengaturan",
                onAction = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StateMessagePreviewDark() {
    StateMessagePreviewContent()
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun StateMessagePreviewLargeFont() {
    StateMessagePreviewContent()
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun StateMessagePreviewCentered() {
    XypiTheme {
        StateMessage(
            text = "Belum ada aplikasi tersembunyi. Tekan lama aplikasi, lalu pilih Sembunyikan.",
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        )
    }
}
