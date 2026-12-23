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
import androidx.compose.ui.unit.em
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@Composable
fun PageTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier,
    )
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.04.em),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
fun SectionFooter(text: String, modifier: Modifier = Modifier) {
    NoteText(text = text, modifier = modifier)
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
private fun TextPreviewContent() {
    XypiTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            PageTitle("Pengaturan")
            Spacer(Modifier.height(Space.sm))
            SectionHeader("Tampilan")
            Spacer(Modifier.height(Space.xs))
            NoteText("Contoh teks keterangan di bawah judul.")
            Spacer(Modifier.height(Space.xs))
            SectionFooter("Footer bagian.")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TextPreviewDark() {
    TextPreviewContent()
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun TextPreviewLargeFont() {
    TextPreviewContent()
}
