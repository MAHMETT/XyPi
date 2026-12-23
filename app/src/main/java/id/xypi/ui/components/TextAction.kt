package id.xypi.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.ui.theme.Card
import id.xypi.ui.theme.CardPressed
import id.xypi.ui.theme.Focus
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Primary
import id.xypi.ui.theme.PrimaryPressed
import id.xypi.ui.theme.Secondary
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@Composable
fun TextAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emphasized: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = XypiShapes.field
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = Sizes.touch, minHeight = Sizes.touch)
            .clip(shape)
            .background(
                color = if (enabled && pressed) CardPressed else Color.Transparent,
                shape = shape,
            )
            .then(
                if (enabled && focused) {
                    Modifier.border(Sizes.focusWidth, Focus, shape)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = Space.xs, vertical = Space.xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
            color = if (enabled) Link else Secondary,
        )
    }
}

@Composable
fun PrimaryAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = XypiShapes.button
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = Sizes.primaryButton)
            .clip(shape)
            .background(
                color = when {
                    !enabled -> Card
                    pressed -> PrimaryPressed
                    else -> Primary
                },
                shape = shape,
            )
            .then(
                if (enabled && focused) {
                    Modifier.border(Sizes.focusWidth, Focus, shape)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = Space.lg, vertical = Space.xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) Ink else Secondary,
        )
    }
}

@Composable
private fun TextActionPreviewContent() {
    XypiTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            TextAction(label = "Simpan", onClick = {})
            Spacer(Modifier.height(Space.xs))
            TextAction(label = "Perpanjang", onClick = {}, emphasized = false)
            Spacer(Modifier.height(Space.xs))
            TextAction(label = "Batal", onClick = {}, enabled = false)
            Spacer(Modifier.height(Space.sm))
            PrimaryAction(label = "Lanjut", onClick = {}, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.xs))
            PrimaryAction(
                label = "Selesai",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TextActionPreviewDark() {
    TextActionPreviewContent()
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun TextActionPreviewLargeFont() {
    TextActionPreviewContent()
}
