package id.xypi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import id.xypi.ui.theme.CardPressed
import id.xypi.ui.theme.Focus
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space

@Composable
internal fun IosRow(
    interactionSource: MutableInteractionSource,
    enabled: Boolean,
    shape: Shape,
    containerColor: Color,
    showDivider: Boolean,
    clickModifier: Modifier,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = Sizes.touch)
                .clip(shape)
                .background(containerColor, shape)
                .then(
                    if (enabled && pressed) {
                        Modifier.background(CardPressed, shape)
                    } else {
                        Modifier
                    },
                )
                .then(
                    if (enabled && focused) {
                        Modifier.border(Sizes.focusWidth, Focus, shape)
                    } else {
                        Modifier
                    },
                )
                .then(clickModifier)
                .padding(horizontal = Sizes.pageMargin, vertical = Space.xs),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
        if (showDivider) {
            CardDivider()
        }
    }
}
