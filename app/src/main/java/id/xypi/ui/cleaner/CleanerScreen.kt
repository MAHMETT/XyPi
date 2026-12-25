package id.xypi.ui.cleaner

import android.text.format.Formatter
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.CleanerListLogic
import id.xypi.data.CleanerRow
import id.xypi.data.CleanerRunTarget
import id.xypi.limit.CleanerRunState
import id.xypi.ui.components.DebouncedSearchField
import id.xypi.ui.components.NoteText
import id.xypi.ui.components.PageHeader
import id.xypi.ui.components.PartialAppsBanner
import id.xypi.ui.components.PrimaryAction
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.SheetActionRow
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.SubtitleCheckRow
import id.xypi.ui.components.TextAction
import id.xypi.ui.components.XypiDialog
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.groupedRowShape
import id.xypi.ui.components.previewEntry
import id.xypi.ui.drawer.rememberAnimationsEnabled
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Separator
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

data class CleanerDoneStats(
    val cleanedBytes: Long,
    val freeBytes: Long?,
    val partialCount: Int,
    val totalCount: Int,
)

@Composable
fun CleanerScreen(
    loadState: AppLoadState,
    usageGranted: Boolean,
    computing: Boolean,
    rows: List<CleanerRow>,
    excludedKeys: Set<String>,
    customLabels: Map<String, String>,
    runState: CleanerRunState,
    permissionModalVisible: Boolean,
    interruptedText: String?,
    doneStats: CleanerDoneStats?,
    onBack: () -> Unit,
    onRetryLoadApps: () -> Unit,
    onOpenUsageSettings: () -> Unit,
    onRetryCompute: () -> Unit,
    onToggleExcluded: (AppEntry) -> Unit,
    onCleanClick: () -> Unit,
    onPauseRun: () -> Unit,
    onStopRun: () -> Unit,
    onResumeRun: () -> Unit,
    onPermissionConfirm: () -> Unit,
    onPermissionDismiss: () -> Unit,
    onDoneDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var appliedQuery by rememberSaveable { mutableStateOf("") }

    val runningState = runState as? CleanerRunState.Running
    val pausedState = runState as? CleanerRunState.Paused
    val runActive = runningState != null || pausedState != null
    val allUnknown = rows.isNotEmpty() && rows.all { it.cacheBytes == null }
    val emptyCache = rows.isEmpty() ||
        rows.all { it.cacheBytes != null && it.cacheBytes <= 0L }
    val showResults = loadState is AppLoadState.Loaded &&
        usageGranted && !computing && !allUnknown && !emptyCache
    val showResultsContent = showResults && !runActive
    val anyCleanable = rows.any { CleanerListLogic.isCleanable(it, excludedKeys) }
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
                    if (showResultsContent) {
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

                    runningState != null -> item(key = "run", contentType = "run") {
                        RunStatusContent(
                            index = runningState.index,
                            total = runningState.total,
                            currentLabel = targetLabel(runningState.current, rows, customLabels),
                            paused = false,
                        )
                    }

                    pausedState != null -> item(key = "run", contentType = "run") {
                        RunStatusContent(
                            index = pausedState.index,
                            total = pausedState.total,
                            currentLabel = targetLabel(pausedState.current, rows, customLabels),
                            paused = true,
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
        if (showResultsContent) {
            FooterSeparator()
            PrimaryAction(
                label = stringResource(R.string.cleaner_action_clean),
                onClick = onCleanClick,
                enabled = anyCleanable && runState is CleanerRunState.Idle,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (runningState != null) {
            FooterSeparator()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextAction(
                    label = stringResource(R.string.cleaner_action_stop),
                    onClick = onStopRun,
                    emphasized = false,
                )
                TextAction(
                    label = stringResource(R.string.cleaner_action_pause),
                    onClick = onPauseRun,
                )
            }
        }
        if (pausedState != null) {
            FooterSeparator()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextAction(
                    label = stringResource(R.string.cleaner_action_stop),
                    onClick = onStopRun,
                )
            }
            Spacer(Modifier.height(Space.sm))
            PrimaryAction(
                label = stringResource(R.string.cleaner_action_resume),
                onClick = onResumeRun,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (permissionModalVisible) {
        PermissionDialog(
            interruptedText = interruptedText,
            onConfirm = onPermissionConfirm,
            onDismiss = onPermissionDismiss,
        )
    }
    if (doneStats != null) {
        DoneDialog(stats = doneStats, onDismiss = onDoneDismiss)
    }
}

@Composable
private fun RunStatusContent(
    index: Int,
    total: Int,
    currentLabel: String,
    paused: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (paused) {
                stringResource(R.string.cleaner_paused, index + 1, total)
            } else {
                stringResource(R.string.cleaner_running, index + 1, total)
            },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Space.xs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Separator),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(
                        fraction = ((index + 1).toFloat() / total.coerceAtLeast(1))
                            .coerceIn(0f, 1f),
                    )
                    .height(2.dp)
                    .background(Link),
            )
        }
        Spacer(Modifier.height(Space.xs))
        NoteText(text = currentLabel)
    }
}

@Composable
private fun FooterSeparator() {
    Spacer(Modifier.height(Space.sm))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(Sizes.stroke)
            .background(Separator),
    )
    Spacer(Modifier.height(Space.sm))
}

