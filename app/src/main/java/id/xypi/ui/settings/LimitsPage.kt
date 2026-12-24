package id.xypi.ui.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.DebouncedSearchField
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.SwitchRow
import id.xypi.ui.components.groupedRowShape
import id.xypi.ui.theme.Space

@Composable
internal fun LimitsPage(
    title: String,
    onBack: () -> Unit,
    helperText: String,
    loadState: AppLoadState,
    apps: List<AppEntry>,
    disturbingKeys: Set<String>,
    customLabels: Map<String, String>,
    onToggleLimitActive: (AppEntry) -> Unit,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var appliedQuery by rememberSaveable { mutableStateOf("") }
    val visibleApps = remember(apps, customLabels, appliedQuery) {
        AppListLogic.filterApps(apps, appliedQuery, customLabels)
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
                if (apps.isEmpty()) {
                    item(contentType = "message") {
                        StateMessage(text = stringResource(R.string.drawer_empty))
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
                            val active = entryKey in disturbingKeys
                            AppSwitchRow(
                                entry = entry,
                                label = AppListLogic.displayLabel(entry, customLabels),
                                checked = active,
                                stateDescriptionText = stringResource(
                                    if (active) R.string.status_active else R.string.status_inactive,
                                ),
                                shape = groupedRowShape(index, visibleApps.size),
                                showDivider = index != visibleApps.lastIndex,
                                onCheckedChange = { onToggleLimitActive(entry) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AppSwitchRow(
    entry: AppEntry,
    label: String,
    checked: Boolean,
    stateDescriptionText: String,
    shape: Shape,
    showDivider: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val latest by rememberUpdatedState(onCheckedChange)
    val stableOnCheckedChange = remember(entry) { { checked: Boolean -> latest(checked) } }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
    ) {
        SwitchRow(
            label = label,
            checked = checked,
            onCheckedChange = stableOnCheckedChange,
            stateDescriptionText = stateDescriptionText,
            labelMaxLines = 1,
            showDivider = showDivider,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLimitsDark() {
    SettingsPreview(page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewLimitsLargeFont() {
    SettingsPreview(page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLimitsFailed() {
    SettingsPreview(
        page = SettingsPage.Limits,
        fontSize = FontSizeOption.Normal,
        loadState = AppLoadState.Failed,
    )
}
