package id.xypi.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.delay

@Composable
fun DebouncedSearchField(
    placeholder: String,
    clearContentDescription: String,
    onDebouncedQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    initialQuery: String = "",
) {
    var raw by rememberSaveable { mutableStateOf(initialQuery) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    var focused by remember { mutableStateOf(false) }
    var wasImeVisible by remember { mutableStateOf(false) }

    LaunchedEffect(raw) {
        delay(120)
        onDebouncedQueryChange(raw)
    }
    BackHandler(enabled = focused) { focusManager.clearFocus() }
    // Tutup keyboard lewat back tidak selalu sampai ke BackHandler, jadi blur saat IME menghilang.
    LaunchedEffect(imeVisible, focused) {
        if (wasImeVisible && !imeVisible && focused) focusManager.clearFocus()
        wasImeVisible = imeVisible
    }
    SearchField(
        value = raw,
        onValueChange = { raw = it },
        placeholder = placeholder,
        clearContentDescription = clearContentDescription,
        modifier = modifier,
        enabled = enabled,
        fieldModifier = Modifier
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused },
        onClear = {
            raw = ""
            focusRequester.requestFocus()
        },
    )
}

@Composable
private fun DebouncedSearchFieldPreviewContent(query: String) {
    XypiTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(Space.sm),
        ) {
            DebouncedSearchField(
                placeholder = "Cari aplikasi",
                clearContentDescription = "Hapus pencarian",
                onDebouncedQueryChange = {},
                initialQuery = query,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 100)
@Composable
private fun DebouncedSearchFieldPreviewEmpty() {
    DebouncedSearchFieldPreviewContent(query = "")
}

@Preview(showBackground = true, widthDp = 320, heightDp = 100)
@Composable
private fun DebouncedSearchFieldPreviewFilled() {
    DebouncedSearchFieldPreviewContent(query = "wa")
}

@Preview(showBackground = true, widthDp = 320, heightDp = 120, fontScale = 2f)
@Composable
private fun DebouncedSearchFieldPreviewLargeFont() {
    DebouncedSearchFieldPreviewContent(query = "wa")
}
