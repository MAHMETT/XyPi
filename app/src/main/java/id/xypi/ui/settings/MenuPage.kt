package id.xypi.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.ChoiceDropdownMenuItem
import id.xypi.ui.components.GroupedCard
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.SectionHeader
import id.xypi.ui.components.SwitchRow
import id.xypi.ui.components.ValueRow
import id.xypi.ui.components.XypiDropdownMenu
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.theme.Space

@Composable
internal fun MenuPage(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    limitsCount: Int,
    hiddenCount: Int,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    languageOptions: List<LanguageOption>,
    selectedLanguageTag: String?,
    showSearchBar: Boolean,
    onPageChange: (SettingsPage) -> Unit,
    onHiddenClick: () -> Unit,
    onToggleSearchBar: () -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
) {
    var railExpanded by remember { mutableStateOf(false) }
    val activePermissions = listOf(usageGranted, overlayGranted, notificationsGranted).count { it }
    val languageEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val languageValue = if (selectedLanguageTag == null) {
        stringResource(R.string.language_auto)
    } else {
        languageOptions.firstOrNull {
            languageTagMatches(selectedLanguageTag, it.languageTag)
        }?.endonym ?: stringResource(R.string.language_auto)
    }
    SectionHeader(text = stringResource(R.string.settings_section_general))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        ValueRow(
            label = stringResource(R.string.settings_permissions_title),
            value = stringResource(R.string.settings_permissions_summary, activePermissions),
            onClick = { onPageChange(SettingsPage.Permissions) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_limits_title),
            value = stringResource(R.string.settings_limits_count, limitsCount),
            onClick = { onPageChange(SettingsPage.Limits) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_hidden_title),
            value = stringResource(R.string.settings_limits_count, hiddenCount),
            onClick = onHiddenClick,
        )
    }
    Spacer(Modifier.height(Space.lg))
    SectionHeader(text = stringResource(R.string.settings_section_appearance))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        SwitchRow(
            label = stringResource(R.string.settings_search_bar),
            checked = showSearchBar,
            onCheckedChange = { onToggleSearchBar() },
            stateDescriptionText = stringResource(
                if (showSearchBar) R.string.status_active else R.string.status_inactive,
            ),
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_rail_title),
            value = stringResource(
                if (railSide == AlphabetRailSide.Right) {
                    R.string.settings_rail_right
                } else {
                    R.string.settings_rail_left
                },
            ),
            onClick = { railExpanded = !railExpanded },
            expanded = railExpanded,
            showDivider = true,
            dropdownMenu = {
                XypiDropdownMenu(
                    expanded = railExpanded,
                    onDismissRequest = { railExpanded = false },
                ) {
                    ChoiceDropdownMenuItem(
                        text = stringResource(R.string.settings_rail_right),
                        selected = railSide == AlphabetRailSide.Right,
                        onClick = {
                            railExpanded = false
                            onRailSideChange(AlphabetRailSide.Right)
                        },
                    )
                    ChoiceDropdownMenuItem(
                        text = stringResource(R.string.settings_rail_left),
                        selected = railSide == AlphabetRailSide.Left,
                        onClick = {
                            railExpanded = false
                            onRailSideChange(AlphabetRailSide.Left)
                        },
                    )
                }
            },
        )
        ValueRow(
            label = stringResource(R.string.settings_menu_font_size),
            value = fontSizeLabel(fontSize),
            onClick = { onPageChange(SettingsPage.FontSize) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.language_title),
            value = languageValue,
            onClick = { if (languageEnabled) onPageChange(SettingsPage.Language) },
            enabled = languageEnabled,
        )
    }
    if (!languageEnabled) {
        Spacer(Modifier.height(Space.xs))
        SectionFooter(text = stringResource(R.string.language_api_note))
    }
}

@Composable
internal fun fontSizeLabel(option: FontSizeOption): String = stringResource(
    when (option) {
        FontSizeOption.Small -> R.string.font_size_small
        FontSizeOption.Normal -> R.string.font_size_normal
        FontSizeOption.Large -> R.string.font_size_large
        FontSizeOption.ExtraLarge -> R.string.font_size_extra_large
    },
)

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewMenuDark() {
    SettingsPreview(page = SettingsPage.Menu, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewMenuLargeFont() {
    SettingsPreview(page = SettingsPage.Menu, fontSize = FontSizeOption.Normal)
}
