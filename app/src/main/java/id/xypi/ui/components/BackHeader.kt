package id.xypi.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.ui.theme.CardPressed
import id.xypi.ui.theme.Focus
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@Composable
fun BackHeader(
    onBack: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = XypiShapes.field
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = Sizes.touch, minHeight = Sizes.touch)
            .clip(shape)
            .background(
                color = if (pressed) CardPressed else Color.Transparent,
                shape = shape,
            )
            .then(
                if (focused) {
                    Modifier.border(Sizes.focusWidth, Focus, shape)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = true,
                role = Role.Button,
                onClick = onBack,
            )
            .padding(horizontal = Space.xs, vertical = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = Link,
            modifier = Modifier.size(Sizes.icon),
        )
        Spacer(Modifier.width(Space.xs))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = Link,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BackHeaderPreviewContent() {
    XypiTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            BackHeader(label = "Pengaturan", onBack = {})
            Spacer(Modifier.height(Space.xs))
            PageTitle("Batas aplikasi")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BackHeaderPreviewDark() {
    BackHeaderPreviewContent()
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun BackHeaderPreviewLargeFont() {
    BackHeaderPreviewContent()
}
