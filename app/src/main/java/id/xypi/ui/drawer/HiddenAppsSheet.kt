package id.xypi.ui.drawer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.ui.components.NoteText
import id.xypi.ui.components.SectionTitle
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.TextRow
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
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
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        // verticalScroll: sheet membungkus isi pendek, isi panjang dibatasi tinggi layar lalu digulir.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Sizes.pageMargin, vertical = Space.sm),
        ) {
            SectionTitle(text = stringResource(R.string.settings_hidden_title))
            Spacer(Modifier.height(Space.xs))
            when (loadState) {
                AppLoadState.Loading -> StateMessage(
                    text = stringResource(R.string.common_loading_apps),
                )

                AppLoadState.Failed -> StateMessage(
                    text = stringResource(R.string.common_load_failed_apps),
                    actionLabel = stringResource(R.string.common_retry),
                    onAction = onRetryLoadApps,
                )

                is AppLoadState.Loaded -> if (hiddenApps.isEmpty()) {
                    NoteText(text = stringResource(R.string.settings_hidden_empty))
                    Spacer(Modifier.height(Space.xs))
                    NoteText(text = stringResource(R.string.hidden_empty_hint))
                } else {
                    hiddenApps.forEach { entry ->
                        TextRow(
                            label = AppListLogic.displayLabel(entry, customLabels),
                            labelStyle = MaterialTheme.typography.headlineSmall,
                            onClick = {
                                // Tutup sheet dulu agar peluncuran aplikasi tidak bertumpuk dengan sheet.
                                onDismiss()
                                onAppClick(entry)
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun previewHiddenApp(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)

private val PreviewHiddenApps = listOf(
    previewHiddenApp("Chrome"),
    previewHiddenApp("Peta"),
)

private val PreviewHiddenCustomLabels = mapOf(
    PreviewHiddenApps[1].identityKey() to "Peta offline",
)

@Composable
private fun HiddenAppsSheetPreviewContent(
    darkTheme: Boolean,
    hiddenApps: List<AppEntry>,
    loadState: AppLoadState,
) {
    XypiTheme(darkTheme = darkTheme) {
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
private fun HiddenAppsSheetPreviewLight() {
    HiddenAppsSheetPreviewContent(
        darkTheme = false,
        hiddenApps = PreviewHiddenApps,
        loadState = AppLoadState.Loaded(PreviewHiddenApps),
    )
}

@Preview(showBackground = true)
@Composable
private fun HiddenAppsSheetPreviewDark() {
    HiddenAppsSheetPreviewContent(
        darkTheme = true,
        hiddenApps = PreviewHiddenApps,
        loadState = AppLoadState.Loaded(PreviewHiddenApps),
    )
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun HiddenAppsSheetPreviewLargeFont() {
    HiddenAppsSheetPreviewContent(
        darkTheme = false,
        hiddenApps = PreviewHiddenApps,
        loadState = AppLoadState.Loaded(PreviewHiddenApps),
    )
}

@Preview(showBackground = true)
@Composable
private fun HiddenAppsSheetPreviewEmpty() {
    HiddenAppsSheetPreviewContent(
        darkTheme = false,
        hiddenApps = emptyList(),
        loadState = AppLoadState.Loaded(emptyList()),
    )
}

@Preview(showBackground = true)
@Composable
private fun HiddenAppsSheetPreviewLoading() {
    HiddenAppsSheetPreviewContent(
        darkTheme = false,
        hiddenApps = emptyList(),
        loadState = AppLoadState.Loading,
    )
}

@Preview(showBackground = true)
@Composable
private fun HiddenAppsSheetPreviewFailed() {
    HiddenAppsSheetPreviewContent(
        darkTheme = false,
        hiddenApps = emptyList(),
        loadState = AppLoadState.Failed,
    )
}
