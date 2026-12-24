package id.xypi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.ui.theme.FieldFill
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.SwitchOff
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@Composable
fun XypiDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = XypiShapes.field,
        containerColor = FieldFill,
        tonalElevation = 0.dp,
        shadowElevation = MenuDefaults.ShadowElevation,
        border = BorderStroke(Sizes.stroke, SwitchOff),
        content = content,
    )
}

@Composable
fun ChoiceDropdownMenuItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        },
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Link,
                    modifier = Modifier.size(Sizes.icon),
                )
            }
        } else {
            null
        },
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = Sizes.touch)
            .semantics { this.selected = selected },
    )
}

@Composable
private fun ChoiceDropdownPreviewContent() {
    XypiTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(FieldFill)
                .padding(vertical = Space.xs),
        ) {
            ChoiceDropdownMenuItem(text = "1 jam terakhir", selected = true, onClick = {})
            ChoiceDropdownMenuItem(text = "Kemarin", selected = false, onClick = {})
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ChoiceDropdownPreviewDark() {
    ChoiceDropdownPreviewContent()
}

@Preview(showBackground = true, widthDp = 390, fontScale = 2f)
@Composable
private fun ChoiceDropdownPreviewLargeFont() {
    ChoiceDropdownPreviewContent()
}

@Preview(showBackground = true, widthDp = 240, heightDp = 200)
@Composable
private fun XypiDropdownMenuPreview() {
    XypiTheme {
        XypiDropdownMenu(
            expanded = true,
            onDismissRequest = {},
            modifier = Modifier.width(220.dp),
        ) {
            ChoiceDropdownMenuItem(text = "1 jam terakhir", selected = true, onClick = {})
            ChoiceDropdownMenuItem(text = "Kemarin", selected = false, onClick = {})
        }
    }
}
