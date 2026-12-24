package id.xypi.ui.cleaner

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.CleanerListLogic
import id.xypi.data.CleanerRow
import id.xypi.ui.components.DebouncedSearchField
import id.xypi.ui.components.NoteText
import id.xypi.ui.components.PageHeader
import id.xypi.ui.components.PartialAppsBanner
import id.xypi.ui.components.PrimaryAction
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.SubtitleCheckRow
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.groupedRowShape
import id.xypi.ui.components.previewEntry
import id.xypi.ui.theme.Separator
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@Composable
fun CleanerScreen(
    loadState: AppLoadState,
    usageGranted: Boolean,
    computing: Boolean,
    rows: List<CleanerRow>,
    excludedKeys: Set<String>,
    customLabels: Map<String, String>,
    onBack: () -> Unit,
    onRetryLoadApps: () -> Unit,
    onOpenUsageSettings: () -> Unit,
    onRetryCompute: () -> Unit,
    onToggleExcluded: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var appliedQuery by rememberSaveable { mutableStateOf("") }

    val allUnknown = rows.isNotEmpty() && rows.all { it.cacheBytes == null }
    val emptyCache = rows.isEmpty() ||
        rows.all { it.cacheBytes != null && it.cacheBytes <= 0L }
    val showResults = loadState is AppLoadState.Loaded &&
        usageGranted && !computing && !allUnknown && !emptyCache
    val totalBytes = remember(rows, excludedKeys) {
        CleanerListLogic.totalCheckedCacheBytes(rows, excludedKeys)
    }
    val visibleRows = remember(rows, customLabels, appliedQuery) {
        if (appliedQuery.isBlank()) {
            rows
        } else {
            val matchedKeys = AppListLogic.filterApps(
                rows.map { it.entry },
                appliedQuery,
                customLabels,
            ).map { it.identityKey() }.toSet()
            rows.filter { it.entry.identityKey() in matchedKeys }
        }
    }

    // Footer menempel di layar (pola OnboardingScreen), bukan slot baru di XypiScaffold.
    XypiScaffold(modifier = modifier, bottomMargin = Space.sm, scrollable = false) {
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            item(key = "header", contentType = "header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PageHeader(
                        title = stringResource(R.string.cleaner_title),
                        onBack = onBack,
                    )
                    if (showResults) {
                        Spacer(Modifier.height(Space.xs))
                        SectionFooter(
                            text = stringResource(
                                R.string.cleaner_list_helper,
                                Formatter.formatFileSize(context, totalBytes),
                            ),
                        )
                        if (rows.any { it.cacheBytes == null }) {
                            Spacer(Modifier.height(Space.xs))
                            NoteText(text = stringResource(R.string.cleaner_compute_partial))
                        }
                    }
                    Spacer(Modifier.height(Space.md))
                }
            }
            val loaded = loadState as? AppLoadState.Loaded
            if (loaded != null && loaded.partialFailure) {
                item(key = "partial-apps", contentType = "message") {
                    PartialAppsBanner(onRetry = onRetryLoadApps)
                }
            }
            when (loadState) {
                AppLoadState.Loading -> item(key = "loading", contentType = "message") {
                    StateMessage(text = stringResource(R.string.common_loading_apps))
                }

                AppLoadState.Failed -> item(key = "failed", contentType = "message") {
                    StateMessage(
                        text = stringResource(R.string.common_load_failed_apps),
                        actionLabel = stringResource(R.string.common_retry),
                        onAction = onRetryLoadApps,
                    )
                }

                is AppLoadState.Loaded -> when {
                    !usageGranted -> item(key = "usage-gate", contentType = "message") {
                        StateMessage(
                            text = stringResource(R.string.cleaner_usage_gate_body),
                            actionLabel = stringResource(R.string.stats_open_usage_settings),
                            onAction = onOpenUsageSettings,
                        )
                    }

                    computing -> item(key = "computing", contentType = "message") {
                        StateMessage(text = stringResource(R.string.cleaner_computing))
                    }

                    allUnknown -> item(key = "compute-failed", contentType = "message") {
                        StateMessage(
                            text = stringResource(R.string.cleaner_compute_failed),
                            actionLabel = stringResource(R.string.common_retry),
                            onAction = onRetryCompute,
                        )
                    }

                    emptyCache -> item(key = "empty", contentType = "message") {
                        StateMessage(
                            text = stringResource(R.string.cleaner_empty),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Space.md),
                        )
                    }

                    else -> {
                        item(key = "search", contentType = "search") {
                            DebouncedSearchField(
                                placeholder = stringResource(R.string.drawer_search_hint),
                                clearContentDescription = stringResource(R.string.drawer_search_clear),
                                onDebouncedQueryChange = { appliedQuery = it },
                                modifier = Modifier.padding(bottom = Space.xs),
                            )
                        }
                        if (visibleRows.isEmpty()) {
                            item(key = "no-results", contentType = "message") {
                                StateMessage(text = stringResource(R.string.drawer_search_no_results))
                            }
                        } else {
                            itemsIndexed(
                                items = visibleRows,
                                key = { _, row -> row.entry.identityKey() },
                                contentType = { _, _ -> "app" },
                            ) { index, row ->
                                val selected = CleanerListLogic.isChecked(row, excludedKeys)
                                SubtitleCheckRow(
                                    label = AppListLogic.displayLabel(row.entry, customLabels),
                                    supportingText = row.cacheBytes?.let {
                                        Formatter.formatFileSize(context, it)
                                    } ?: stringResource(R.string.cleaner_value_unavailable),
                                    selected = selected,
                                    onClick = { onToggleExcluded(row.entry) },
                                    stateDescriptionText = stringResource(
                                        if (selected) {
                                            R.string.cleaner_state_included
                                        } else {
                                            R.string.cleaner_state_excluded
                                        },
                                    ),
                                    shape = groupedRowShape(index, visibleRows.size),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    showDivider = index != visibleRows.lastIndex,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (showResults) {
            Spacer(Modifier.height(Space.sm))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Sizes.stroke)
                    .background(Separator),
            )
            Spacer(Modifier.height(Space.sm))
            // shortcut: tombol Bersihkan nonaktif sampai alur otomatis T12 tersambung; aktifkan saat T12 menyambungkan aksi.
            PrimaryAction(
                label = stringResource(R.string.cleaner_action_clean),
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val PreviewChrome = previewEntry("Chrome")
private val PreviewWhatsApp = previewEntry("WhatsApp")
private val PreviewLongName = previewEntry("Pengelola Berkas dan Dokumen Percakapan")
private val PreviewKalkulator = previewEntry("Kalkulator")
private val PreviewPeta = previewEntry("Peta")

private val PreviewRows = listOf(
    CleanerRow(PreviewChrome, 1_240_000_000L),
    CleanerRow(PreviewWhatsApp, 245_000_000L),
    CleanerRow(PreviewLongName, 84_000_000L),
    CleanerRow(PreviewKalkulator, 0L),
    CleanerRow(PreviewPeta, null),
)

private val PreviewExcluded = setOf(PreviewWhatsApp.identityKey())

@Composable
private fun CleanerPreviewContent(
    loadState: AppLoadState = AppLoadState.Loaded(PreviewRows.map { it.entry }),
    usageGranted: Boolean = true,
    computing: Boolean = false,
    rows: List<CleanerRow> = PreviewRows,
    excludedKeys: Set<String> = PreviewExcluded,
) {
    XypiTheme {
        CleanerScreen(
            loadState = loadState,
            usageGranted = usageGranted,
            computing = computing,
            rows = rows,
            excludedKeys = excludedKeys,
            customLabels = emptyMap(),
            onBack = {},
            onRetryLoadApps = {},
            onOpenUsageSettings = {},
            onRetryCompute = {},
            onToggleExcluded = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CleanerPreviewResultsDark() {
    CleanerPreviewContent()
}

@Preview(showBackground = true, heightDp = 720, fontScale = 2f)
@Composable
private fun CleanerPreviewResultsLargeFont() {
    CleanerPreviewContent()
}

@Preview(showBackground = true, heightDp = 400)
@Composable
private fun CleanerPreviewComputing() {
    CleanerPreviewContent(computing = true, rows = emptyList())
}

@Preview(showBackground = true, heightDp = 400)
@Composable
private fun CleanerPreviewUsageGate() {
    CleanerPreviewContent(usageGranted = false, rows = emptyList())
}

@Preview(showBackground = true, heightDp = 400)
@Composable
private fun CleanerPreviewEmpty() {
    CleanerPreviewContent(rows = listOf(CleanerRow(PreviewWhatsApp, 0L)))
}
