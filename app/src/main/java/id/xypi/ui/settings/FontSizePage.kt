package id.xypi.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import id.xypi.R
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.CheckRow
import id.xypi.ui.components.GroupedCard
import id.xypi.ui.components.SectionHeader
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space

@Composable
internal fun FontSizePage(
    fontSize: FontSizeOption,
    onFontSizeChange: (FontSizeOption) -> Unit,
) {
    var selectedOption by remember(fontSize) { mutableStateOf(fontSize) }
    GroupedCard(modifier = Modifier.selectableGroup()) {
        FontSizeOption.entries.forEachIndexed { index, option ->
            CheckRow(
                label = fontSizeLabel(option),
                selected = option == selectedOption,
                onClick = {
                    selectedOption = option
                    onFontSizeChange(option)
                },
                role = Role.RadioButton,
                showDivider = index != FontSizeOption.entries.lastIndex,
            )
        }
    }
    Spacer(Modifier.height(Space.lg))
    SectionHeader(text = stringResource(R.string.settings_font_size_preview_title))
    Spacer(Modifier.height(Space.xs))
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density * (selectedOption.factor / fontSize.factor),
            fontScale = density.fontScale,
        ),
    ) {
        GroupedCard {
            Column(modifier = Modifier.padding(Sizes.pageMargin)) {
                Text(
                    text = stringResource(R.string.settings_font_size_preview_app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    text = stringResource(R.string.settings_font_size_preview_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    text = stringResource(R.string.settings_font_size_preview_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewFontSizeDark() {
    SettingsPreview(page = SettingsPage.FontSize, fontSize = FontSizeOption.Large)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewFontSizeLargeFont() {
    SettingsPreview(page = SettingsPage.FontSize, fontSize = FontSizeOption.Large)
}
