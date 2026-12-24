package id.xypi.ui.home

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.components.CardDivider
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.SheetActionRow
import id.xypi.ui.theme.Card
import id.xypi.ui.theme.Ink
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
                .verticalScroll(rememberScrollState())
                .padding(bottom = Space.md),
        ) {
            Text(
                text = displayLabel,
                style = MaterialTheme.typography.headlineSmall,
                color = Ink,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = Sizes.pageMargin,
                        top = Space.xs,
                        end = Sizes.pageMargin,
                        bottom = Space.sm,
                    )
                    .semantics { heading() },
            )
            val favoriteLimitReached = !isFavorite && !favoriteActionEnabled
            SheetActionRow(
                label = stringResource(
                    if (isFavorite) R.string.menu_favorite_remove else R.string.menu_favorite_add,
                ),
                onClick = onToggleFavorite,
                enabled = favoriteActionEnabled,
                emphasized = false,
                showDivider = !favoriteLimitReached,
            )
            if (favoriteLimitReached) {
                SectionFooter(
                    text = stringResource(R.string.menu_favorites_limit_reached),
                    modifier = Modifier.padding(
                        start = Sizes.pageMargin,
                        end = Sizes.pageMargin,
                        bottom = Space.xs,
                    ),
                )
                CardDivider()
            }
            SheetActionRow(
                label = stringResource(R.string.menu_rename),
                onClick = onRenameClick,
                emphasized = false,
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
                emphasized = false,
                showDivider = true,
            )
            SheetActionRow(
                label = stringResource(R.string.menu_app_info),
                onClick = onAppInfoClick,
                emphasized = false,
            )
            Spacer(Modifier.height(Space.xs))
            SheetActionRow(
                label = stringResource(R.string.menu_hide),
                onClick = onHideClick,
                emphasized = false,
                destructive = true,
            )
            Spacer(Modifier.height(Space.xs))
            SheetActionRow(
                label = stringResource(R.string.rename_cancel),
                onClick = onDismiss,
                emphasized = true,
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

@Preview(showBackground = true)
@Composable
private fun AppContextMenuSheetPreviewLimitReached() {
    SheetPreviewContent(isFavorite = false, favoriteActionEnabled = false, isDisturbing = false)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun AppContextMenuSheetPreviewLargeFont() {
    SheetPreviewContent(isFavorite = false, favoriteActionEnabled = false, isDisturbing = false)
}
