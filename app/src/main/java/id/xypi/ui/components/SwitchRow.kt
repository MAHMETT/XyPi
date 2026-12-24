package id.xypi.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import id.xypi.ui.theme.CardPressed
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Secondary
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.SwitchOff
import id.xypi.ui.theme.SwitchOn

@Composable
fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    stateDescriptionText: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelMaxLines: Int = 2,
    shape: Shape = RectangleShape,
    containerColor: Color = Color.Transparent,
    showDivider: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = Modifier
        .semantics(mergeDescendants = true) {
            if (stateDescriptionText.isNotEmpty()) {
                stateDescription = stateDescriptionText
            }
        }
        .toggleable(
            value = checked,
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = onCheckedChange,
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
        Spacer(Modifier.width(Space.sm))
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Ink,
                checkedTrackColor = SwitchOn,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = Ink,
                uncheckedTrackColor = SwitchOff,
                uncheckedBorderColor = Color.Transparent,
                disabledCheckedThumbColor = Secondary,
                disabledCheckedTrackColor = CardPressed,
                disabledCheckedBorderColor = Color.Transparent,
                disabledUncheckedThumbColor = Secondary,
                disabledUncheckedTrackColor = CardPressed,
                disabledUncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}
