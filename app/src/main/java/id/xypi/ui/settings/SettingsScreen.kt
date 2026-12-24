package id.xypi.ui.settings

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.FontSizeOption
import id.xypi.ui.components.CheckRow
import id.xypi.ui.components.ChoiceDropdownMenuItem
import id.xypi.ui.components.DebouncedSearchField
import id.xypi.ui.components.GroupedCard
import id.xypi.ui.components.HiddenNoLockDialog
import id.xypi.ui.components.PageHeader
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.SectionHeader
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.SwitchRow
import id.xypi.ui.components.ValueRow
import id.xypi.ui.components.XypiDropdownMenu
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.groupedRowShape
import id.xypi.ui.components.rememberHiddenGate
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme

private enum class SettingsPage { Menu, Permissions, Limits, FontSize, Hidden, Language }

@Composable
fun SettingsScreen(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    serviceRunning: Boolean,
    apps: List<AppEntry>,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    hiddenCount: Int,
    disturbingKeys: Set<String>,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    languageOptions: List<LanguageOption>,
    selectedLanguageTag: String?,
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onToggleServiceClick: () -> Unit,
    onToggleLimitActive: (AppEntry) -> Unit,
    onSetHidden: (AppEntry, Boolean) -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
    onFontSizeChange: (FontSizeOption) -> Unit,
    onLanguageChange: (String?) -> Unit,
    onBack: () -> Unit,
    showSearchBar: Boolean,
    onToggleSearchBar: () -> Unit,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.Menu) }

    BackHandler(enabled = page != SettingsPage.Menu) {
        page = SettingsPage.Menu
    }

    SettingsContent(
        page = page,
        onPageChange = { page = it },
        usageGranted = usageGranted,
        overlayGranted = overlayGranted,
        notificationsGranted = notificationsGranted,
        serviceRunning = serviceRunning,
        apps = apps,
        allApps = allApps,
        hiddenKeys = hiddenKeys,
        hiddenCount = hiddenCount,
        disturbingKeys = disturbingKeys,
        railSide = railSide,
        fontSize = fontSize,
        languageOptions = languageOptions,
        selectedLanguageTag = selectedLanguageTag,
        customLabels = customLabels,
        onUsagePermissionClick = onUsagePermissionClick,
        onOverlayPermissionClick = onOverlayPermissionClick,
        onNotificationsPermissionClick = onNotificationsPermissionClick,
        onToggleServiceClick = onToggleServiceClick,
        onToggleLimitActive = onToggleLimitActive,
        onSetHidden = onSetHidden,
        onRailSideChange = onRailSideChange,
        onFontSizeChange = onFontSizeChange,
        onLanguageChange = onLanguageChange,
        onBack = onBack,
        showSearchBar = showSearchBar,
        onToggleSearchBar = onToggleSearchBar,
        loadState = loadState,
        onRetryLoadApps = onRetryLoadApps,
        modifier = modifier,
    )
}

