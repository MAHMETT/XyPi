package id.xypi.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.UserAppSettingsLogic
import id.xypi.ui.components.NoteText
import id.xypi.ui.components.SectionTitle
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.TextAction
import id.xypi.ui.components.TextRow
import id.xypi.ui.components.XypiMark
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.XypiWordmark
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiTheme

private const val LAST_STEP = 3

@Composable
fun OnboardingScreen(
    apps: List<AppEntry>,
    customLabels: Map<String, String>,
    isDefaultLauncher: Boolean,
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    onRequestDefaultLauncher: () -> Unit,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onFinish: (favoriteKeys: List<String>, disturbingKeys: Set<String>) -> Unit,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableStateOf(0) }
    var favoriteKeys by remember { mutableStateOf(emptyList<String>()) }
    var disturbingKeys by remember { mutableStateOf(emptySet<String>()) }

    OnboardingContent(
        step = step,
        apps = apps,
        customLabels = customLabels,
        isDefaultLauncher = isDefaultLauncher,
        usageGranted = usageGranted,
        overlayGranted = overlayGranted,
        notificationsGranted = notificationsGranted,
        favoriteKeys = favoriteKeys,
        disturbingKeys = disturbingKeys,
        onDefaultClick = onRequestDefaultLauncher,
        onUsageClick = onUsagePermissionClick,
        onOverlayClick = onOverlayPermissionClick,
        onNotificationsClick = onNotificationsPermissionClick,
        onToggleFavorite = { entry ->
            val updated = UserAppSettingsLogic.toggledFavorite(
                favoriteKeys,
                entry.identityKey(),
                AppPreferencesRepository.MAX_FAVORITES,
            )
            if (updated != null) favoriteKeys = updated
        },
        onToggleDisturbing = { entry ->
            val key = entry.identityKey()
            disturbingKeys = if (key in disturbingKeys) disturbingKeys - key else disturbingKeys + key
        },
        onBack = { if (step > 0) step -= 1 },
        onNext = { if (step < LAST_STEP) step += 1 },
        onFinish = { onFinish(favoriteKeys, disturbingKeys) },
        loadState = loadState,
        onRetryLoadApps = onRetryLoadApps,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OnboardingContent(
    step: Int,
    apps: List<AppEntry>,
    customLabels: Map<String, String>,
    isDefaultLauncher: Boolean,
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    favoriteKeys: List<String>,
    disturbingKeys: Set<String>,
    onDefaultClick: () -> Unit,
    onUsageClick: () -> Unit,
    onOverlayClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onToggleFavorite: (AppEntry) -> Unit,
    onToggleDisturbing: (AppEntry) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sortedApps = remember(apps) { AppListLogic.sortedApps(apps) }

    XypiScaffold(
        modifier = modifier,
        topMargin = 64.dp,
        bottomMargin = 16.dp,
        scrollable = false,
    ) {
        when (step) {
            0 -> DefaultStep(
                isDefaultLauncher = isDefaultLauncher,
                onRequestDefaultLauncher = onDefaultClick,
                modifier = Modifier.weight(1f),
            )
            1 -> AppToggleStep(
                title = stringResource(R.string.onboarding_favorites_title),
                body = stringResource(R.string.onboarding_favorites_body),
                apps = sortedApps,
                customLabels = customLabels,
                selectedKeys = favoriteKeys.toSet(),
                onToggle = onToggleFavorite,
                loadState = loadState,
                onRetryLoadApps = onRetryLoadApps,
                modifier = Modifier.weight(1f),
            )
            2 -> AppToggleStep(
                title = stringResource(R.string.onboarding_disturbing_title),
                body = stringResource(R.string.onboarding_disturbing_body),
                apps = sortedApps,
                customLabels = customLabels,
                selectedKeys = disturbingKeys,
                onToggle = onToggleDisturbing,
                loadState = loadState,
                onRetryLoadApps = onRetryLoadApps,
                modifier = Modifier.weight(1f),
            )
            else -> LimitsStep(
                usageGranted = usageGranted,
                overlayGranted = overlayGranted,
                notificationsGranted = notificationsGranted,
                onUsageClick = onUsageClick,
                onOverlayClick = onOverlayClick,
                onNotificationsClick = onNotificationsClick,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(Space.sm))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Space.md),
        ) {
            if (step > 0) {
                TextAction(label = stringResource(R.string.onboarding_back), onClick = onBack)
            }
            if (step < LAST_STEP) {
                TextAction(label = stringResource(R.string.onboarding_skip), onClick = onNext)
                TextAction(label = stringResource(R.string.onboarding_next), onClick = onNext)
            } else {
                TextAction(label = stringResource(R.string.onboarding_finish), onClick = onFinish)
            }
        }
    }
}

@Composable
private fun DefaultStep(
    isDefaultLauncher: Boolean,
    onRequestDefaultLauncher: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        XypiMark(tileSize = 96.dp)
        Spacer(Modifier.height(Space.sm))
        XypiWordmark()
        Spacer(Modifier.height(Space.lg))
        SectionTitle(text = stringResource(R.string.onboarding_default_title))
        Spacer(Modifier.height(Space.sm))
        NoteText(text = stringResource(R.string.onboarding_default_body))
        Spacer(Modifier.height(Space.lg))
        TextAction(
            label = stringResource(
                if (isDefaultLauncher) {
                    R.string.onboarding_default_done
                } else {
                    R.string.onboarding_default_button
                },
            ),
            onClick = onRequestDefaultLauncher,
            enabled = !isDefaultLauncher,
        )
    }
}

