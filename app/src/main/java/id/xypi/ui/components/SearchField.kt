package id.xypi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import id.xypi.ui.theme.Card
import id.xypi.ui.theme.Focus
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Placeholder
import id.xypi.ui.theme.Secondary
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.SwitchOff
import id.xypi.ui.theme.XypiShapes

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    clearContentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fieldModifier: Modifier = Modifier,
    onClear: () -> Unit = { onValueChange("") },
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Sizes.touch)
            .clip(XypiShapes.field)
            .background(Card, XypiShapes.field)
            .border(
                width = if (enabled && focused) Sizes.focusWidth else Sizes.stroke,
                color = if (enabled && focused) Focus else SwitchOff,
                shape = XypiShapes.field,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(Space.sm))
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = Secondary,
            modifier = Modifier.size(Sizes.icon),
        )
        Spacer(Modifier.width(Space.xs))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = if (enabled) Ink else Placeholder,
            ),
            cursorBrush = SolidColor(Link),
            interactionSource = interactionSource,
            modifier = Modifier
                .weight(1f)
                .then(fieldModifier)
                .semantics { contentDescription = placeholder },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Sizes.touch),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Placeholder,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (value.isNotEmpty()) {
            IconButton(
                onClick = onClear,
                enabled = enabled,
                modifier = Modifier.size(Sizes.touch),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = clearContentDescription,
                    tint = Secondary,
                    modifier = Modifier.size(Sizes.icon),
                )
            }
        } else {
            Spacer(Modifier.width(Space.sm))
        }
    }
}