@Composable
private fun SettingsContent(
    page: SettingsPage,
    onPageChange: (SettingsPage) -> Unit,
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    serviceRunning: Boolean,
    apps: List<AppEntry>,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    hiddenCount: Int,
    disturbingKeys: Set<String>,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    languageOptions: List<LanguageOption>,
    selectedLanguageTag: String?,
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onToggleServiceClick: () -> Unit,
    onToggleLimitActive: (AppEntry) -> Unit,
    onSetHidden: (AppEntry, Boolean) -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
    onFontSizeChange: (FontSizeOption) -> Unit,
    onLanguageChange: (String?) -> Unit,
    onBack: () -> Unit,
    showSearchBar: Boolean,
    onToggleSearchBar: () -> Unit,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showNoLockDialog by remember { mutableStateOf(false) }
    val triggerHiddenGate = rememberHiddenGate(
        onOpen = { onPageChange(SettingsPage.Hidden) },
        onNoLock = { showNoLockDialog = true },
    )
    key(page) {
        if (page == SettingsPage.Limits ||
            page == SettingsPage.Hidden ||
            page == SettingsPage.Language
        ) {
            // Daftar panjang: satu LazyColumn (header ikut item pertama) agar hanya baris terlihat yang disusun.
            XypiScaffold(modifier = modifier, scrollable = false) {
                val title = stringResource(pageTitleRes(page))
                val onSubpageBack: () -> Unit = { onPageChange(SettingsPage.Menu) }
                when (page) {
                    SettingsPage.Limits -> LimitsPage(
                        title = title,
                        onBack = onSubpageBack,
                        helperText = stringResource(R.string.settings_limits_intro),
                        loadState = loadState,
                        apps = apps,
                        disturbingKeys = disturbingKeys,
                        customLabels = customLabels,
                        onToggleLimitActive = onToggleLimitActive,
                        onRetryLoadApps = onRetryLoadApps,
                        modifier = Modifier.weight(1f),
                    )

                    SettingsPage.Hidden -> HiddenPage(
                        title = title,
                        onBack = onSubpageBack,
                        helperText = stringResource(R.string.settings_hidden_intro),
                        loadState = loadState,
                        allApps = allApps,
                        hiddenKeys = hiddenKeys,
                        customLabels = customLabels,
                        onSetHidden = onSetHidden,
                        onRetryLoadApps = onRetryLoadApps,
                        modifier = Modifier.weight(1f),
                    )

                    else -> LanguagePage(
                        title = title,
                        onBack = onSubpageBack,
                        languageOptions = languageOptions,
                        selectedLanguageTag = selectedLanguageTag,
                        onLanguageChange = onLanguageChange,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            XypiScaffold(modifier = modifier) {
                val helperText = if (page == SettingsPage.FontSize) {
                    stringResource(R.string.settings_font_size_body)
                } else {
                    null
                }
                SettingsHeader(
                    title = stringResource(pageTitleRes(page)),
                    onBack = {
                        if (page == SettingsPage.Menu) {
                            onBack()
                        } else {
                            onPageChange(SettingsPage.Menu)
                        }
                    },
                    supportingText = helperText,
                )

                when (page) {
                    SettingsPage.Menu -> MenuPage(
                        usageGranted = usageGranted,
                        overlayGranted = overlayGranted,
                        notificationsGranted = notificationsGranted,
                        limitsCount = disturbingKeys.size,
                        hiddenCount = hiddenCount,
                        railSide = railSide,
                        fontSize = fontSize,
                        languageOptions = languageOptions,
                        selectedLanguageTag = selectedLanguageTag,
                        showSearchBar = showSearchBar,
                        onPageChange = onPageChange,
                        onHiddenClick = triggerHiddenGate,
                        onToggleSearchBar = onToggleSearchBar,
                        onRailSideChange = onRailSideChange,
                    )

                    SettingsPage.Permissions -> PermissionsPage(
                        serviceRunning = serviceRunning,
                        usageGranted = usageGranted,
                        overlayGranted = overlayGranted,
                        notificationsGranted = notificationsGranted,
                        onToggleServiceClick = onToggleServiceClick,
                        onUsagePermissionClick = onUsagePermissionClick,
                        onOverlayPermissionClick = onOverlayPermissionClick,
                        onNotificationsPermissionClick = onNotificationsPermissionClick,
                    )

                    SettingsPage.Limits -> Unit

                    SettingsPage.FontSize -> FontSizePage(
                        fontSize = fontSize,
                        onFontSizeChange = onFontSizeChange,
                    )

                    SettingsPage.Hidden -> Unit

                    SettingsPage.Language -> Unit
                }
            }
        }
    }
    if (showNoLockDialog) {
        HiddenNoLockDialog(onDismiss = { showNoLockDialog = false })
    }
}

private fun pageTitleRes(page: SettingsPage): Int = when (page) {
    SettingsPage.Menu -> R.string.settings_title
    SettingsPage.Permissions -> R.string.settings_permissions_title
    SettingsPage.Limits -> R.string.settings_limits_title
    SettingsPage.FontSize -> R.string.settings_menu_font_size
    SettingsPage.Hidden -> R.string.settings_hidden_title
    SettingsPage.Language -> R.string.language_title
}

@Composable
private fun SettingsHeader(
    title: String,
    onBack: () -> Unit,
    supportingText: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        PageHeader(title = title, onBack = onBack)
        if (supportingText != null) {
            Spacer(Modifier.height(Space.xs))
            SectionFooter(text = supportingText)
        }
        Spacer(Modifier.height(Space.md))
    }
}

@Composable
private fun MenuPage(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    limitsCount: Int,
    hiddenCount: Int,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    languageOptions: List<LanguageOption>,
    selectedLanguageTag: String?,
    showSearchBar: Boolean,
    onPageChange: (SettingsPage) -> Unit,
    onHiddenClick: () -> Unit,
    onToggleSearchBar: () -> Unit,
    onRailSideChange: (AlphabetRailSide) -> Unit,
) {
    var railExpanded by remember { mutableStateOf(false) }
    val activePermissions = listOf(usageGranted, overlayGranted, notificationsGranted).count { it }
    val languageEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val languageValue = if (selectedLanguageTag == null) {
        stringResource(R.string.language_auto)
    } else {
        languageOptions.firstOrNull {
            languageTagMatches(selectedLanguageTag, it.languageTag)
        }?.endonym ?: stringResource(R.string.language_auto)
    }
    SectionHeader(text = stringResource(R.string.settings_section_general))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        ValueRow(
            label = stringResource(R.string.settings_permissions_title),
            value = stringResource(R.string.settings_permissions_summary, activePermissions),
            onClick = { onPageChange(SettingsPage.Permissions) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_limits_title),
            value = stringResource(R.string.settings_limits_count, limitsCount),
            onClick = { onPageChange(SettingsPage.Limits) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_hidden_title),
            value = stringResource(R.string.settings_limits_count, hiddenCount),
            onClick = onHiddenClick,
        )
    }
    Spacer(Modifier.height(Space.lg))
    SectionHeader(text = stringResource(R.string.settings_section_appearance))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        SwitchRow(
            label = stringResource(R.string.settings_search_bar),
            checked = showSearchBar,
            onCheckedChange = { onToggleSearchBar() },
            stateDescriptionText = stringResource(
                if (showSearchBar) R.string.status_active else R.string.status_inactive,
            ),
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_rail_title),
            value = stringResource(
                if (railSide == AlphabetRailSide.Right) {
                    R.string.settings_rail_right
                } else {
                    R.string.settings_rail_left
                },
            ),
            onClick = { railExpanded = !railExpanded },
            expanded = railExpanded,
            showDivider = true,
            dropdownMenu = {
                XypiDropdownMenu(
                    expanded = railExpanded,
                    onDismissRequest = { railExpanded = false },
                ) {
                    ChoiceDropdownMenuItem(
                        text = stringResource(R.string.settings_rail_right),
                        selected = railSide == AlphabetRailSide.Right,
                        onClick = {
                            railExpanded = false
                            onRailSideChange(AlphabetRailSide.Right)
                        },
                    )
                    ChoiceDropdownMenuItem(
                        text = stringResource(R.string.settings_rail_left),
                        selected = railSide == AlphabetRailSide.Left,
                        onClick = {
                            railExpanded = false
                            onRailSideChange(AlphabetRailSide.Left)
                        },
                    )
                }
            },
        )
        ValueRow(
            label = stringResource(R.string.settings_menu_font_size),
            value = fontSizeLabel(fontSize),
            onClick = { onPageChange(SettingsPage.FontSize) },
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.language_title),
            value = languageValue,
            onClick = { if (languageEnabled) onPageChange(SettingsPage.Language) },
            enabled = languageEnabled,
        )
    }
    if (!languageEnabled) {
        Spacer(Modifier.height(Space.xs))
        SectionFooter(text = stringResource(R.string.language_api_note))
    }
}

