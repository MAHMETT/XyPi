package id.xypi.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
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
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 16.dp),
        ) {
            Text(
                text = displayLabel,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            MenuRow(
                text = stringResource(
                    if (isFavorite) R.string.menu_favorite_remove else R.string.menu_favorite_add,
                ),
                onClick = onToggleFavorite,
                enabled = favoriteActionEnabled,
            )
            MenuRow(
                text = stringResource(R.string.menu_rename),
                onClick = onRenameClick,
            )
            MenuRow(
                text = stringResource(R.string.menu_hide),
                onClick = onHideClick,
            )
            MenuRow(
                text = stringResource(
                    if (isDisturbing) {
                        R.string.menu_unmark_disturbing
                    } else {
                        R.string.menu_mark_disturbing
                    },
                ),
                onClick = onToggleDisturbing,
            )
            MenuRow(
                text = stringResource(R.string.menu_app_info),
                onClick = onAppInfoClick,
            )
        }
    }
}

@Composable
private fun MenuRow(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .background(
                if (enabled && pressed) MaterialTheme.colorScheme.outline else Color.Transparent,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SheetPreviewContent(
    isFavorite: Boolean,
    favoriteActionEnabled: Boolean,
    isDisturbing: Boolean,
) {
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

@Preview(showBackground = true)
@Composable
private fun AppContextMenuSheetPreviewLight() {
    XypiTheme(darkTheme = false) {
        SheetPreviewContent(isFavorite = true, favoriteActionEnabled = true, isDisturbing = false)
    }
}

@Preview(showBackground = true)
@Composable
private fun AppContextMenuSheetPreviewDark() {
    XypiTheme(darkTheme = true) {
        SheetPreviewContent(isFavorite = false, favoriteActionEnabled = true, isDisturbing = true)
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun AppContextMenuSheetPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        SheetPreviewContent(isFavorite = false, favoriteActionEnabled = false, isDisturbing = false)
    }
}
