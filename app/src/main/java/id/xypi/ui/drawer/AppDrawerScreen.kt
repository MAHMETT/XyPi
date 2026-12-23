package id.xypi.ui.drawer

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.HiddenNoLockDialog
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.TextRow
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.rememberHiddenGate
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiShapes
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
    hiddenApps: List<AppEntry>,
    customLabels: Map<String, String>,
    showSearchBar: Boolean,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier,
    railSide: AlphabetRailSide = AlphabetRailSide.Right,
) {
    // Daftar dari repository sudah terurut abjad; drawer tidak mengurut ulang.
    // Seksi dan kuncinya dari label tampilan agar hasil ganti nama ikut terkelompok benar.
    val sorted = apps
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
    val listStartPadding = if (railSide == AlphabetRailSide.Left) Sizes.railGutter else Sizes.pageMargin
    val listEndPadding = if (railSide == AlphabetRailSide.Right) Sizes.railGutter else Sizes.pageMargin
    val longPressMenuLabel = stringResource(R.string.common_long_press_app_menu)

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var railScrollJob by remember { mutableStateOf<Job?>(null) }
    var programmaticScroll by remember { mutableStateOf(false) }
    val activeLetterState = remember(listState, itemSections) {
        derivedStateOf { itemSections.getOrNull(listState.firstVisibleItemIndex) }
    }

    var pillExpanded by remember { mutableStateOf(false) }
    var hiddenSheetOpen by remember { mutableStateOf(false) }
    var noLockDialogOpen by remember { mutableStateOf(false) }
    val triggerHiddenGate = rememberHiddenGate(
        onOpen = {
            pillExpanded = false
            hiddenSheetOpen = true
        },
        onNoLock = { noLockDialogOpen = true },
    )
    // Terdaftar setelah BackHandler akar MainActivity: LIFO membuat pill menang saat melebar.
    BackHandler(enabled = pillExpanded) { pillExpanded = false }

    XypiScaffold(
        scrollable = false,
        horizontalMargin = 0.dp,
        topMargin = 0.dp,
        bottomMargin = 0.dp,
        modifier = modifier,
    ) {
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
            when (loadState) {
                AppLoadState.Loading -> StateMessage(
                    text = stringResource(R.string.common_loading_apps),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Sizes.pageMargin),
                )

                AppLoadState.Failed -> StateMessage(
                    text = stringResource(R.string.common_load_failed_apps),
                    actionLabel = stringResource(R.string.common_retry),
                    onAction = onRetryLoadApps,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Sizes.pageMargin),
                )

                is AppLoadState.Loaded -> when {
                    apps.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.drawer_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(Sizes.pageMargin),
                        )
                    }

                    searching -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = listStartPadding,
                                end = listEndPadding,
                                bottom = Sizes.drawerListBottom,
                            ),
                        ) {
                            items(
                                searchResults,
                                key = { it.identityKey() },
                                contentType = { "app" },
                            ) { entry ->
                                TextRow(
                                    label = AppListLogic.displayLabel(entry, customLabels),
                                    labelStyle = MaterialTheme.typography.headlineSmall,
                                    labelMaxLines = 1,
                                    onClick = { onAppClick(entry) },
                                    onLongClickLabel = longPressMenuLabel,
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
                                bottom = Sizes.drawerListBottom,
                            ),
                        ) {
                            sections.forEach { section ->
                                item(
                                    key = "section-${section.key}",
                                    contentType = "header",
                                ) {
                                    Text(
                                        text = if (section.key == FAVORITES_SECTION_KEY) {
                                            stringResource(R.string.drawer_favorites_title)
                                        } else {
                                            section.key
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = Space.sm),
                                    )
                                }
                                items(
                                    items = section.entries,
                                    key = { entry -> section.key + "_" + entry.identityKey() },
                                    contentType = { "app" },
                                ) { entry ->
                                    TextRow(
                                        label = AppListLogic.displayLabel(entry, customLabels),
                                        labelStyle = MaterialTheme.typography.headlineSmall,
                                        labelMaxLines = 1,
                                        onClick = { onAppClick(entry) },
                                        onLongClickLabel = longPressMenuLabel,
                                        onLongClick = { onAppLongPress(entry) },
                                    )
                                }
                            }
                        }
                        if (railLetters.isNotEmpty()) {
                            AlphabetRail(
                                letters = railLetters,
                                activeLetter = { activeLetterState.value },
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
            }
            DrawerPill(
                expanded = pillExpanded,
                onExpandedChange = { pillExpanded = it },
                onOpenHidden = triggerHiddenGate,
                onOpenStats = {
                    pillExpanded = false
                    onOpenStats()
                },
                onOpenSettings = {
                    pillExpanded = false
                    onOpenSettings()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = Space.sm, bottom = Space.sm),
            )
        }
    }
    if (hiddenSheetOpen) {
        HiddenAppsSheet(
            hiddenApps = hiddenApps,
            customLabels = customLabels,
            loadState = loadState,
            onRetryLoadApps = onRetryLoadApps,
            onAppClick = onAppClick,
            onDismiss = { hiddenSheetOpen = false },
        )
    }
    if (noLockDialogOpen) {
        HiddenNoLockDialog(onDismiss = { noLockDialogOpen = false })
    }
}

