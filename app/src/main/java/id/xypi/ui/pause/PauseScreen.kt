package id.xypi.ui.pause

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.theme.XypiTheme

internal object SessionDurationLogic {
    val PRESETS = listOf(15, 30, 60)

    fun customMinutesOrNull(text: String): Int? =
        text.trim().toIntOrNull()?.takeIf { it in 1..120 }
}

@Composable
fun PauseScreen(
    appLabel: String,
    onChoose: (Int) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var customText by remember { mutableStateOf("") }
    val customMinutes = SessionDurationLogic.customMinutesOrNull(customText)
    val customInvalid = customText.isNotEmpty() && customMinutes == null

    AlertDialog(
        onDismissRequest = onCancel,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        title = {
            Text(
                text = stringResource(R.string.pause_title, appLabel),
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
                Text(
                    text = stringResource(R.string.pause_session_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                SessionDurationLogic.PRESETS.forEach { minutes ->
                    PauseOptionRow(
                        label = stringResource(R.string.settings_limit_minutes, minutes),
                        onClick = { onChoose(minutes) },
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.pause_session_custom),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = customText,
                    onValueChange = { customText = it },
                    label = { Text(stringResource(R.string.pause_session_custom_hint)) },
                    singleLine = true,
                    isError = customInvalid,
                    supportingText = if (customInvalid) {
                        {
                            Text(
                                text = stringResource(R.string.pause_session_custom_error),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { customMinutes?.let(onChoose) },
                enabled = customMinutes != null,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.pause_open),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.pause_cancel),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        },
    )
}

@Composable
private fun PauseOptionRow(
    label: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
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
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PauseScreenPreviewLight() {
    XypiTheme(darkTheme = false) {
        PauseScreen(
            appLabel = "Instagram",
            onChoose = {},
            onCancel = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PauseScreenPreviewDark() {
    XypiTheme(darkTheme = true) {
        PauseScreen(
            appLabel = "Instagram",
            onChoose = {},
            onCancel = {},
        )
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun PauseScreenPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        PauseScreen(
            appLabel = "Instagram",
            onChoose = {},
            onCancel = {},
        )
    }
}