@Composable
private fun PermissionDialog(
    interruptedText: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    XypiDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.cleaner_permission_title),
        content = {
            if (interruptedText != null) {
                DialogParagraph(text = interruptedText)
                Spacer(Modifier.height(Space.sm))
            }
            DialogParagraph(text = stringResource(R.string.cleaner_access_gate_body))
            Spacer(Modifier.height(Space.sm))
            DialogParagraph(text = stringResource(R.string.cleaner_access_gate_does))
            Spacer(Modifier.height(Space.sm))
            DialogParagraph(text = stringResource(R.string.cleaner_access_gate_warning))
            Spacer(Modifier.height(Space.sm))
            DialogParagraph(text = stringResource(R.string.cleaner_access_gate_control))
        },
        actions = {
            SheetActionRow(
                label = stringResource(R.string.cleaner_access_gate_action),
                onClick = onConfirm,
            )
            SheetActionRow(
                label = stringResource(R.string.common_cancel),
                onClick = onDismiss,
                emphasized = false,
            )
        },
    )
}

@Composable
private fun DoneDialog(stats: CleanerDoneStats, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val animationsEnabled = rememberAnimationsEnabled()
    val finalCleanedText = Formatter.formatFileSize(context, stats.cleanedBytes)
    val countUp = remember(stats) {
        Animatable(if (animationsEnabled && stats.cleanedBytes > 0L) 0f else 1f)
    }
    LaunchedEffect(stats, animationsEnabled) {
        if (stats.cleanedBytes <= 0L || !animationsEnabled) {
            countUp.snapTo(1f)
            return@LaunchedEffect
        }
        countUp.snapTo(0f)
        countUp.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        )
    }
    val cleanedText = if (countUp.value >= 1f) {
        finalCleanedText
    } else {
        Formatter.formatFileSize(
            context,
            (stats.cleanedBytes.toDouble() * countUp.value).toLong(),
        )
    }
    XypiDialog(
        onDismissRequest = onDismiss,
        title = stringResource(
            if (stats.cleanedBytes > 0L) {
                R.string.cleaner_done_title
            } else {
                R.string.cleaner_done_none_title
            },
        ),
        content = {
            DoneFact(
                label = stringResource(R.string.cleaner_done_cleaned_label),
                value = cleanedText,
                semanticsValue = finalCleanedText,
            )
            Spacer(Modifier.height(Space.md))
            DoneFact(
                label = stringResource(R.string.cleaner_done_free_label),
                value = stats.freeBytes?.let { Formatter.formatFileSize(context, it) }
                    ?: stringResource(R.string.cleaner_value_unavailable),
            )
            if (stats.partialCount > 0) {
                Spacer(Modifier.height(Space.md))
                DialogParagraph(
                    text = pluralStringResource(
                        R.plurals.cleaner_done_partial,
                        stats.totalCount,
                        stats.partialCount,
                        stats.totalCount,
                    ),
                )
            }
        },
        actions = {
            SheetActionRow(
                label = stringResource(R.string.onboarding_finish),
                onClick = onDismiss,
            )
        },
    )
}