@Composable
private fun DrawerSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    var focused by remember { mutableStateOf(false) }
    var wasImeVisible by remember { mutableStateOf(false) }

    BackHandler(enabled = focused) { focusManager.clearFocus() }
    // Tutup keyboard lewat back tidak selalu sampai ke BackHandler, jadi blur saat IME menghilang.
    LaunchedEffect(imeVisible, focused) {
        if (wasImeVisible && !imeVisible && focused) focusManager.clearFocus()
        wasImeVisible = imeVisible
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Space.lg, top = Space.sm, end = Space.sm, bottom = Space.xs),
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
                .defaultMinSize(minHeight = Sizes.touch)
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.isFocused },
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
                    Spacer(Modifier.height(Space.xs))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant),
                    )
                }
            },
        )
        val hasQuery = query.isNotEmpty()
        IconButton(
            onClick = {
                if (hasQuery) onQueryChange("")
                focusRequester.requestFocus()
            },
            modifier = Modifier.size(Sizes.touch),
        ) {
            Icon(
                imageVector = if (hasQuery) Icons.Filled.Close else Icons.Filled.Search,
                contentDescription = stringResource(
                    if (hasQuery) R.string.drawer_search_clear else R.string.drawer_search_hint,
                ),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun DrawerPill(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onOpenHidden: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val animationsEnabled = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) != 0f
    }
    // shortcut: skala animasi dibaca sekali per pill; perubahan pengaturan sistem terlihat setelah drawer dibuka ulang.
    val transitionState = remember { MutableTransitionState(expanded) }
    transitionState.targetState = expanded
    val settled = transitionState.currentState == expanded
    val enter = if (animationsEnabled) {
        fadeIn(tween(120)) + expandHorizontally(tween(120), expandFrom = Alignment.End)
    } else {
        fadeIn(snap()) + expandHorizontally(snap(), expandFrom = Alignment.End)
    }
    val exit = if (animationsEnabled) {
        fadeOut(tween(120)) + shrinkHorizontally(tween(120), shrinkTowards = Alignment.End)
    } else {
        fadeOut(snap()) + shrinkHorizontally(snap(), shrinkTowards = Alignment.End)
    }
    val settingsDescription = stringResource(R.string.settings_title)
    Row(
        modifier = modifier
            .height(Sizes.pillButton)
            .clip(XypiShapes.pill)
            .background(MaterialTheme.colorScheme.background)
            .border(
                Sizes.pillDividerWidth,
                MaterialTheme.colorScheme.outline,
                XypiShapes.pill,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val toggleDescription = stringResource(
            if (expanded) R.string.pill_collapse else R.string.pill_expand,
        )
        PillButton(
            onClick = { onExpandedChange(!expanded) },
            enabled = settled,
            modifier = Modifier.semantics { contentDescription = toggleDescription },
        ) {
            Icon(
                imageVector = if (expanded) {
                    Icons.AutoMirrored.Filled.KeyboardArrowRight
                } else {
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(Sizes.icon),
            )
        }
        AnimatedVisibility(
            visibleState = transitionState,
            enter = enter,
            exit = exit,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PillDivider()
                val hiddenDescription = stringResource(R.string.settings_hidden_title)
                PillButton(
                    onClick = onOpenHidden,
                    enabled = settled,
                    modifier = Modifier.semantics { contentDescription = hiddenDescription },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(Sizes.icon),
                    )
                }
                val statsDescription = stringResource(R.string.stats_title)
                PillButton(
                    onClick = onOpenStats,
                    enabled = settled,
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
                PillDivider()
                PillButton(
                    onClick = onOpenSettings,
                    enabled = settled,
                    modifier = Modifier.semantics { contentDescription = settingsDescription },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(Sizes.icon),
                    )
                }
            }
        }
    }
}