@Composable
private fun PermissionsPage(
    serviceRunning: Boolean,
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    onToggleServiceClick: () -> Unit,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
) {
    SectionHeader(text = stringResource(R.string.settings_section_service))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        SwitchRow(
            label = stringResource(R.string.settings_service_title),
            checked = serviceRunning,
            onCheckedChange = { onToggleServiceClick() },
            stateDescriptionText = stringResource(
                if (serviceRunning) R.string.status_active else R.string.status_inactive,
            ),
        )
    }
    if (!serviceRunning) {
        Spacer(Modifier.height(Space.xs))
        SectionFooter(text = stringResource(R.string.settings_service_inactive))
    }
    Spacer(Modifier.height(Space.lg))
    SectionHeader(text = stringResource(R.string.settings_section_permissions))
    Spacer(Modifier.height(Space.xs))
    GroupedCard {
        ValueRow(
            label = stringResource(R.string.settings_usage_permission),
            value = permissionStatus(usageGranted),
            onClick = onUsagePermissionClick,
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_overlay_permission),
            value = permissionStatus(overlayGranted),
            onClick = onOverlayPermissionClick,
            showDivider = true,
        )
        ValueRow(
            label = stringResource(R.string.settings_notifications_permission),
            value = permissionStatus(notificationsGranted),
            onClick = onNotificationsPermissionClick,
        )
    }
    Spacer(Modifier.height(Space.xs))
    SectionFooter(text = stringResource(R.string.t1_usage_rationale))
    Spacer(Modifier.height(Space.xs))
    SectionFooter(text = stringResource(R.string.t1_overlay_rationale))
}

