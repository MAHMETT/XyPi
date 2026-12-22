package id.xypi.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.theme.XypiTheme

private val PresetLimits = listOf(15, 30, 60)

@Composable
fun LimitPickerDialog(
    appLabel: String,
    currentMinutes: Int?,
    onDismiss: () -> Unit,
    onSave: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPreset by remember(currentMinutes) {
        mutableStateOf(currentMinutes?.takeIf { it in PresetLimits })
    }
    var customText by remember(currentMinutes) {
        mutableStateOf(
            currentMinutes?.takeIf { it !in PresetLimits }?.toString().orEmpty(),
        )
    }
    val customMinutes = customText.trim().toIntOrNull()?.takeIf { it in 1..1440 }
    val customInvalid = customText.isNotEmpty() && customMinutes == null

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        title = {
            Text(
                text = stringResource(R.string.settings_limit_dialog_title, appLabel),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                LimitOptionRow(
                    label = stringResource(R.string.settings_no_limit),
                    active = customMinutes == null && selectedPreset == null,
                    onClick = {
                        selectedPreset = null
                        customText = ""
                    },
                )
                PresetLimits.forEach { minutes ->
                    LimitOptionRow(
                        label = stringResource(R.string.settings_limit_minutes, minutes),
                        active = customMinutes == null && selectedPreset == minutes,
                        onClick = {
                            selectedPreset = minutes
                            customText = ""
                        },
                    )
                }
                OutlinedTextField(
                    value = customText,
                    onValueChange = { customText = it },
                    label = { Text(stringResource(R.string.settings_limit_custom_hint)) },
                    singleLine = true,
                    isError = customInvalid,
                    supportingText = when {
                        customInvalid -> {
                            {
                                Text(
                                    text = stringResource(R.string.settings_limit_custom_error),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                        customMinutes != null -> {
                            {
                                Text(
                                    text = stringResource(R.string.status_active),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                        else -> null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(customMinutes ?: selectedPreset) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_limit_save),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_limit_cancel),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        },
    )
}

@Composable
private fun LimitOptionRow(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .background(if (pressed) MaterialTheme.colorScheme.outline else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (active) {
            Text(
                text = stringResource(R.string.status_active),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LimitPickerPreviewContent() {
    LimitPickerDialog(
        appLabel = "Instagram",
        currentMinutes = 30,
        onDismiss = {},
        onSave = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun LimitPickerPreviewLight() {
    XypiTheme(darkTheme = false) {
        LimitPickerPreviewContent()
    }
}

@Preview(showBackground = true)
@Composable
private fun LimitPickerPreviewDark() {
    XypiTheme(darkTheme = true) {
        LimitPickerPreviewContent()
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun LimitPickerPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        LimitPickerPreviewContent()
    }
}
