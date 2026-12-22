package id.xypi.ui.pause

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.delay

internal object PauseCountdownLogic {
    fun remainingSeconds(elapsedMs: Long, durationMs: Long): Int {
        if (elapsedMs >= durationMs) return 0
        return ((durationMs - elapsedMs + 999L) / 1000L).toInt()
    }

    fun isFinished(elapsedMs: Long, durationMs: Long): Boolean = elapsedMs >= durationMs
}

@Composable
fun PauseScreen(
    appLabel: String,
    durationSeconds: Int,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val durationMs = durationSeconds.coerceAtLeast(0) * 1000L
    val startedAt = remember { SystemClock.elapsedRealtime() }
    var elapsedMs by remember { mutableStateOf(0L) }
    LaunchedEffect(durationSeconds) {
        while (true) {
            elapsedMs = SystemClock.elapsedRealtime() - startedAt
            if (PauseCountdownLogic.isFinished(elapsedMs, durationMs)) break
            delay(200L)
        }
    }
    PauseScreenContent(
        appLabel = appLabel,
        remainingSeconds = PauseCountdownLogic.remainingSeconds(elapsedMs, durationMs),
        canOpen = PauseCountdownLogic.isFinished(elapsedMs, durationMs),
        onOpen = onOpen,
        onCancel = onCancel,
        modifier = modifier,
    )
}

@Composable
private fun PauseScreenContent(
    appLabel: String,
    remainingSeconds: Int,
    canOpen: Boolean,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countdownDescription =
        stringResource(R.string.pause_countdown_description, remainingSeconds)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, top = 64.dp, end = 32.dp, bottom = 32.dp),
    ) {
        Text(
            text = stringResource(R.string.pause_title, appLabel),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(16.dp))
        // Angka berganti tiap detik tanpa animasi (DESIGN "Gerak").
        Text(
            text = remainingSeconds.toString(),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = countdownDescription
            },
        )
        Spacer(Modifier.height(32.dp))
        TextButton(
            onClick = onCancel,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = stringResource(R.string.pause_cancel),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        TextButton(
            onClick = onOpen,
            enabled = canOpen,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = stringResource(R.string.pause_open),
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PauseScreenPreviewFinished() {
    XypiTheme(darkTheme = false) {
        PauseScreenContent(
            appLabel = "Instagram",
            remainingSeconds = 0,
            canOpen = true,
            onOpen = {},
            onCancel = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PauseScreenPreviewFinishedDark() {
    XypiTheme(darkTheme = true) {
        PauseScreenContent(
            appLabel = "Instagram",
            remainingSeconds = 0,
            canOpen = true,
            onOpen = {},
            onCancel = {},
        )
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun PauseScreenPreviewFinishedLargeFont() {
    XypiTheme(darkTheme = false) {
        PauseScreenContent(
            appLabel = "Instagram",
            remainingSeconds = 0,
            canOpen = true,
            onOpen = {},
            onCancel = {},
        )
    }
}
