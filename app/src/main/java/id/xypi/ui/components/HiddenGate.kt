package id.xypi.ui.components

import android.app.Activity
import android.app.KeyguardManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.R
import id.xypi.ui.theme.XypiTheme

enum class HiddenGateDecision { NoLock, Launch, Open, Ignore }

// resultOk null = sebelum prompt kunci; true/false = hasil prompt.
fun hiddenGateDecision(
    hasSecureLock: Boolean,
    intentAvailable: Boolean,
    resultOk: Boolean?,
): HiddenGateDecision = when {
    !hasSecureLock -> HiddenGateDecision.NoLock
    !intentAvailable -> HiddenGateDecision.Ignore
    resultOk == null -> HiddenGateDecision.Launch
    resultOk -> HiddenGateDecision.Open
    else -> HiddenGateDecision.Ignore
}

@Composable
fun rememberHiddenGate(
    onOpen: () -> Unit,
    onNoLock: () -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val keyguard = remember(context) { context.getSystemService(KeyguardManager::class.java) }
    val promptTitle = stringResource(R.string.settings_hidden_title)
    val promptDescription = stringResource(R.string.hidden_gate_description)
    val latestOnOpen by rememberUpdatedState(onOpen)
    val latestOnNoLock by rememberUpdatedState(onNoLock)
    var inFlight by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        inFlight = false
        val decision = hiddenGateDecision(
            hasSecureLock = keyguard.isDeviceSecure,
            intentAvailable = true,
            resultOk = result.resultCode == Activity.RESULT_OK,
        )
        if (decision == HiddenGateDecision.Open) latestOnOpen()
    }
    return {
        // Prompt kedua selama prompt kunci masih tampil diabaikan.
        if (!inFlight) {
            val hasSecureLock = keyguard.isDeviceSecure
            val intent = if (hasSecureLock) {
                runCatching {
                    keyguard.createConfirmDeviceCredentialIntent(promptTitle, promptDescription)
                }.getOrNull()
            } else {
                null
            }
            when (hiddenGateDecision(hasSecureLock, intent != null, resultOk = null)) {
                HiddenGateDecision.NoLock -> latestOnNoLock()
                HiddenGateDecision.Launch -> if (intent != null) {
                    inFlight = true
                    try {
                        launcher.launch(intent)
                    } catch (e: Exception) {
                        // Gagal membuka prompt di OEM tertentu: diam (fail-closed), lepas penjaga.
                        inFlight = false
                    }
                }
                HiddenGateDecision.Open, HiddenGateDecision.Ignore -> Unit
            }
        }
    }
}

@Composable
fun HiddenNoLockDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    XypiDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.hidden_no_lock_title),
        modifier = modifier,
        content = {
            NoteText(text = stringResource(R.string.hidden_no_lock_body))
        },
        actions = {
            TextAction(
                label = stringResource(R.string.common_close),
                onClick = onDismiss,
            )
        },
    )
}

// Dialog tidak ter-render di preview statis; preview menjaga kontrak kompilasi.
@Preview(showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun HiddenNoLockDialogPreviewLight() {
    XypiTheme(darkTheme = false) {
        HiddenNoLockDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun HiddenNoLockDialogPreviewDark() {
    XypiTheme(darkTheme = true) {
        HiddenNoLockDialog(onDismiss = {})
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 640, fontScale = 2f)
@Composable
private fun HiddenNoLockDialogPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        HiddenNoLockDialog(onDismiss = {})
    }
}
