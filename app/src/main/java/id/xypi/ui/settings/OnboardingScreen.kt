package id.xypi.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppLoadState
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.UserAppSettingsLogic
import id.xypi.ui.components.CheckRow
import id.xypi.ui.components.GroupedCard
import id.xypi.ui.components.NoteText
import id.xypi.ui.components.PageHeader
import id.xypi.ui.components.PartialAppsBanner
import id.xypi.ui.components.PrimaryAction
import id.xypi.ui.components.SectionFooter
import id.xypi.ui.components.SectionHeader
import id.xypi.ui.components.StateMessage
import id.xypi.ui.components.TextAction
import id.xypi.ui.components.ValueRow
import id.xypi.ui.components.XypiScaffold
import id.xypi.ui.components.groupedRowShape
import id.xypi.ui.components.previewEntry
import id.xypi.ui.theme.Error
import id.xypi.ui.theme.Ink
import id.xypi.ui.theme.Link
import id.xypi.ui.theme.Separator
import id.xypi.ui.theme.Sizes
import id.xypi.ui.theme.Space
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
    accessibilityGranted: Boolean,
    onRequestDefaultLauncher: () -> Unit,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onNotificationsPermissionClick: () -> Unit,
    onAccessibilityPermissionClick: () -> Unit,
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
        accessibilityGranted = accessibilityGranted,
        favoriteKeys = favoriteKeys,
        disturbingKeys = disturbingKeys,
        favoritesLimitReached = favoriteLimitReached,
        onDefaultClick = onRequestDefaultLauncher,
        onUsageClick = onUsagePermissionClick,
        onOverlayClick = onOverlayPermissionClick,
        onNotificationsClick = onNotificationsPermissionClick,
        onAccessibilityClick = onAccessibilityPermissionClick,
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
    accessibilityGranted: Boolean,
    favoriteKeys: List<String>,
    disturbingKeys: Set<String>,
    onDefaultClick: () -> Unit,
    onUsageClick: () -> Unit,
    onOverlayClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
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
    val stepTitleRes = when (step) {
        0 -> R.string.onboarding_default_title
        1 -> R.string.onboarding_favorites_title
        2 -> R.string.onboarding_disturbing_title
        else -> R.string.onboarding_limits_title
    }

    XypiScaffold(
        modifier = modifier,
        bottomMargin = Space.sm,
        scrollable = false,
    ) {
        PageHeader(
            title = stringResource(stepTitleRes),
            onBack = if (step > 0) onBack else null,
        )
        Spacer(Modifier.height(Space.xs))
        OnboardingProgress(step = step)
        Spacer(Modifier.height(Space.md))
        when (step) {
            0 -> DefaultStep(
                isDefaultLauncher = isDefaultLauncher,
                modifier = Modifier.weight(1f),
            )
            1 -> AppToggleStep(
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
                accessibilityGranted = accessibilityGranted,
                onUsageClick = onUsageClick,
                onOverlayClick = onOverlayClick,
                onNotificationsClick = onNotificationsClick,
                onAccessibilityClick = onAccessibilityClick,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(Space.sm))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Sizes.stroke)
                .background(Separator),
        )
        Spacer(Modifier.height(Space.sm))
        if (step == 1 || step == 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextAction(label = stringResource(R.string.onboarding_skip), onClick = onNext)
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
                .background(Separator),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (step + 1) / TOTAL_STEPS.toFloat())
                    .height(2.dp)
                    .background(Link),
            )
        }
    }
}

@Composable
private fun StepIntro(
    body: String,
) {
    Text(
        text = body,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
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
        StepIntro(
            body = stringResource(R.string.onboarding_default_body),
        )
        Spacer(Modifier.height(Space.md))
        if (isDefaultLauncher) {
            GroupedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = Sizes.touch)
                        .padding(horizontal = Sizes.pageMargin, vertical = Space.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Link,
                        modifier = Modifier.size(Sizes.icon),
                    )
                    Spacer(Modifier.width(Space.xs))
                    Text(
                        text = stringResource(R.string.onboarding_default_done),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ink,
                    )
                }
            }
        } else {
            NoteText(text = stringResource(R.string.onboarding_default_required_hint))
        }
    }
}

