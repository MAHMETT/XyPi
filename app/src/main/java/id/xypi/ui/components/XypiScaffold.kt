package id.xypi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

@Composable
fun XypiScaffold(
    modifier: Modifier = Modifier,
    horizontalMargin: Dp = Sizes.pageMargin,
    topMargin: Dp = Space.lg,
    bottomMargin: Dp = Space.lg,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollModifier = if (scrollable) {
        Modifier.verticalScroll(rememberScrollState())
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .then(scrollModifier)
            .padding(
                start = horizontalMargin,
                end = horizontalMargin,
                top = topMargin,
                bottom = bottomMargin,
            ),
        content = content,
    )
}

@Composable
private fun XypiScaffoldPreviewContent(darkTheme: Boolean) {
    XypiTheme(darkTheme = darkTheme) {
        XypiScaffold {
            SectionTitle("Pengaturan")
            Spacer(Modifier.height(Space.sm))
            NoteText("Contoh isi halaman di dalam scaffold.")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun XypiScaffoldPreviewLight() {
    XypiScaffoldPreviewContent(darkTheme = false)
}

@Preview(showBackground = true)
@Composable
private fun XypiScaffoldPreviewDark() {
    XypiScaffoldPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun XypiScaffoldPreviewLargeFont() {
    XypiScaffoldPreviewContent(darkTheme = false)
}
