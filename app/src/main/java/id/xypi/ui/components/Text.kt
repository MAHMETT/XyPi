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
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier,
    )
}

@Composable
fun NoteText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
private fun TextPreviewContent(darkTheme: Boolean) {
    XypiTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            SectionTitle("Pengaturan")
            Spacer(Modifier.height(Space.xs))
            NoteText("Contoh teks keterangan di bawah judul.")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TextPreviewLight() {
    TextPreviewContent(darkTheme = false)
}

@Preview(showBackground = true)
@Composable
private fun TextPreviewDark() {
    TextPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun TextPreviewLargeFont() {
    TextPreviewContent(darkTheme = false)
}