@Composable
private fun DoneFact(
    label: String,
    value: String,
    semanticsValue: String? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DialogParagraph(text = label)
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = if (semanticsValue != null) {
                Modifier.clearAndSetSemantics { contentDescription = semanticsValue }
            } else {
                Modifier
            },
        )
    }
}

@Composable
private fun DialogParagraph(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun targetLabel(
    target: CleanerRunTarget,
    rows: List<CleanerRow>,
    customLabels: Map<String, String>,
): String {
    val entry = rows.firstOrNull { it.entry.packageName == target.packageName }?.entry
    return if (entry != null) {
        AppListLogic.displayLabel(entry, customLabels)
    } else {
        target.label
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

private val PreviewRunTarget = CleanerRunTarget(
    packageName = PreviewWhatsApp.packageName,
    label = PreviewWhatsApp.label,
    beforeBytes = 245_000_000L,
)

@Composable
private fun CleanerPreviewContent(
    loadState: AppLoadState = AppLoadState.Loaded(PreviewRows.map { it.entry }),
    usageGranted: Boolean = true,
    computing: Boolean = false,
    rows: List<CleanerRow> = PreviewRows,
    excludedKeys: Set<String> = PreviewExcluded,
    runState: CleanerRunState = CleanerRunState.Idle,
    permissionModalVisible: Boolean = false,
    interruptedText: String? = null,
    doneStats: CleanerDoneStats? = null,
) {
    XypiTheme {
        CleanerScreen(
            loadState = loadState,
            usageGranted = usageGranted,
            computing = computing,
            rows = rows,
            excludedKeys = excludedKeys,
            customLabels = emptyMap(),
            runState = runState,
            permissionModalVisible = permissionModalVisible,
            interruptedText = interruptedText,
            doneStats = doneStats,
            onBack = {},
            onRetryLoadApps = {},
            onOpenUsageSettings = {},
            onRetryCompute = {},
            onToggleExcluded = {},
            onCleanClick = {},
            onPauseRun = {},
            onStopRun = {},
            onResumeRun = {},
            onPermissionConfirm = {},
            onPermissionDismiss = {},
            onDoneDismiss = {},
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

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CleanerPreviewRunning() {
    CleanerPreviewContent(
        runState = CleanerRunState.Running(index = 1, total = 3, current = PreviewRunTarget),
    )
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CleanerPreviewPaused() {
    CleanerPreviewContent(
        runState = CleanerRunState.Paused(index = 1, total = 3, current = PreviewRunTarget),
    )
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CleanerPreviewPermissionModal() {
    CleanerPreviewContent(permissionModalVisible = true)
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CleanerPreviewInterruptedModal() {
    CleanerPreviewContent(
        permissionModalVisible = true,
        interruptedText = "Layanan aksesibilitas tidak aktif. Pembersihan berhenti di 3 dari 3 aplikasi.",
        runState = CleanerRunState.Interrupted(reason = "service-unbound", resultsSoFar = emptyList()),
    )
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CleanerPreviewDoneComplete() {
    CleanerPreviewContent(
        doneStats = CleanerDoneStats(
            cleanedBytes = 329_000_000L,
            freeBytes = 12_400_000_000L,
            partialCount = 0,
            totalCount = 5,
        ),
    )
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun CleanerPreviewDonePartial() {
    CleanerPreviewContent(
        doneStats = CleanerDoneStats(
            cleanedBytes = 164_000_000L,
            freeBytes = 12_400_000_000L,
            partialCount = 2,
            totalCount = 5,
        ),
    )
}

@Preview(showBackground = true, heightDp = 640, fontScale = 2f)
@Composable
private fun CleanerPreviewDoneLargeFont() {
    CleanerPreviewContent(
        doneStats = CleanerDoneStats(
            cleanedBytes = 329_000_000L,
            freeBytes = 12_400_000_000L,
            partialCount = 1,
            totalCount = 5,
        ),
    )
}
