package id.xypi.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import id.xypi.ui.theme.Error
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Secondary

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ActionRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    labelMaxLines: Int = 1,
    shape: Shape = RectangleShape,
    containerColor: Color = Color.Transparent,
    showDivider: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val longClick = onLongClick
    val clickModifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Button
            if (longClick != null && onLongClickLabel != null) {
                onLongClick(label = onLongClickLabel) {
                    longClick()
                    true
                }
            }
        }
        .then(
            if (longClick != null) {
                Modifier.combinedClickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    onClick = onClick,
                    onLongClick = longClick,
                )
            } else {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
            },
        )
    IosRow(
        interactionSource = interactionSource,
        enabled = enabled,
        shape = shape,
        containerColor = containerColor,
        showDivider = showDivider,
        clickModifier = clickModifier,
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) Ink else Secondary,
            maxLines = labelMaxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun SheetActionRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emphasized: Boolean = true,
    destructive: Boolean = false,
    shape: Shape = RectangleShape,
    containerColor: Color = Color.Transparent,
    showDivider: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = Modifier
        .semantics(mergeDescendants = true) {}
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
        )
    IosRow(
        interactionSource = interactionSource,
        enabled = enabled,
        shape = shape,
        containerColor = containerColor,
        showDivider = showDivider,
        clickModifier = clickModifier,
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
            color = when {
                !enabled -> Secondary
                destructive -> Error
                else -> Link
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
    }
}