@Composable
private fun PillDivider() {
    Box(
        modifier = Modifier
            .width(Sizes.pillDividerWidth)
            .height(Sizes.pillDividerHeight)
            .background(MaterialTheme.colorScheme.outline),
    )
}

@Composable
private fun PillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(Sizes.pillButton)
            .clip(XypiShapes.pill)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

private fun previewApp(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)

// Urutan sudah terurut abjad seperti daftar dari repository.
private val PreviewApps = listOf(
    previewApp("3D Agile"),
    previewApp("Chrome"),
    previewApp("Kalkulator"),
    previewApp("kamera"),
    previewApp("Peta"),
    previewApp("whatsApp"),
)

private val PreviewFavorites = listOf(
    PreviewApps[4],
    PreviewApps[5],
)

private val PreviewCustomLabels = mapOf(
    PreviewApps[4].identityKey() to "Peta offline",
)

@Composable
private fun AppDrawerPreviewContent() {
    AppDrawerScreen(
        apps = PreviewApps,
        favorites = PreviewFavorites,
        hiddenApps = listOf(PreviewApps[1]),
        customLabels = PreviewCustomLabels,
        showSearchBar = true,
        loadState = AppLoadState.Loaded(PreviewApps),
        onRetryLoadApps = {},
        onAppClick = {},
        onAppLongPress = {},
        onOpenSettings = {},
        onOpenStats = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun AppDrawerPreviewFailed() {
    XypiTheme(darkTheme = false) {
        AppDrawerScreen(
            apps = emptyList(),
            favorites = emptyList(),
            hiddenApps = emptyList(),
            customLabels = emptyMap(),
            showSearchBar = true,
            loadState = AppLoadState.Failed,
            onRetryLoadApps = {},
            onAppClick = {},
            onAppLongPress = {},
            onOpenSettings = {},
            onOpenStats = {},
        )
    }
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

@Composable
private fun DrawerPillPreviewContent(
    expanded: Boolean,
    darkTheme: Boolean,
    fontSize: FontSizeOption = FontSizeOption.Normal,
) {
    XypiTheme(darkTheme = darkTheme) {
        XypiFontScaleProvider(fontSize) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(Space.sm),
                contentAlignment = Alignment.BottomEnd,
            ) {
                DrawerPill(
                    expanded = expanded,
                    onExpandedChange = {},
                    onOpenHidden = {},
                    onOpenStats = {},
                    onOpenSettings = {},
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 260, heightDp = 80)
@Composable
private fun DrawerPillPreviewCollapsedLight() {
    DrawerPillPreviewContent(expanded = false, darkTheme = false)
}

@Preview(showBackground = true, widthDp = 260, heightDp = 80)
@Composable
private fun DrawerPillPreviewExpandedLight() {
    DrawerPillPreviewContent(expanded = true, darkTheme = false)
}

@Preview(showBackground = true, widthDp = 260, heightDp = 80)
@Composable
private fun DrawerPillPreviewExpandedDark() {
    DrawerPillPreviewContent(expanded = true, darkTheme = true)
}

@Preview(showBackground = true, widthDp = 260, heightDp = 80, fontScale = 2f)
@Composable
private fun DrawerPillPreviewExpandedLargeFont() {
    DrawerPillPreviewContent(expanded = true, darkTheme = false)
}

@Preview(showBackground = true, widthDp = 260, heightDp = 80)
@Composable
private fun DrawerPillPreviewExpandedExtraLarge() {
    DrawerPillPreviewContent(
        expanded = true,
        darkTheme = false,
        fontSize = FontSizeOption.ExtraLarge,
    )
}

@Composable
private fun DrawerSearchBarPreviewContent(darkTheme: Boolean) {
    XypiTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),
        ) {
            DrawerSearchBar(query = "wa", onQueryChange = {})
        }
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 80)
@Composable
private fun DrawerSearchBarPreviewLight() {
    DrawerSearchBarPreviewContent(darkTheme = false)
}

@Preview(showBackground = true, widthDp = 320, heightDp = 80)
@Composable
private fun DrawerSearchBarPreviewDark() {
    DrawerSearchBarPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, widthDp = 320, heightDp = 80, fontScale = 2f)
@Composable
private fun DrawerSearchBarPreviewLargeFont() {
    DrawerSearchBarPreviewContent(darkTheme = false)
}