@Composable
private fun AppToggleStep(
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
        StepIntro(body = body)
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
                    if (loadState.partialFailure) {
                        item {
                            PartialAppsBanner(onRetry = onRetryLoadApps)
                        }
                    }
                    if (apps.isEmpty()) {
                        item {
                            StateMessage(text = stringResource(R.string.drawer_empty))
                        }
                    } else {
                        item(key = "all-header") {
                            SectionHeader(
                                text = stringResource(R.string.onboarding_all_apps_title),
                                modifier = Modifier.padding(bottom = Space.xs),
                            )
                        }
                        itemsIndexed(
                            items = apps,
                            key = { _, entry -> "all-" + entry.identityKey() },
                            contentType = { _, _ -> "app" },
                        ) { index, entry ->
                            val entryKey = entry.identityKey()
                            val active = entryKey in selectedKeys
                            OnboardingAppRow(
                                entry = entry,
                                label = AppListLogic.displayLabel(entry, customLabels),
                                selected = active,
                                shape = groupedRowShape(index, apps.size),
                                showDivider = index != apps.lastIndex,
                                onToggle = onToggle,
                            )
                        }
                    }
                }
            }
            item(key = "footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Space.xs),
                ) {
                    SectionFooter(text = counterText)
                    if (alertText != null) {
                        Spacer(Modifier.height(Space.xs))
                        Text(
                            text = alertText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingAppRow(
    entry: AppEntry,
    label: String,
    selected: Boolean,
    shape: Shape,
    showDivider: Boolean,
    onToggle: (AppEntry) -> Unit,
) {
    val latest by rememberUpdatedState(onToggle)
    val stableOnToggle = remember(entry) { { latest(entry) } }
    CheckRow(
        label = label,
        selected = selected,
        onClick = stableOnToggle,
        role = Role.Checkbox,
        labelMaxLines = 1,
        shape = shape,
        containerColor = MaterialTheme.colorScheme.surface,
        showDivider = showDivider,
    )
}

@Composable
private fun LimitsStep(
    usageGranted: Boolean,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    accessibilityGranted: Boolean,
    onUsageClick: () -> Unit,
    onOverlayClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val missingCount = listOf(
        usageGranted,
        overlayGranted,
        notificationsGranted,
        accessibilityGranted,
    ).count { !it }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        StepIntro(
            body = stringResource(R.string.onboarding_limits_body),
        )
        Spacer(Modifier.height(Space.md))
        GroupedCard {
            ValueRow(
                label = stringResource(R.string.settings_usage_permission),
                value = permissionStatus(usageGranted),
                onClick = onUsageClick,
                showDivider = true,
            )
            ValueRow(
                label = stringResource(R.string.settings_overlay_permission),
                value = permissionStatus(overlayGranted),
                onClick = onOverlayClick,
                showDivider = true,
            )
            ValueRow(
                label = stringResource(R.string.settings_notifications_permission),
                value = permissionStatus(notificationsGranted),
                onClick = onNotificationsClick,
                showDivider = true,
            )
            ValueRow(
                label = stringResource(R.string.settings_permission_accessibility),
                value = permissionStatus(accessibilityGranted),
                onClick = onAccessibilityClick,
            )
        }
        Spacer(Modifier.height(Space.md))
        Text(
            text = if (missingCount > 0) {
                stringResource(R.string.onboarding_limits_incomplete, missingCount)
            } else {
                stringResource(R.string.onboarding_limits_complete)
            },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (missingCount > 0) Error else MaterialTheme.colorScheme.onBackground,
        )
    }
}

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
        accessibilityGranted = false,
        favoriteKeys = favoriteKeys,
        disturbingKeys = disturbingKeys,
        favoritesLimitReached = favoritesLimitReached,
        onDefaultClick = {},
        onUsageClick = {},
        onOverlayClick = {},
        onNotificationsClick = {},
        onAccessibilityClick = {},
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
private fun OnboardingPreviewDarkDefault() {
    XypiTheme {
        OnboardingPreviewContent(step = 0)
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun OnboardingPreviewLargeFontDefault() {
    XypiTheme {
        OnboardingPreviewContent(step = 0)
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreviewDarkDefaultDone() {
    XypiTheme {
        OnboardingPreviewContent(step = 0, isDefaultLauncher = true)
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreviewDarkFavorites() {
    XypiTheme {
        OnboardingPreviewContent(
            step = 1,
            favoriteKeys = listOf(PreviewApps[0].identityKey(), PreviewApps[1].identityKey()),
        )
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun OnboardingPreviewLargeFontFavorites() {
    XypiTheme {
        OnboardingPreviewContent(
            step = 1,
            favoriteKeys = listOf(PreviewApps[0].identityKey(), PreviewApps[1].identityKey()),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreviewDarkDisturbing() {
    XypiTheme {
        OnboardingPreviewContent(
            step = 2,
            disturbingKeys = setOf(PreviewApps[1].identityKey()),
        )
    }
}

@Preview(showBackground = true, fontScale = 2f)
@Composable
private fun OnboardingPreviewLargeFontLimits() {
    XypiTheme {
        OnboardingPreviewContent(step = 3)
    }
}
