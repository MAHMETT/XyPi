package id.xypi.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppLoadState
import id.xypi.data.FontSizeOption
import id.xypi.data.UserAppSettingsLogic
import id.xypi.ui.components.HiddenNoLockDialog
import id.xypi.ui.components.PageHeader
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.rememberHiddenGate
import id.xypi.ui.drawer.AlphabetRailSide
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiFontScaleProvider
import id.xypi.ui.theme.XypiTheme

internal enum class SettingsPage { Menu, Permissions, Limits, FontSize, Hidden, Language }

@Composable
fun SettingsScreen(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    accessibilityGranted: Boolean,
    serviceRunning: Boolean,
    apps: List<AppEntry>,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    disturbingKeys: Set<String>,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    languageOptions: List<LanguageOption>,
    selectedLanguageTag: String?,
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onAccessibilityPermissionClick: () -> Unit,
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
        accessibilityGranted = accessibilityGranted,
        serviceRunning = serviceRunning,
        apps = apps,
        allApps = allApps,
        hiddenKeys = hiddenKeys,
        disturbingKeys = disturbingKeys,
        railSide = railSide,
        fontSize = fontSize,
        languageOptions = languageOptions,
        selectedLanguageTag = selectedLanguageTag,
        customLabels = customLabels,
        onUsagePermissionClick = onUsagePermissionClick,
        onOverlayPermissionClick = onOverlayPermissionClick,
        onNotificationsPermissionClick = onNotificationsPermissionClick,
        onAccessibilityPermissionClick = onAccessibilityPermissionClick,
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
    accessibilityGranted: Boolean,
    serviceRunning: Boolean,
    apps: List<AppEntry>,
    allApps: List<AppEntry>,
    hiddenKeys: Set<String>,
    disturbingKeys: Set<String>,
    railSide: AlphabetRailSide,
    fontSize: FontSizeOption,
    languageOptions: List<LanguageOption>,
    selectedLanguageTag: String?,
    customLabels: Map<String, String>,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onAccessibilityPermissionClick: () -> Unit,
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
    val disturbingPackages = remember(disturbingKeys) {
        UserAppSettingsLogic.disturbingPackageNames(disturbingKeys)
    }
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
                    SettingsPage.Limits -> AppTogglePage(
                        title = title,
                        onBack = onSubpageBack,
                        helperText = stringResource(R.string.settings_limits_intro),
                        loadState = loadState,
                        apps = apps,
                        customLabels = customLabels,
                        checked = { entry -> entry.packageName in disturbingPackages },
                        checkedStateTextRes = R.string.status_active,
                        uncheckedStateTextRes = R.string.status_inactive,
                        emptyText = stringResource(R.string.drawer_empty),
                        onToggle = { entry, _ -> onToggleLimitActive(entry) },
                        onRetryLoadApps = onRetryLoadApps,
                        modifier = Modifier.weight(1f),
                    )

                    SettingsPage.Hidden -> AppTogglePage(
                        title = title,
                        onBack = onSubpageBack,
                        helperText = stringResource(R.string.settings_hidden_intro),
                        loadState = loadState,
                        apps = allApps,
                        customLabels = customLabels,
                        checked = { entry -> entry.identityKey() in hiddenKeys },
                        checkedStateTextRes = R.string.status_hidden,
                        uncheckedStateTextRes = R.string.status_visible,
                        emptyText = stringResource(R.string.drawer_empty),
                        onToggle = { entry, hidden -> onSetHidden(entry, hidden) },
                        onRetryLoadApps = onRetryLoadApps,
                        modifier = Modifier.weight(1f),
                        emptyCentered = true,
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
                        accessibilityGranted = accessibilityGranted,
                        limitsCount = apps.count { it.packageName in disturbingPackages },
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
                        accessibilityGranted = accessibilityGranted,
                        onToggleServiceClick = onToggleServiceClick,
                        onUsagePermissionClick = onUsagePermissionClick,
                        onOverlayPermissionClick = onOverlayPermissionClick,
                        onNotificationsPermissionClick = onNotificationsPermissionClick,
                        onAccessibilityPermissionClick = onAccessibilityPermissionClick,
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
internal fun SettingsHeader(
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
        accessibilityGranted = true,
        serviceRunning = true,
        apps = SettingsPreviewApps,
        allApps = SettingsPreviewAllApps,
        hiddenKeys = PreviewHiddenKeys,
        disturbingKeys = setOf(SettingsPreviewApps[0].identityKey()),
        railSide = AlphabetRailSide.Right,
        fontSize = fontSize,
        languageOptions = LANGUAGE_OPTIONS,
        selectedLanguageTag = null,
        customLabels = mapOf(SettingsPreviewApps[1].identityKey() to "WhatsApp Bisnis"),
        onUsagePermissionClick = {},
        onOverlayPermissionClick = {},
        onNotificationsPermissionClick = {},
        onAccessibilityPermissionClick = {},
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
internal fun SettingsPreview(
    page: SettingsPage,
    fontSize: FontSizeOption,
    loadState: AppLoadState = AppLoadState.Loaded(SettingsPreviewApps),
) {
    XypiFontScaleProvider(fontSize) {
        XypiTheme {
            SettingsPreviewContent(page = page, fontSize = fontSize, loadState = loadState)
        }
    }
}
