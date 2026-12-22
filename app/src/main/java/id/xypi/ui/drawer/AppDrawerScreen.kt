package id.xypi.ui.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.ui.theme.XypiTheme

@Composable
fun AppDrawerScreen(
    apps: List<AppEntry>,
    customLabels: Map<String, String>,
    onAppClick: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sections = remember(apps) {
        AppListLogic.sortedApps(apps)
            .groupBy { AppListLogic.sectionKey(it.label) }
            .toList()
            .sortedWith(compareBy({ it.first == "#" }, { it.first }))
    }
    val container = modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing)

    if (apps.isEmpty()) {
        Box(container.padding(32.dp)) {
            Text(
                text = stringResource(R.string.drawer_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    LazyColumn(
        modifier = container,
        contentPadding = PaddingValues(start = 32.dp, end = 32.dp, bottom = 32.dp),
    ) {
        sections.forEach { (key, entries) ->
            item(key = "section-$key") {
                Text(
                    text = key,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
            items(entries) { entry ->
                AppRow(
                    label = AppListLogic.displayLabel(entry, customLabels),
                    onClick = { onAppClick(entry) },
                    onLongClick = { onAppLongPress(entry) },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(
    label: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .background(if (pressed) MaterialTheme.colorScheme.outline else Color.Transparent)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun previewApp(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)

private val PreviewApps = listOf(
    previewApp("whatsApp"),
    previewApp("3D Agile"),
    previewApp("Chrome"),
    previewApp("kamera"),
    previewApp("Peta"),
    previewApp("Kalkulator"),
)

private val PreviewCustomLabels = mapOf(
    PreviewApps[4].identityKey() to "Peta offline",
)

@Composable
private fun AppDrawerPreviewContent() {
    AppDrawerScreen(
        apps = PreviewApps,
        customLabels = PreviewCustomLabels,
        onAppClick = {},
        onAppLongPress = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun AppDrawerPreviewLight() {
    XypiTheme(darkTheme = false) {
        AppDrawerPreviewContent()
    }
}

@Preview(showBackground = true)
@Composable
private fun AppDrawerPreviewDark() {
    XypiTheme(darkTheme = true) {
        AppDrawerPreviewContent()
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun AppDrawerPreviewLargeFont() {
    XypiTheme(darkTheme = false) {
        AppDrawerPreviewContent()
    }
}
