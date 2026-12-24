package id.xypi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.ui.theme.Card
import id.xypi.ui.theme.Separator
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = XypiShapes.card,
        color = Card,
    ) {
        Column(content = content)
    }
}

@Composable
fun CardDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Sizes.pageMargin),
        thickness = Sizes.stroke,
        color = Separator,
    )
}

// Bentuk baris agar sekumpulan baris lazy terbaca sebagai satu kartu tanpa kartu bersarang.
fun groupedRowShape(index: Int, count: Int): Shape = when {
    count <= 1 -> XypiShapes.card
    index == 0 -> XypiShapes.cardTop
    index == count - 1 -> XypiShapes.cardBottom
    else -> XypiShapes.flat
}

@Composable
private fun GroupedPreviewContent() {
    XypiTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            SectionHeader("Tampilan")
            Spacer(Modifier.height(Space.xs))
            GroupedCard {
                ValueRow(
                    label = "Posisi rel huruf",
                    value = "Kanan",
                    onClick = {},
                    expanded = false,
                )
                CardDivider()
                SwitchRow(
                    label = "Kolom pencarian",
                    checked = true,
                    onCheckedChange = {},
                    stateDescriptionText = "Aktif",
                )
                CardDivider()
                SwitchRow(
                    label = "Layanan batas waktu",
                    checked = false,
                    onCheckedChange = {},
                    stateDescriptionText = "Mati",
                )
                CardDivider()
                ValueRow(
                    label = "Baris nonaktif",
                    value = "Mati",
                    onClick = {},
                    enabled = false,
                )
            }
            Spacer(Modifier.height(Space.md))
            SectionHeader("Pilihan")
            Spacer(Modifier.height(Space.xs))
            GroupedCard {
                CheckRow(
                    label = "Kiri",
                    selected = false,
                    onClick = {},
                    role = Role.RadioButton,
                )
                CardDivider()
                CheckRow(
                    label = "Kanan",
                    selected = true,
                    onClick = {},
                    role = Role.RadioButton,
                )
                CardDivider()
                CheckRow(
                    label = "Aplikasi terpilih",
                    selected = true,
                    onClick = {},
                    role = Role.Checkbox,
                )
            }
            Spacer(Modifier.height(Space.md))
            GroupedCard {
                ActionRow(label = "WhatsApp", onClick = {}, onLongClick = {}, onLongClickLabel = "Menu aplikasi")
                CardDivider()
                ActionRow(label = "Aplikasi nonaktif", onClick = {}, enabled = false)
            }
            Spacer(Modifier.height(Space.md))
            SearchField(
                value = "",
                onValueChange = {},
                placeholder = "Cari aplikasi",
                clearContentDescription = "Hapus pencarian",
            )
            Spacer(Modifier.height(Space.xs))
            SearchField(
                value = "whatsapp",
                onValueChange = {},
                placeholder = "Cari aplikasi",
                clearContentDescription = "Hapus pencarian",
            )
            Spacer(Modifier.height(Space.md))
            GroupedCard {
                XypiTextField(
                    value = "12",
                    onValueChange = {},
                    label = "Menit (1-120)",
                    placeholder = "Menit",
                    helperText = "Masukkan angka 1-120.",
                    errorText = "Masukkan angka 1-120.",
                    keyboardOptions = KeyboardOptions.Default,
                    modifier = Modifier.padding(Sizes.pageMargin),
                )
                CardDivider()
                SheetActionRow(label = "Tidak jadi", onClick = {}, emphasized = true)
                CardDivider()
                SheetActionRow(label = "Buka", onClick = {}, emphasized = false, enabled = false)
                CardDivider()
                SheetActionRow(label = "Sembunyikan", onClick = {}, emphasized = false, destructive = true)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1100)
@Composable
private fun GroupedPreviewDark() {
    GroupedPreviewContent()
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1600, fontScale = 2f)
@Composable
private fun GroupedPreviewLargeFont() {
    GroupedPreviewContent()
}
