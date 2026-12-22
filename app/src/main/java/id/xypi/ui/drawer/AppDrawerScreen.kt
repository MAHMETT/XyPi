package id.xypi.ui.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.ui.theme.XypiTheme
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal const val FAVORITES_SECTION_KEY = "★"

private data class DrawerSection(
    val key: String,
    val entries: List<AppEntry>,
    val startIndex: Int,
)

@Composable
fun AppDrawerScreen(
    apps: List<AppEntry>,
    favorites: List<AppEntry>,
    customLabels: Map<String, String>,
    showSearchBar: Boolean,
    onAppClick: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier,
    railSide: AlphabetRailSide = AlphabetRailSide.Right,
) {
    // Seksi dan kuncinya dari label tampilan agar hasil ganti nama ikut terkelompok benar.
    val sorted = remember(apps) { AppListLogic.sortedApps(apps) }
    val sections = remember(sorted, favorites, customLabels) {
        val letterSections = sorted
            .groupBy { AppListLogic.sectionKey(AppListLogic.displayLabel(it, customLabels)) }
            .toList()
            .sortedWith(compareBy({ AppListLogic.sectionRank(it.first) }, { it.first }))
        val ordered = if (favorites.isEmpty()) {
            letterSections
        } else {
            listOf(FAVORITES_SECTION_KEY to favorites) + letterSections
        }
        var startIndex = 0
        ordered.map { (key, entries) ->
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
    var query by remember { mutableStateOf("") }
    var appliedQuery by remember { mutableStateOf("") }
    LaunchedEffect(query) {
        delay(120)
        appliedQuery = query
    }
    val effectiveQuery = if (showSearchBar) appliedQuery else ""
    val searching = effectiveQuery.isNotBlank()
    val searchResults = remember(sorted, customLabels, effectiveQuery) {
        if (effectiveQuery.isBlank()) {
            emptyList()
        } else {
            AppListLogic.filterApps(sorted, effectiveQuery, customLabels)
        }
    }
    val listStartPadding = if (railSide == AlphabetRailSide.Left) 80.dp else 32.dp
    val listEndPadding = if (railSide == AlphabetRailSide.Right) 80.dp else 32.dp
    val container = modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing)

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var railScrollJob by remember { mutableStateOf<Job?>(null) }
    var programmaticScroll by remember { mutableStateOf(false) }
    val activeLetter by remember(listState, itemSections) {
        derivedStateOf { itemSections.getOrNull(listState.firstVisibleItemIndex) }
    }

    Column(modifier = container) {
        if (showSearchBar) {
            DrawerSearchBar(
                query = query,
                onQueryChange = { query = it },
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            when {
                apps.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.drawer_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(32.dp),
                    )
                }

                searching -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = listStartPadding,
                            end = listEndPadding,
                            bottom = 96.dp,
                        ),
                    ) {
                        items(searchResults) { entry ->
                            AppRow(
                                label = AppListLogic.displayLabel(entry, customLabels),
                                onClick = { onAppClick(entry) },
                                onLongClick = { onAppLongPress(entry) },
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        // Ruang bawah menghindari baris terakhir tertutup pill.
                        contentPadding = PaddingValues(
                            start = listStartPadding,
                            end = listEndPadding,
                            bottom = 96.dp,
                        ),
                    ) {
                        sections.forEach { section ->
                            item(key = "section-${section.key}") {
                                Text(
                                    text = if (section.key == FAVORITES_SECTION_KEY) {
                                        stringResource(R.string.drawer_favorites_title)
                                    } else {
                                        section.key
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 16.dp),
                                )
                            }
                            items(
                                items = section.entries,
                                key = { entry -> section.key + "_" + entry.identityKey() },
                            ) { entry ->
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
                                    railScrollJob = scope.launch {
                                        listState.scrollToItem(target.startIndex)
                                    }
                                }
                            },
                            onDragEnded = { letter ->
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
                                    if (railSide == AlphabetRailSide.Right) {
                                        Alignment.CenterEnd
                                    } else {
                                        Alignment.CenterStart
                                    },
                                )
                                .width(48.dp),
                        )
                    }
                }
            }
            DrawerPill(
                onOpenStats = onOpenStats,
                onOpenSettings = onOpenSettings,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun DrawerSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 32.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onBackground,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .focusRequester(focusRequester),
            decorationBox = { innerTextField ->
                Column(verticalArrangement = Arrangement.Center) {
                    Box {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.drawer_search_hint),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        innerTextField()
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant),
                    )
                }
            },
        )
        IconButton(
            onClick = { focusRequester.requestFocus() },
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = stringResource(R.string.drawer_search_hint),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun DrawerPill(
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val statsDescription = stringResource(R.string.stats_title)
        PillButton(
            onClick = onOpenStats,
            modifier = Modifier.semantics { contentDescription = statsDescription },
        ) {
            Row(
                modifier = Modifier.height(18.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                listOf(8, 12, 18).forEach { barHeight ->
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(barHeight.dp)
                            .background(MaterialTheme.colorScheme.onBackground),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(24.dp)
                .background(MaterialTheme.colorScheme.outline),
        )
        PillButton(onClick = onOpenSettings) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.settings_title),
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun PillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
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

private val PreviewFavorites = listOf(
    PreviewApps[4],
    PreviewApps[0],
)

private val PreviewCustomLabels = mapOf(
    PreviewApps[4].identityKey() to "Peta offline",
)

@Composable
private fun AppDrawerPreviewContent() {
    AppDrawerScreen(
        apps = PreviewApps,
        favorites = PreviewFavorites,
        customLabels = PreviewCustomLabels,
        showSearchBar = true,
        onAppClick = {},
        onAppLongPress = {},
        onOpenSettings = {},
        onOpenStats = {},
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
