package id.xypi.ui.pause

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.components.TextAction
import id.xypi.ui.components.TextRow
import id.xypi.ui.components.XypiDialog
import id.xypi.ui.theme.Space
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

    XypiDialog(
        onDismissRequest = onCancel,
        title = stringResource(R.string.pause_title, appLabel),
        modifier = modifier,
        content = {
            Text(
                text = stringResource(R.string.pause_session_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Space.sm))
            SessionDurationLogic.PRESETS.forEach { minutes ->
                TextRow(
                    label = stringResource(R.string.settings_limit_minutes, minutes),
                    labelStyle = MaterialTheme.typography.titleLarge,
                    onClick = { onChoose(minutes) },
                )
            }
            Spacer(Modifier.height(Space.sm))
            Text(
                text = stringResource(R.string.pause_session_custom),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Space.xs))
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
        },
        actions = {
            TextAction(
                label = stringResource(R.string.pause_cancel),
                onClick = onCancel,
            )
            Spacer(Modifier.width(Space.xs))
            TextAction(
                label = stringResource(R.string.pause_open),
                onClick = { customMinutes?.let(onChoose) },
                enabled = customMinutes != null,
            )
        },
    )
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