@Composable
private fun AppToggleStep(
    title: String,
    body: String,
    apps: List<AppEntry>,
    customLabels: Map<String, String>,
    selectedKeys: Set<String>,
    onToggle: (AppEntry) -> Unit,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionTitle(text = title)
        Spacer(Modifier.height(Space.sm))
        NoteText(text = body)
        Spacer(Modifier.height(Space.sm))
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when (loadState) {
                AppLoadState.Loading -> item {
                    StateMessage(text = stringResource(R.string.common_loading_apps))
                }

                AppLoadState.Failed -> item {
                    StateMessage(
                        text = stringResource(R.string.common_load_failed_apps),
                        actionLabel = stringResource(R.string.common_retry),
                        onAction = onRetryLoadApps,
                    )
                }

                is AppLoadState.Loaded -> {
                    if (apps.isEmpty()) {
                        item {
                            StateMessage(text = stringResource(R.string.drawer_empty))
                        }
                    }
                    items(apps, key = { it.identityKey() }) { entry ->
                        val active = entry.identityKey() in selectedKeys
                        TextRow(
                            label = AppListLogic.displayLabel(entry, customLabels),
                            labelStyle = MaterialTheme.typography.headlineSmall,
                            statusText = stringResource(
                                if (active) R.string.status_active else R.string.status_inactive,
                            ),
                            statusActive = active,
                            onClick = { onToggle(entry) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LimitsStep(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    onUsageClick: () -> Unit,
    onOverlayClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        SectionTitle(text = stringResource(R.string.onboarding_limits_title))
        Spacer(Modifier.height(Space.sm))
        NoteText(text = stringResource(R.string.onboarding_limits_body))
        Spacer(Modifier.height(Space.md))
        TextRow(
            label = stringResource(R.string.settings_usage_permission),
            labelStyle = MaterialTheme.typography.bodyLarge,
            statusText = stringResource(
                if (usageGranted) R.string.status_active else R.string.status_inactive,
            ),
            statusActive = usageGranted,
            onClick = onUsageClick,
            labelMaxLines = 2,
        )
        TextRow(
            label = stringResource(R.string.settings_overlay_permission),
            labelStyle = MaterialTheme.typography.bodyLarge,
            statusText = stringResource(
                if (overlayGranted) R.string.status_active else R.string.status_inactive,
            ),
            statusActive = overlayGranted,
            onClick = onOverlayClick,
            labelMaxLines = 2,
        )
        TextRow(
            label = stringResource(R.string.settings_notifications_permission),
            labelStyle = MaterialTheme.typography.bodyLarge,
            statusText = stringResource(
                if (notificationsGranted) R.string.status_active else R.string.status_inactive,
            ),
            statusActive = notificationsGranted,
            onClick = onNotificationsClick,
            labelMaxLines = 2,
        )
    }
}

private fun previewEntry(label: String) = AppEntry(
    label = label,
    packageName = "com.example.${label.lowercase().filter { it.isLetterOrDigit() }}",
    className = "com.example.MainActivity",
    profileKey = "personal",
)

private val PreviewApps = listOf(
    previewEntry("WhatsApp"),
    previewEntry("Instagram"),
    previewEntry("Kamera"),
    previewEntry("Catatan"),
    previewEntry("Peta"),
    previewEntry("Chrome"),
)

private val PreviewCustomLabels = mapOf(
    PreviewApps[2].identityKey() to "Kamera depan",
)

@Composable
private fun OnboardingPreviewContent(
    step: Int,
    isDefaultLauncher: Boolean = false,
    favoriteKeys: List<String> = emptyList(),
    disturbingKeys: Set<String> = emptySet(),
) {
    OnboardingContent(
        step = step,
        apps = PreviewApps,
        customLabels = PreviewCustomLabels,
        isDefaultLauncher = isDefaultLauncher,
        usageGranted = true,
        overlayGranted = false,
        notificationsGranted = true,
        favoriteKeys = favoriteKeys,
        disturbingKeys = disturbingKeys,
        onDefaultClick = {},
        onUsageClick = {},
        onOverlayClick = {},
        onNotificationsClick = {},
        onToggleFavorite = {},
        onToggleDisturbing = {},
        onBack = {},
        onNext = {},
        onFinish = {},
        loadState = AppLoadState.Loaded(PreviewApps),
        onRetryLoadApps = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreviewLightDefault() {
    XypiTheme(darkTheme = false) {
        OnboardingPreviewContent(step = 0)
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreviewDarkDefault() {
    XypiTheme(darkTheme = true) {
        OnboardingPreviewContent(step = 0)
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreviewDarkFavorites() {
    XypiTheme(darkTheme = true) {
        OnboardingPreviewContent(
            step = 1,
            favoriteKeys = listOf(PreviewApps[0].identityKey(), PreviewApps[1].identityKey()),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreviewLightDisturbing() {
    XypiTheme(darkTheme = false) {
        OnboardingPreviewContent(
            step = 2,
            disturbingKeys = setOf(PreviewApps[1].identityKey()),
        )
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun OnboardingPreviewLargeFontLimits() {
    XypiTheme(darkTheme = false) {
        OnboardingPreviewContent(step = 3)
    }
}
