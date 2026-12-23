package id.xypi.ui.pause

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.components.SheetActionRow
import id.xypi.ui.components.XypiAlertCard
import id.xypi.ui.components.XypiTextField
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

internal object SessionDurationLogic {
    val PRESETS = listOf(15, 30, 60)

    fun customMinutesOrNull(text: String): Int? =
        text.trim().toIntOrNull()?.takeIf { it in 1..120 }
}

@Composable
internal fun ModalScrim(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.54f)),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clearAndSetSemantics {}
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Space.md)
                    .pointerInput(Unit) { detectTapGestures { } },
                contentAlignment = Alignment.Center,
            ) {
                content()
            }
        }
    }
}

@Composable
fun PauseScreen(
    appLabel: String,
    onChoose: (Int) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var customText by rememberSaveable { mutableStateOf("") }
    val customMinutes = SessionDurationLogic.customMinutesOrNull(customText)
    val customInvalid = customText.isNotEmpty() && customMinutes == null

    ModalScrim(onDismiss = onCancel) {
        XypiAlertCard(
            title = stringResource(R.string.pause_title, appLabel),
            modifier = modifier,
            content = {
                Text(
                    text = stringResource(R.string.pause_session_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(Space.sm))
                SessionDurationLogic.PRESETS.forEachIndexed { index, minutes ->
                    SheetActionRow(
                        label = stringResource(R.string.settings_limit_minutes, minutes),
                        onClick = { onChoose(minutes) },
                        showDivider = index != SessionDurationLogic.PRESETS.lastIndex,
                    )
                }
                Spacer(Modifier.height(Space.sm))
                XypiTextField(
                    value = customText,
                    onValueChange = { customText = it },
                    label = stringResource(R.string.pause_session_custom),
                    helperText = stringResource(R.string.pause_session_custom_hint),
                    errorText = if (customInvalid) {
                        stringResource(R.string.pause_session_custom_error)
                    } else {
                        null
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            actions = {
                SheetActionRow(
                    label = stringResource(R.string.pause_cancel),
                    onClick = onCancel,
                    showDivider = true,
                )
                SheetActionRow(
                    label = stringResource(R.string.pause_open),
                    onClick = { customMinutes?.let(onChoose) },
                    enabled = customMinutes != null,
                    emphasized = false,
                )
            },
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun PauseScreenPreviewDark() {
    XypiTheme {
        PauseScreen(
            appLabel = "Instagram",
            onChoose = {},
            onCancel = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640, fontScale = 2f)
@Composable
private fun PauseScreenPreviewLargeFont() {
    XypiTheme {
        PauseScreen(
            appLabel = "Instagram",
            onChoose = {},
            onCancel = {},
        )
    }
}
