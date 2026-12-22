package id.xypi.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TextRow(
    label: String,
    labelStyle: TextStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
    statusText: String? = null,
    statusActive: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    labelMaxLines: Int = 1,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Sizes.touch)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (statusText != null) stateDescription = statusText
                if (onLongClick != null && onLongClickLabel != null) {
                    val action = onLongClick
                    this.onLongClick(label = onLongClickLabel) {
                        action()
                        true
                    }
                }
            }
            .background(
                when {
                    selected -> MaterialTheme.colorScheme.inverseSurface
                    pressed -> MaterialTheme.colorScheme.outline
                    else -> Color.Transparent
                },
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = Space.xs),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = labelStyle,
                    color = when {
                        selected -> MaterialTheme.colorScheme.inverseOnSurface
                        enabled -> MaterialTheme.colorScheme.onBackground
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = labelMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
                if (caption != null) {
                    Spacer(Modifier.height(Space.xs))
                    if (selected) {
                        Text(
                            text = caption,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                        )
                    } else {
                        NoteText(caption)
                    }
                }
            }
            if (statusText != null) {
                Spacer(Modifier.width(Space.sm))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (statusActive) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        selected -> MaterialTheme.colorScheme.inverseOnSurface
                        statusActive -> MaterialTheme.colorScheme.onBackground
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun TextRowPreviewContent(darkTheme: Boolean) {
    XypiTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            TextRow(
                label = "WhatsApp",
                labelStyle = MaterialTheme.typography.headlineSmall,
                onClick = {},
                statusText = "Aktif",
                statusActive = true,
            )
            TextRow(
                label = "Instagram",
                labelStyle = MaterialTheme.typography.headlineSmall,
                onClick = {},
                statusText = "Mati",
                statusActive = false,
            )
            TextRow(
                label = "Chrome",
                labelStyle = MaterialTheme.typography.headlineSmall,
                onClick = {},
                caption = "Tekan lama untuk menu.",
                onLongClickLabel = "Buka menu",
                onLongClick = {},
            )
            TextRow(
                label = "Kamera",
                labelStyle = MaterialTheme.typography.headlineSmall,
                onClick = {},
                caption = "Caption di atas latar terpilih.",
                statusText = "Terpilih",
                selected = true,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TextRowPreviewLight() {
    TextRowPreviewContent(darkTheme = false)
}

@Preview(showBackground = true)
@Composable
private fun TextRowPreviewDark() {
    TextRowPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun TextRowPreviewLargeFont() {
    TextRowPreviewContent(darkTheme = false)
}
