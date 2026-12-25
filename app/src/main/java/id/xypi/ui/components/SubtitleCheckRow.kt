package id.xypi.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Secondary
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

// Baris centang dua baris: label + baris pendukung (mis. ukuran cache); seluruh baris men-toggle.
@Composable
fun SubtitleCheckRow(
    label: String,
    supportingText: String,
    selected: Boolean,
    onClick: () -> Unit,
    stateDescriptionText: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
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
            value = selected,
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            role = Role.Checkbox,
            onValueChange = { onClick() },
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) Ink else Secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodyMedium,
                color = Secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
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

@Composable
private fun SubtitleCheckRowPreviewContent() {
    XypiTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            SubtitleCheckRow(
                label = "WhatsApp",
                supportingText = "245 MB",
                selected = true,
                onClick = {},
                stateDescriptionText = "Ikut dibersihkan",
                shape = XypiShapes.card,
                containerColor = MaterialTheme.colorScheme.surface,
            )
            SubtitleCheckRow(
                label = "Pengelola Berkas dan Dokumen Percakapan Panjang",
                supportingText = "Tidak tersedia",
                selected = false,
                onClick = {},
                stateDescriptionText = "Dikecualikan",
                shape = XypiShapes.card,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(top = Space.xs),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SubtitleCheckRowPreviewDark() {
    SubtitleCheckRowPreviewContent()
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SubtitleCheckRowPreviewLargeFont() {
    SubtitleCheckRowPreviewContent()
}