@Composable
private fun LimitsPage(
    title: String,
    onBack: () -> Unit,
    helperText: String,
    loadState: AppLoadState,
    apps: List<AppEntry>,
    disturbingKeys: Set<String>,
    customLabels: Map<String, String>,
    onToggleLimitActive: (AppEntry) -> Unit,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var appliedQuery by rememberSaveable { mutableStateOf("") }
    val visibleApps = remember(apps, customLabels, appliedQuery) {
        AppListLogic.filterApps(apps, appliedQuery, customLabels)
    }
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item(contentType = "header") {
            SettingsHeader(
                title = title,
                onBack = onBack,
                supportingText = helperText,
            )
        }
        when (loadState) {
            AppLoadState.Loading -> item(contentType = "message") {
                StateMessage(text = stringResource(R.string.common_loading_apps))
            }

            AppLoadState.Failed -> item(contentType = "message") {
                StateMessage(
                    text = stringResource(R.string.common_load_failed_apps),
                    actionLabel = stringResource(R.string.common_retry),
                    onAction = onRetryLoadApps,
                )
            }

            is AppLoadState.Loaded -> {
                if (apps.isEmpty()) {
                    item(contentType = "message") {
                        StateMessage(text = stringResource(R.string.drawer_empty))
                    }
                } else {
                    item(contentType = "search") {
                        DebouncedSearchField(
                            placeholder = stringResource(R.string.drawer_search_hint),
                            clearContentDescription = stringResource(R.string.drawer_search_clear),
                            onDebouncedQueryChange = { appliedQuery = it },
                            modifier = Modifier.padding(bottom = Space.xs),
                        )
                    }
                    if (visibleApps.isEmpty()) {
                        item(contentType = "message") {
                            StateMessage(text = stringResource(R.string.drawer_search_no_results))
                        }
                    } else {
                        itemsIndexed(
                            items = visibleApps,
                            key = { _, entry -> entry.identityKey() },
                            contentType = { _, _ -> "app" },
                        ) { index, entry ->
                            val entryKey = entry.identityKey()
                            val active = entryKey in disturbingKeys
                            AppSwitchRow(
                                entry = entry,
                                label = AppListLogic.displayLabel(entry, customLabels),
                                checked = active,
                                stateDescriptionText = stringResource(
                                    if (active) R.string.status_active else R.string.status_inactive,
                                ),
                                shape = groupedRowShape(index, visibleApps.size),
                                showDivider = index != visibleApps.lastIndex,
                                onCheckedChange = { onToggleLimitActive(entry) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppSwitchRow(
    entry: AppEntry,
    label: String,
    checked: Boolean,
    stateDescriptionText: String,
    shape: Shape,
    showDivider: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val latest by rememberUpdatedState(onCheckedChange)
    val stableOnCheckedChange = remember(entry) { { checked: Boolean -> latest(checked) } }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
    ) {
        SwitchRow(
            label = label,
            checked = checked,
            onCheckedChange = stableOnCheckedChange,
            stateDescriptionText = stateDescriptionText,
            labelMaxLines = 1,
            showDivider = showDivider,
        )
    }
}

@Composable
private fun LanguagePage(
    title: String,
    onBack: () -> Unit,
    languageOptions: List<LanguageOption>,
    selectedLanguageTag: String?,
    onLanguageChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var debouncedQuery by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val followSystemLabel = stringResource(R.string.language_follow_system)
    val rows = remember(languageOptions, debouncedQuery, followSystemLabel) {
        val normalizedQuery = normalizeLanguageSearch(debouncedQuery)
        val showFollowSystem = normalizedQuery.isEmpty() ||
            normalizeLanguageSearch(followSystemLabel).contains(normalizedQuery)
        val visibleOptions = languageOptions.filter { option ->
            normalizedQuery.isEmpty() ||
                normalizeLanguageSearch(option.endonym).contains(normalizedQuery) ||
                normalizeLanguageSearch(option.languageTag).contains(normalizedQuery)
        }
        buildList<Pair<String?, String>> {
            if (showFollowSystem) add(null to followSystemLabel)
            visibleOptions.forEach { add(it.languageTag to it.endonym) }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
    ) {
        item(contentType = "header") {
            SettingsHeader(title = title, onBack = onBack)
        }
        item(contentType = "search") {
            DebouncedSearchField(
                placeholder = stringResource(R.string.language_search_hint),
                clearContentDescription = stringResource(R.string.language_search_clear),
                onDebouncedQueryChange = { debouncedQuery = it },
                modifier = Modifier.padding(bottom = Space.xs),
            )
        }
        if (rows.isEmpty()) {
            item(contentType = "message") {
                SectionFooter(text = stringResource(R.string.language_search_no_results))
            }
        } else {
            itemsIndexed(
                items = rows,
                key = { _, row -> row.first ?: "follow_system" },
                contentType = { _, _ -> "language" },
            ) { index, row ->
                val tag = row.first
                val selected = if (tag == null) {
                    selectedLanguageTag == null
                } else {
                    languageTagMatches(selectedLanguageTag, tag)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = groupedRowShape(index, rows.size),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    CheckRow(
                        label = row.second,
                        selected = selected,
                        onClick = { onLanguageChange(tag) },
                        role = Role.RadioButton,
                        showDivider = index != rows.lastIndex,
                    )
                }
            }
        }
        item(contentType = "footer") {
            Spacer(Modifier.height(Space.xs))
            SectionFooter(text = stringResource(R.string.language_fallback_note))
        }
    }
}

@Composable
private fun FontSizePage(
    fontSize: FontSizeOption,
    onFontSizeChange: (FontSizeOption) -> Unit,
) {
    var selectedOption by remember(fontSize) { mutableStateOf(fontSize) }
    GroupedCard(modifier = Modifier.selectableGroup()) {
        FontSizeOption.entries.forEachIndexed { index, option ->
            CheckRow(
                label = fontSizeLabel(option),
                selected = option == selectedOption,
                onClick = {
                    selectedOption = option
                    onFontSizeChange(option)
                },
                role = Role.RadioButton,
                showDivider = index != FontSizeOption.entries.lastIndex,
            )
        }
    }
    Spacer(Modifier.height(Space.lg))
    SectionHeader(text = stringResource(R.string.settings_font_size_preview_title))
    Spacer(Modifier.height(Space.xs))
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density * (selectedOption.factor / fontSize.factor),
            fontScale = density.fontScale,
        ),
    ) {
        GroupedCard {
            Column(modifier = Modifier.padding(Sizes.pageMargin)) {
                Text(
                    text = stringResource(R.string.settings_font_size_preview_app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    text = stringResource(R.string.settings_font_size_preview_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    text = stringResource(R.string.settings_font_size_preview_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HiddenPage(
    title: String,
    onBack: () -> Unit,
    helperText: String,
    loadState: AppLoadState,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    customLabels: Map<String, String>,
    onSetHidden: (AppEntry, Boolean) -> Unit,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var appliedQuery by rememberSaveable { mutableStateOf("") }
    val visibleApps = remember(allApps, customLabels, appliedQuery) {
        AppListLogic.filterApps(allApps, appliedQuery, customLabels)
    }
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item(contentType = "header") {
            SettingsHeader(
                title = title,
                onBack = onBack,
                supportingText = helperText,
            )
        }
        when (loadState) {
            AppLoadState.Loading -> item(contentType = "message") {
                StateMessage(text = stringResource(R.string.common_loading_apps))
            }

            AppLoadState.Failed -> item(contentType = "message") {
                StateMessage(
                    text = stringResource(R.string.common_load_failed_apps),
                    actionLabel = stringResource(R.string.common_retry),
                    onAction = onRetryLoadApps,
                )
            }

            is AppLoadState.Loaded -> {
                if (allApps.isEmpty()) {
                    item(contentType = "message") {
                        StateMessage(
                            text = stringResource(R.string.drawer_empty),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = Sizes.pageMargin),
                        )
                    }
                } else {
                    item(contentType = "search") {
                        DebouncedSearchField(
                            placeholder = stringResource(R.string.drawer_search_hint),
                            clearContentDescription = stringResource(R.string.drawer_search_clear),
                            onDebouncedQueryChange = { appliedQuery = it },
                            modifier = Modifier.padding(bottom = Space.xs),
                        )
                    }
                    if (visibleApps.isEmpty()) {
                        item(contentType = "message") {
                            StateMessage(text = stringResource(R.string.drawer_search_no_results))
                        }
                    } else {
                        itemsIndexed(
                            items = visibleApps,
                            key = { _, entry -> entry.identityKey() },
                            contentType = { _, _ -> "app" },
                        ) { index, entry ->
                            val entryKey = entry.identityKey()
                            val hidden = entryKey in hiddenKeys
                            AppSwitchRow(
                                entry = entry,
                                label = AppListLogic.displayLabel(entry, customLabels),
                                checked = hidden,
                                stateDescriptionText = stringResource(
                                    if (hidden) R.string.status_hidden else R.string.status_visible,
                                ),
                                shape = groupedRowShape(index, visibleApps.size),
                                showDivider = index != visibleApps.lastIndex,
                                onCheckedChange = { checked -> onSetHidden(entry, checked) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun permissionStatus(granted: Boolean): String =
    stringResource(if (granted) R.string.status_active else R.string.status_inactive)

@Composable
private fun fontSizeLabel(option: FontSizeOption): String = stringResource(
    when (option) {
        FontSizeOption.Small -> R.string.font_size_small
        FontSizeOption.Normal -> R.string.font_size_normal
        FontSizeOption.Large -> R.string.font_size_large
        FontSizeOption.ExtraLarge -> R.string.font_size_extra_large
    },
)

internal fun previewEntry(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)

private val PreviewApps = listOf(
    previewEntry("Instagram"),
    previewEntry("WhatsApp"),
)

private val PreviewAllApps = listOf(
    previewEntry("Chrome"),
    previewEntry("Instagram"),
    previewEntry("WhatsApp"),
)

private val PreviewHiddenKeys = setOf(PreviewAllApps[0].identityKey())

@Composable
private fun SettingsPreviewContent(
    page: SettingsPage,
    fontSize: FontSizeOption,
    loadState: AppLoadState,
) {
    SettingsContent(
        page = page,
        onPageChange = {},
        usageGranted = true,
        overlayGranted = false,
        notificationsGranted = true,
        serviceRunning = true,
        apps = PreviewApps,
        allApps = PreviewAllApps,
        hiddenKeys = PreviewHiddenKeys,
        hiddenCount = PreviewHiddenKeys.size,
        disturbingKeys = setOf(PreviewApps[0].identityKey()),
        railSide = AlphabetRailSide.Right,
        fontSize = fontSize,
        languageOptions = LANGUAGE_OPTIONS,
        selectedLanguageTag = null,
        customLabels = mapOf(PreviewApps[1].identityKey() to "WhatsApp Bisnis"),
        onUsagePermissionClick = {},
        onOverlayPermissionClick = {},
        onNotificationsPermissionClick = {},
        onToggleServiceClick = {},
        onToggleLimitActive = {},
        onSetHidden = { _, _ -> },
        onRailSideChange = {},
        onFontSizeChange = {},
        onLanguageChange = {},
        onBack = {},
        showSearchBar = true,
        onToggleSearchBar = {},
        loadState = loadState,
        onRetryLoadApps = {},
    )
}

@Composable
private fun SettingsPreview(
    page: SettingsPage,
    fontSize: FontSizeOption,
    loadState: AppLoadState = AppLoadState.Loaded(PreviewApps),
) {
    XypiFontScaleProvider(fontSize) {
        XypiTheme {
            SettingsPreviewContent(page = page, fontSize = fontSize, loadState = loadState)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewMenuDark() {
    SettingsPreview(page = SettingsPage.Menu, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewMenuLargeFont() {
    SettingsPreview(page = SettingsPage.Menu, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewPermissionsDark() {
    SettingsPreview(page = SettingsPage.Permissions, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewPermissionsLargeFont() {
    SettingsPreview(page = SettingsPage.Permissions, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLimitsDark() {
    SettingsPreview(page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewLimitsLargeFont() {
    SettingsPreview(page = SettingsPage.Limits, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLimitsFailed() {
    SettingsPreview(
        page = SettingsPage.Limits,
        fontSize = FontSizeOption.Normal,
        loadState = AppLoadState.Failed,
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewFontSizeDark() {
    SettingsPreview(page = SettingsPage.FontSize, fontSize = FontSizeOption.Large)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewFontSizeLargeFont() {
    SettingsPreview(page = SettingsPage.FontSize, fontSize = FontSizeOption.Large)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenDark() {
    SettingsPreview(page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewHiddenLargeFont() {
    SettingsPreview(page = SettingsPage.Hidden, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewHiddenFailed() {
    SettingsPreview(
        page = SettingsPage.Hidden,
        fontSize = FontSizeOption.Normal,
        loadState = AppLoadState.Failed,
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreviewLanguageDark() {
    SettingsPreview(page = SettingsPage.Language, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun SettingsPreviewLanguageLargeFont() {
    SettingsPreview(page = SettingsPage.Language, fontSize = FontSizeOption.Normal)
}

@Preview(showBackground = true, locale = "en")
@Composable
private fun SettingsPreviewLanguageLocaleEn() {
    SettingsPreview(page = SettingsPage.Language, fontSize = FontSizeOption.Normal)
}
