package id.xypi.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.components.SheetActionRow
import id.xypi.ui.theme.Card
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.SwitchOff
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContextMenuSheet(
    displayLabel: String,
    isFavorite: Boolean,
    favoriteActionEnabled: Boolean,
    isDisturbing: Boolean,
    onToggleFavorite: () -> Unit,
    onRenameClick: () -> Unit,
    onHideClick: () -> Unit,
    onToggleDisturbing: () -> Unit,
    onAppInfoClick: () -> Unit,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Space.md),
        ) {
            Text(
                text = displayLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = Sizes.pageMargin,
                        top = Space.xs,
                        end = Sizes.pageMargin,
                        bottom = Space.sm,
                    ),
            )
            SheetActionRow(
                label = stringResource(
                    if (isFavorite) R.string.menu_favorite_remove else R.string.menu_favorite_add,
                ),
                onClick = onToggleFavorite,
                enabled = favoriteActionEnabled,
                showDivider = true,
            )
            SheetActionRow(
                label = stringResource(R.string.menu_rename),
                onClick = onRenameClick,
                showDivider = true,
            )
            SheetActionRow(
                label = stringResource(R.string.menu_hide),
                onClick = onHideClick,
                showDivider = true,
            )
            SheetActionRow(
                label = stringResource(
                    if (isDisturbing) {
                        R.string.menu_unmark_disturbing
                    } else {
                        R.string.menu_mark_disturbing
                    },
                ),
                onClick = onToggleDisturbing,
                showDivider = true,
            )
            SheetActionRow(
                label = stringResource(R.string.menu_app_info),
                onClick = onAppInfoClick,
            )
        }
    }
}

@Composable
private fun SheetPreviewContent(
    isFavorite: Boolean,
    favoriteActionEnabled: Boolean,
    isDisturbing: Boolean,
) {
    XypiTheme {
        AppContextMenuSheet(
            displayLabel = "Instagram",
            isFavorite = isFavorite,
            favoriteActionEnabled = favoriteActionEnabled,
            isDisturbing = isDisturbing,
            onToggleFavorite = {},
            onRenameClick = {},
            onHideClick = {},
            onToggleDisturbing = {},
            onAppInfoClick = {},
            onDismiss = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppContextMenuSheetPreviewDark() {
    SheetPreviewContent(isFavorite = false, favoriteActionEnabled = true, isDisturbing = true)
}

@Preview(showBackground = true)
@Composable
private fun AppContextMenuSheetPreviewFavorite() {
    SheetPreviewContent(isFavorite = true, favoriteActionEnabled = true, isDisturbing = false)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun AppContextMenuSheetPreviewLargeFont() {
    SheetPreviewContent(isFavorite = false, favoriteActionEnabled = false, isDisturbing = false)
}
