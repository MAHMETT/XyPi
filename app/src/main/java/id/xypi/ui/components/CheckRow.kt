package id.xypi.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Secondary
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space

@Composable
fun CheckRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    role: Role,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelMaxLines: Int = 2,
    shape: Shape = RectangleShape,
    containerColor: Color = Color.Transparent,
    showDivider: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (role == Role.RadioButton) {
        Modifier
            .semantics(mergeDescendants = true) {}
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = role,
                onClick = onClick,
            )
    } else {
        Modifier
            .semantics(mergeDescendants = true) {}
            .toggleable(
                value = selected,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = role,
                onValueChange = { onClick() },
            )
    }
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
        Spacer(Modifier.width(Space.xs))
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = if (enabled) Link else Secondary,
                modifier = Modifier.size(Sizes.icon),
            )
        } else {
            Spacer(Modifier.size(Sizes.icon))
        }
    }
}
