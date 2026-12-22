package id.xypi.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.UserAppSettingsLogic
import id.xypi.ui.components.NoteText
import id.xypi.ui.components.PrimaryAction
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.TextAction
import id.xypi.ui.components.TextRow
import id.xypi.ui.components.XypiMark
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.XypiWordmark
import id.xypi.ui.theme.Space
import id.xypi.ui.theme.XypiShapes
import id.xypi.ui.theme.XypiTheme

private const val LAST_STEP = 3
private const val TOTAL_STEPS = LAST_STEP + 1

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
    var favoriteLimitReached by remember { mutableStateOf(false) }

    BackHandler(enabled = step > 0) { step -= 1 }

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
        favoritesLimitReached = favoriteLimitReached,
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
            if (updated != null) {
                favoriteKeys = updated
                favoriteLimitReached = false
            } else {
                favoriteLimitReached = true
            }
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
    favoritesLimitReached: Boolean = false,
) {
    val sortedApps = remember(apps) { AppListLogic.sortedApps(apps) }

    XypiScaffold(
        modifier = modifier,
        topMargin = Space.lg,
        bottomMargin = Space.sm,
        scrollable = false,
    ) {
        OnboardingProgress(step = step)
        Spacer(Modifier.height(Space.md))
        when (step) {
            0 -> DefaultStep(
                isDefaultLauncher = isDefaultLauncher,
                modifier = Modifier.weight(1f),
            )
            1 -> AppToggleStep(
                title = stringResource(R.string.onboarding_favorites_title),
                body = stringResource(R.string.onboarding_favorites_body),
                counterText = stringResource(R.string.onboarding_favorites_count, favoriteKeys.size),
                alertText = if (favoritesLimitReached) {
                    stringResource(R.string.onboarding_favorites_limit_reached)
                } else {
                    null
                },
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
                counterText = stringResource(
                    R.string.onboarding_selected_count,
                    disturbingKeys.size,
                ),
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline),
        )
        Spacer(Modifier.height(Space.sm))
        if (step > 0) {
            Row(modifier = Modifier.fillMaxWidth()) {
                TextAction(label = stringResource(R.string.onboarding_back), onClick = onBack)
                Spacer(Modifier.weight(1f))
                if (step == 1 || step == 2) {
                    TextAction(label = stringResource(R.string.onboarding_skip), onClick = onNext)
                }
            }
            Spacer(Modifier.height(Space.sm))
        }
        if (step == 0 && !isDefaultLauncher) {
            PrimaryAction(
                label = stringResource(R.string.onboarding_default_button),
                onClick = onDefaultClick,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            PrimaryAction(
                label = stringResource(
                    if (step == LAST_STEP) {
                        R.string.onboarding_finish
                    } else {
                        R.string.onboarding_next
                    },
                ),
                onClick = if (step == LAST_STEP) onFinish else onNext,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun OnboardingProgress(step: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.onboarding_step_label, step + 1, TOTAL_STEPS),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Space.xs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.outline),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (step + 1) / TOTAL_STEPS.toFloat())
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.inverseSurface),
            )
        }
    }
}

@Composable
private fun StepHeader(
    title: String,
    body: String,
    counterText: String? = null,
    alertText: String? = null,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(Space.sm))
    Text(
        text = body,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    if (alertText != null) {
        Spacer(Modifier.height(Space.xs))
        Text(
            text = alertText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    } else if (counterText != null) {
        Spacer(Modifier.height(Space.xs))
        Text(
            text = counterText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun DefaultStep(
    isDefaultLauncher: Boolean,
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
        StepHeader(
            title = stringResource(R.string.onboarding_default_title),
            body = stringResource(R.string.onboarding_default_body),
        )
        Spacer(Modifier.height(Space.md))
        if (isDefaultLauncher) {
            Box(
                modifier = Modifier.background(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shape = XypiShapes.pill,
                ),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_default_done),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    modifier = Modifier.padding(horizontal = Space.sm, vertical = Space.xs),
                )
            }
        } else {
            NoteText(text = stringResource(R.string.onboarding_default_required_hint))
        }
    }
}

@Composable
private fun AppToggleStep(
    title: String,
    body: String,
    counterText: String,
    apps: List<AppEntry>,
    customLabels: Map<String, String>,
    selectedKeys: Set<String>,
    onToggle: (AppEntry) -> Unit,
    loadState: AppLoadState,
    onRetryLoadApps: () -> Unit,
    modifier: Modifier = Modifier,
    alertText: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StepHeader(
            title = title,
            body = body,
            counterText = counterText,
            alertText = alertText,
        )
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
                    val selectedApps = apps.filter { it.identityKey() in selectedKeys }
                    if (selectedApps.isNotEmpty()) {
                        item(key = "selected-header") {
                            AppListSectionLabel(stringResource(R.string.onboarding_selected_title))
                        }
                        items(selectedApps, key = { "selected-" + it.identityKey() }) { entry ->
                            TextRow(
                                label = AppListLogic.displayLabel(entry, customLabels),
                                labelStyle = MaterialTheme.typography.headlineSmall,
                                onClick = { onToggle(entry) },
                                statusText = stringResource(R.string.onboarding_status_selected),
                                selected = true,
                            )
                        }
                        item(key = "all-header") {
                            AppListSectionLabel(stringResource(R.string.onboarding_all_apps_title))
                        }
                    }
                    items(apps, key = { "all-" + it.identityKey() }) { entry ->
                        val active = entry.identityKey() in selectedKeys
                        TextRow(
                            label = AppListLogic.displayLabel(entry, customLabels),
                            labelStyle = MaterialTheme.typography.headlineSmall,
                            onClick = { onToggle(entry) },
                            statusText = if (active) {
                                stringResource(R.string.onboarding_status_selected)
                            } else {
                                null
                            },
                            selected = active,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppListSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = Space.xs),
    )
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
    val missingCount = listOf(usageGranted, overlayGranted, notificationsGranted).count { !it }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        StepHeader(
            title = stringResource(R.string.onboarding_limits_title),
            body = stringResource(R.string.onboarding_limits_body),
        )
        Spacer(Modifier.height(Space.md))
        TextRow(
            label = stringResource(R.string.settings_usage_permission),
            labelStyle = MaterialTheme.typography.bodyLarge,
            caption = stringResource(R.string.onboarding_permission_usage_caption),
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
            caption = stringResource(R.string.onboarding_permission_overlay_caption),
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
            caption = stringResource(R.string.onboarding_permission_notifications_caption),
            statusText = stringResource(
                if (notificationsGranted) R.string.status_active else R.string.status_inactive,
            ),
            statusActive = notificationsGranted,
            onClick = onNotificationsClick,
            labelMaxLines = 2,
        )
        Spacer(Modifier.height(Space.md))
        Text(
            text = if (missingCount > 0) {
                stringResource(R.string.onboarding_limits_incomplete, missingCount)
            } else {
                stringResource(R.string.onboarding_limits_complete)
            },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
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
    favoritesLimitReached: Boolean = false,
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
        favoritesLimitReached = favoritesLimitReached,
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
private fun OnboardingPreviewLightDefaultDone() {
    XypiTheme(darkTheme = false) {
        OnboardingPreviewContent(step = 0, isDefaultLauncher = true)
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

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun OnboardingPreviewLargeFontFavorites() {
    XypiTheme(darkTheme = false) {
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
