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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private data class DrawerSection(
    val key: String,
    val entries: List<AppEntry>,
    val startIndex: Int,
)

@Composable
fun AppDrawerScreen(
    apps: List<AppEntry>,
    customLabels: Map<String, String>,
    onAppClick: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
    railSide: AlphabetRailSide = AlphabetRailSide.Right,
) {
    // Seksi dan kuncinya dari label tampilan agar hasil ganti nama ikut terkelompok benar.
    val sections = remember(apps, customLabels) {
        var startIndex = 0
        AppListLogic.sortedApps(apps)
            .groupBy { AppListLogic.sectionKey(AppListLogic.displayLabel(it, customLabels)) }
            .toList()
            .sortedWith(compareBy({ it.first == "#" }, { it.first }))
            .map { (key, entries) ->
                DrawerSection(key, entries, startIndex).also { startIndex += 1 + entries.size }
            }
    }
    val railLetters = remember(sections) { sections.map { it.key } }
    // Satu entri per item LazyColumn (header + baris): indeks item -> kunci seksi pemiliknya.
    val itemSections = remember(sections) {
        buildList {
            sections.forEach { section ->
                add(section.key)
                repeat(section.entries.size) { add(section.key) }
            }
        }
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

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var railScrollJob by remember { mutableStateOf<Job?>(null) }
    var programmaticScroll by remember { mutableStateOf(false) }
    val activeLetter by remember(listState, itemSections) {
        derivedStateOf { itemSections.getOrNull(listState.firstVisibleItemIndex) }
    }

    Box(container) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 32.dp, end = 32.dp, bottom = 32.dp),
        ) {
            sections.forEach { section ->
                item(key = "section-${section.key}") {
                    Text(
                        text = section.key,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                }
                items(section.entries) { entry ->
                    AppRow(
                        label = AppListLogic.displayLabel(entry, customLabels),
                        onClick = { onAppClick(entry) },
                        onLongClick = { onAppLongPress(entry) },
                    )
                }
            }
        }
        if (railLetters.isNotEmpty()) {
            AlphabetRail(
                letters = railLetters,
                activeLetter = activeLetter,
                onLetterSelected = { letter ->
                    val target = sections.firstOrNull { it.key == letter }
                    if (target != null) {
                        railScrollJob?.cancel()
                        val job = scope.launch(start = CoroutineStart.LAZY) {
                            try {
                                listState.animateScrollToItem(target.startIndex)
                            } finally {
                                if (railScrollJob === coroutineContext[Job]) {
                                    programmaticScroll = false
                                }
                            }
                        }
                        railScrollJob = job
                        programmaticScroll = true
                        job.start()
                    }
                },
                side = railSide,
                isActive = programmaticScroll,
                modifier = Modifier
                    .align(
                        if (railSide == AlphabetRailSide.Right) Alignment.CenterEnd else Alignment.CenterStart,
                    )
                    .width(48.dp),
            )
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
