package id.xypi.ui.drawer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.ui.components.ActionRow
import id.xypi.ui.components.PartialAppsBanner
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.previewEntry
import id.xypi.ui.theme.Card
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.SwitchOff
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenAppsSheet(
    hiddenApps: List<AppEntry>,
    customLabels: Map<String, String>,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
        containerColor = Card,
        shape = XypiShapes.cardTop,
        dragHandle = { BottomSheetDefaults.DragHandle(color = SwitchOff) },
    ) {
        // verticalScroll: sheet membungkus isi pendek, isi panjang dibatasi tinggi layar lalu digulir.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = Space.xs, bottom = Space.md),
        ) {
            Text(
                text = stringResource(R.string.settings_hidden_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Sizes.pageMargin)
                    .semantics { heading() },
            )
            Spacer(Modifier.height(Space.sm))
            when (loadState) {
                AppLoadState.Loading -> StateMessage(
                    text = stringResource(R.string.common_loading_apps),
                    modifier = Modifier.padding(horizontal = Sizes.pageMargin),
                )

                AppLoadState.Failed -> StateMessage(
                    text = stringResource(R.string.common_load_failed_apps),
                    actionLabel = stringResource(R.string.common_retry),
                    onAction = onRetryLoadApps,
                    modifier = Modifier.padding(horizontal = Sizes.pageMargin),
                )

                is AppLoadState.Loaded -> {
                    if (loadState.partialFailure) {
                        PartialAppsBanner(
                            onRetry = onRetryLoadApps,
                            modifier = Modifier.padding(horizontal = Sizes.pageMargin),
                        )
                    }
                    if (hiddenApps.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            StateMessage(
                                text = stringResource(R.string.settings_hidden_empty),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Sizes.pageMargin, vertical = Space.md),
                            )
                        }
                    } else {
                        hiddenApps.forEachIndexed { index, entry ->
                            key(entry.identityKey()) {
                                ActionRow(
                                    label = AppListLogic.displayLabel(entry, customLabels),
                                    onClick = {
                                        // Tutup sheet dulu agar peluncuran aplikasi tidak bertumpuk dengan sheet.
                                        onDismiss()
                                        onAppClick(entry)
                                    },
                                    labelMaxLines = 1,
                                    showDivider = index != hiddenApps.lastIndex,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val PreviewHiddenApps = listOf(
    previewEntry("Chrome"),
    previewEntry("Peta"),
)

private val PreviewHiddenCustomLabels = mapOf(
    PreviewHiddenApps[1].identityKey() to "Peta offline",
)

@Composable
private fun HiddenAppsSheetPreviewContent(
    hiddenApps: List<AppEntry>,
    loadState: AppLoadState,
) {
    XypiTheme {
        HiddenAppsSheet(
            hiddenApps = hiddenApps,
            customLabels = PreviewHiddenCustomLabels,
            loadState = loadState,
            onRetryLoadApps = {},
            onAppClick = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HiddenAppsSheetPreviewDark() {
    HiddenAppsSheetPreviewContent(
        hiddenApps = PreviewHiddenApps,
        loadState = AppLoadState.Loaded(PreviewHiddenApps),
    )
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun HiddenAppsSheetPreviewLargeFont() {
    HiddenAppsSheetPreviewContent(
        hiddenApps = PreviewHiddenApps,
        loadState = AppLoadState.Loaded(PreviewHiddenApps),
    )
}

@Preview(showBackground = true)
@Composable
private fun HiddenAppsSheetPreviewEmpty() {
    HiddenAppsSheetPreviewContent(
        hiddenApps = emptyList(),
        loadState = AppLoadState.Loaded(emptyList()),
    )
}

@Preview(showBackground = true)
@Composable
private fun HiddenAppsSheetPreviewLoading() {
    HiddenAppsSheetPreviewContent(
        hiddenApps = emptyList(),
        loadState = AppLoadState.Loading,
    )
}

@Preview(showBackground = true)
@Composable
private fun HiddenAppsSheetPreviewFailed() {
    HiddenAppsSheetPreviewContent(
        hiddenApps = emptyList(),
        loadState = AppLoadState.Failed,
    )
}
