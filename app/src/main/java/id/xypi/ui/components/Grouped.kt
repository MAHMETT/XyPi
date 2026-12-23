package id.xypi.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.ui.theme.Card
import id.xypi.ui.theme.CardPressed
import id.xypi.ui.theme.Error
import id.xypi.ui.theme.FieldFill
import id.xypi.ui.theme.Focus
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Placeholder
import id.xypi.ui.theme.Secondary
import id.xypi.ui.theme.Separator
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.SwitchOff
import id.xypi.ui.theme.SwitchOn
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = XypiShapes.card,
        color = Card,
    ) {
        Column(content = content)
    }
}

@Composable
fun CardDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Sizes.pageMargin),
        thickness = Sizes.stroke,
        color = Separator,
    )
}

// Bentuk baris agar sekumpulan baris lazy terbaca sebagai satu kartu tanpa kartu bersarang.
fun groupedRowShape(index: Int, count: Int): Shape = when {
    count <= 1 -> XypiShapes.card
    index == 0 -> XypiShapes.cardTop
    index == count - 1 -> XypiShapes.cardBottom
    else -> XypiShapes.flat
}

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
private fun IosRow(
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

@Composable
fun ValueRow(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showChevron: Boolean = true,
    labelMaxLines: Int = 2,
    expanded: Boolean? = null,
    dropdownMenu: (@Composable () -> Unit)? = null,
    shape: Shape = RectangleShape,
    containerColor: Color = Color.Transparent,
    showDivider: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val chevronRotation by animateFloatAsState(
        targetValue = when (expanded) {
            true -> -90f
            false -> 90f
            null -> 0f
        },
        animationSpec = tween(120),
        label = "rowChevronRotation",
    )
    val clickModifier = Modifier
        .semantics(mergeDescendants = true) {
            if (expanded != null && enabled) {
                if (expanded) {
                    collapse { onClick(); true }
                } else {
                    expand { onClick(); true }
                }
            }
        }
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
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) Ink else Secondary,
            maxLines = labelMaxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(Space.xs))
        if (dropdownMenu != null) {
            Box {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (showChevron) {
                        Spacer(Modifier.width(Space.xs))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier
                                .size(Sizes.icon)
                                .rotate(chevronRotation),
                        )
                    }
                }
                dropdownMenu()
            }
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = Secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showChevron) {
                Spacer(Modifier.width(Space.xs))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Secondary,
                    modifier = Modifier
                        .size(Sizes.icon)
                        .rotate(chevronRotation),
                )
            }
        }
    }
}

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

@Composable
fun XypiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val hasError = errorText != null
    val borderColor = when {
        hasError -> Error
        enabled && focused -> Link
        else -> Secondary
    }
    val borderWidth = if (hasError || (enabled && focused)) Sizes.focusWidth else Sizes.stroke
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Secondary,
        )
        Spacer(Modifier.height(Space.xs))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = if (enabled) Ink else Placeholder,
            ),
            cursorBrush = SolidColor(Link),
            keyboardOptions = keyboardOptions,
            interactionSource = interactionSource,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Sizes.touch)
                        .clip(XypiShapes.field)
                        .background(FieldFill, XypiShapes.field)
                        .border(borderWidth, borderColor, XypiShapes.field)
                        .padding(horizontal = Space.sm, vertical = Space.xs),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty() && placeholder != null) {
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
        if (hasError) {
            Spacer(Modifier.height(Space.xs))
            Text(
                text = errorText.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = Error,
            )
        } else if (helperText != null) {
            Spacer(Modifier.height(Space.xs))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodyMedium,
                color = Secondary,
            )
        }
    }
}

@Composable
private fun GroupedPreviewContent() {
    XypiTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Sizes.pageMargin),
        ) {
            SectionHeader("Tampilan")
            Spacer(Modifier.height(Space.xs))
            GroupedCard {
                ValueRow(
                    label = "Posisi rel huruf",
                    value = "Kanan",
                    onClick = {},
                    expanded = false,
                )
                CardDivider()
                SwitchRow(
                    label = "Kolom pencarian",
                    checked = true,
                    onCheckedChange = {},
                    stateDescriptionText = "Aktif",
                )
                CardDivider()
                SwitchRow(
                    label = "Layanan batas waktu",
                    checked = false,
                    onCheckedChange = {},
                    stateDescriptionText = "Mati",
                )
                CardDivider()
                ValueRow(
                    label = "Baris nonaktif",
                    value = "Mati",
                    onClick = {},
                    enabled = false,
                )
            }
            Spacer(Modifier.height(Space.md))
            SectionHeader("Pilihan")
            Spacer(Modifier.height(Space.xs))
            GroupedCard {
                CheckRow(
                    label = "Kiri",
                    selected = false,
                    onClick = {},
                    role = Role.RadioButton,
                )
                CardDivider()
                CheckRow(
                    label = "Kanan",
                    selected = true,
                    onClick = {},
                    role = Role.RadioButton,
                )
                CardDivider()
                CheckRow(
                    label = "Aplikasi terpilih",
                    selected = true,
                    onClick = {},
                    role = Role.Checkbox,
                )
            }
            Spacer(Modifier.height(Space.md))
            GroupedCard {
                ActionRow(label = "WhatsApp", onClick = {}, onLongClick = {}, onLongClickLabel = "Menu aplikasi")
                CardDivider()
                ActionRow(label = "Aplikasi nonaktif", onClick = {}, enabled = false)
            }
            Spacer(Modifier.height(Space.md))
            SearchField(
                value = "",
                onValueChange = {},
                placeholder = "Cari aplikasi",
                clearContentDescription = "Hapus pencarian",
            )
            Spacer(Modifier.height(Space.xs))
            SearchField(
                value = "whatsapp",
                onValueChange = {},
                placeholder = "Cari aplikasi",
                clearContentDescription = "Hapus pencarian",
            )
            Spacer(Modifier.height(Space.md))
            GroupedCard {
                XypiTextField(
                    value = "12",
                    onValueChange = {},
                    label = "Menit (1-120)",
                    placeholder = "Menit",
                    helperText = "Masukkan angka 1-120.",
                    errorText = "Masukkan angka 1-120.",
                    keyboardOptions = KeyboardOptions.Default,
                    modifier = Modifier.padding(Sizes.pageMargin),
                )
                CardDivider()
                SheetActionRow(label = "Tidak jadi", onClick = {}, emphasized = true)
                CardDivider()
                SheetActionRow(label = "Buka", onClick = {}, emphasized = false, enabled = false)
                CardDivider()
                SheetActionRow(label = "Sembunyikan", onClick = {}, emphasized = false, destructive = true)
            }
        }
    }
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

@Preview(showBackground = true, widthDp = 390, heightDp = 1100)
@Composable
private fun GroupedPreviewDark() {
    GroupedPreviewContent()
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1600, fontScale = 2f)
@Composable
private fun GroupedPreviewLargeFont() {
    GroupedPreviewContent()
}
