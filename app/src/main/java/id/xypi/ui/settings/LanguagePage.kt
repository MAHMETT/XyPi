package id.xypi.ui.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.CheckRow
import id.xypi.ui.components.DebouncedSearchField
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.groupedRowShape
import id.xypi.ui.theme.Space

@Composable
internal fun LanguagePage(
    title: String,
    onBack: () -> Unit,
    languageOptions: List<LanguageOption>,
    selectedLanguageTag: String?,
    onLanguageChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var debouncedQuery by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val followSystemLabel = stringResource(R.string.language_follow_system)
    val rows = remember(languageOptions, debouncedQuery, followSystemLabel) {
        val normalizedQuery = normalizeLanguageSearch(debouncedQuery)
        val showFollowSystem = normalizedQuery.isEmpty() ||
            normalizeLanguageSearch(followSystemLabel).contains(normalizedQuery)
        val visibleOptions = languageOptions.filter { option ->
            normalizedQuery.isEmpty() ||
                normalizeLanguageSearch(option.endonym).contains(normalizedQuery) ||
                normalizeLanguageSearch(option.languageTag).contains(normalizedQuery)
        }
        buildList<Pair<String?, String>> {
            if (showFollowSystem) add(null to followSystemLabel)
            visibleOptions.forEach { add(it.languageTag to it.endonym) }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
    ) {
        item(contentType = "header") {
            SettingsHeader(title = title, onBack = onBack)
        }
        item(contentType = "search") {
            DebouncedSearchField(
                placeholder = stringResource(R.string.language_search_hint),
                clearContentDescription = stringResource(R.string.language_search_clear),
                onDebouncedQueryChange = { debouncedQuery = it },
                modifier = Modifier.padding(bottom = Space.xs),
            )
        }
        if (rows.isEmpty()) {
            item(contentType = "message") {
                SectionFooter(text = stringResource(R.string.language_search_no_results))
            }
        } else {
            itemsIndexed(
                items = rows,
                key = { _, row -> row.first ?: "follow_system" },
                contentType = { _, _ -> "language" },
            ) { index, row ->
                val tag = row.first
                val selected = if (tag == null) {
                    selectedLanguageTag == null
                } else {
                    languageTagMatches(selectedLanguageTag, tag)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = groupedRowShape(index, rows.size),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    CheckRow(
                        label = row.second,
                        selected = selected,
                        onClick = { onLanguageChange(tag) },
                        role = Role.RadioButton,
                        showDivider = index != rows.lastIndex,
                    )
                }
            }
        }
        item(contentType = "footer") {
            Spacer(Modifier.height(Space.xs))
            SectionFooter(text = stringResource(R.string.language_fallback_note))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLanguageDark() {
    SettingsPreview(page = SettingsPage.Language, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewLanguageLargeFont() {
    SettingsPreview(page = SettingsPage.Language, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, locale = "en")
@Composable
private fun SettingsPreviewLanguageLocaleEn() {
    SettingsPreview(page = SettingsPage.Language, fontSize = FontSizeOption.Normal)
}
