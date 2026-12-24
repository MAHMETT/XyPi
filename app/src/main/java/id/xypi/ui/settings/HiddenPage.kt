package id.xypi.ui.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.DebouncedSearchField
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.groupedRowShape
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space

@Composable
internal fun HiddenPage(
    title: String,
    onBack: () -> Unit,
    helperText: String,
    loadState: AppLoadState,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    customLabels: Map<String, String>,
    onSetHidden: (AppEntry, Boolean) -> Unit,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var appliedQuery by rememberSaveable { mutableStateOf("") }
    val visibleApps = remember(allApps, customLabels, appliedQuery) {
        AppListLogic.filterApps(allApps, appliedQuery, customLabels)
    }
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item(contentType = "header") {
            SettingsHeader(
                title = title,
                onBack = onBack,
                supportingText = helperText,
            )
        }
        when (loadState) {
            AppLoadState.Loading -> item(contentType = "message") {
                StateMessage(text = stringResource(R.string.common_loading_apps))
            }

            AppLoadState.Failed -> item(contentType = "message") {
                StateMessage(
                    text = stringResource(R.string.common_load_failed_apps),
                    actionLabel = stringResource(R.string.common_retry),
                    onAction = onRetryLoadApps,
                )
            }

            is AppLoadState.Loaded -> {
                if (loadState.partialFailure) {
                    item(contentType = "message") {
                        StateMessage(
                            text = stringResource(R.string.common_partial_apps_warning),
                            actionLabel = stringResource(R.string.common_retry),
                            onAction = onRetryLoadApps,
                        )
                    }
                }
                if (allApps.isEmpty()) {
                    item(contentType = "message") {
                        StateMessage(
                            text = stringResource(R.string.drawer_empty),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = Sizes.pageMargin),
                        )
                    }
                } else {
                    item(contentType = "search") {
                        DebouncedSearchField(
                            placeholder = stringResource(R.string.drawer_search_hint),
                            clearContentDescription = stringResource(R.string.drawer_search_clear),
                            onDebouncedQueryChange = { appliedQuery = it },
                            modifier = Modifier.padding(bottom = Space.xs),
                        )
                    }
                    if (visibleApps.isEmpty()) {
                        item(contentType = "message") {
                            StateMessage(text = stringResource(R.string.drawer_search_no_results))
                        }
                    } else {
                        itemsIndexed(
                            items = visibleApps,
                            key = { _, entry -> entry.identityKey() },
                            contentType = { _, _ -> "app" },
                        ) { index, entry ->
                            val entryKey = entry.identityKey()
                            val hidden = entryKey in hiddenKeys
                            AppSwitchRow(
                                entry = entry,
                                label = AppListLogic.displayLabel(entry, customLabels),
                                checked = hidden,
                                stateDescriptionText = stringResource(
                                    if (hidden) R.string.status_hidden else R.string.status_visible,
                                ),
                                shape = groupedRowShape(index, visibleApps.size),
                                showDivider = index != visibleApps.lastIndex,
                                onCheckedChange = { checked -> onSetHidden(entry, checked) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenDark() {
    SettingsPreview(page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewHiddenLargeFont() {
    SettingsPreview(page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenFailed() {
    SettingsPreview(
        page = SettingsPage.Hidden,
        fontSize = FontSizeOption.Normal,
        loadState = AppLoadState.Failed,
    )
}
