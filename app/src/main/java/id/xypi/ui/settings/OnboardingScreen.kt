package id.xypi.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppEntry
import id.xypi.data.AppListLogic
import id.xypi.data.AppPreferencesRepository
import id.xypi.data.UserAppSettingsLogic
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
    modifier: Modifier = Modifier,
) {
    val sortedApps = remember(apps) { AppListLogic.sortedApps(apps) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 32.dp, top = 64.dp, end = 32.dp, bottom = 16.dp),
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
                modifier = Modifier.weight(1f),
            )
            2 -> AppToggleStep(
                title = stringResource(R.string.onboarding_disturbing_title),
                body = stringResource(R.string.onboarding_disturbing_body),
                apps = sortedApps,
                customLabels = customLabels,
                selectedKeys = disturbingKeys,
                onToggle = onToggleDisturbing,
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
        Spacer(Modifier.height(16.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            if (step > 0) {
                NavButton(text = stringResource(R.string.onboarding_back), onClick = onBack)
            }
            if (step < LAST_STEP) {
                NavButton(text = stringResource(R.string.onboarding_skip), onClick = onNext)
                NavButton(text = stringResource(R.string.onboarding_next), onClick = onNext)
            } else {
                NavButton(text = stringResource(R.string.onboarding_finish), onClick = onFinish)
            }
        }
    }
}

@Composable
private fun StepHeader(title: String, body: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(16.dp))
    Text(
        text = body,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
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
        StepHeader(
            title = stringResource(R.string.onboarding_default_title),
            body = stringResource(R.string.onboarding_default_body),
        )
        Spacer(Modifier.height(32.dp))
        TextButton(
            onClick = onRequestDefaultLauncher,
            enabled = !isDefaultLauncher,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onBackground,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = stringResource(
                    if (isDefaultLauncher) {
                        R.string.onboarding_default_done
                    } else {
                        R.string.onboarding_default_button
                    },
                ),
                style = MaterialTheme.typography.titleLarge,
            )
        }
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
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StepHeader(title = title, body = body)
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (apps.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.drawer_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(apps, key = { it.identityKey() }) { entry ->
                ToggleRow(
                    label = AppListLogic.displayLabel(entry, customLabels),
                    active = entry.identityKey() in selectedKeys,
                    labelStyle = MaterialTheme.typography.headlineSmall,
                    onClick = { onToggle(entry) },
                )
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
        StepHeader(
            title = stringResource(R.string.onboarding_limits_title),
            body = stringResource(R.string.onboarding_limits_body),
        )
        Spacer(Modifier.height(24.dp))
        ToggleRow(
            label = stringResource(R.string.settings_usage_permission),
            active = usageGranted,
            onClick = onUsageClick,
        )
        ToggleRow(
            label = stringResource(R.string.settings_overlay_permission),
            active = overlayGranted,
            onClick = onOverlayClick,
        )
        ToggleRow(
            label = stringResource(R.string.settings_notifications_permission),
            active = notificationsGranted,
            onClick = onNotificationsClick,
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelStyle: TextStyle = MaterialTheme.typography.bodyLarge,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .background(if (pressed) MaterialTheme.colorScheme.outline else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = label,
            style = labelStyle,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(if (active) R.string.status_active else R.string.status_inactive),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (active) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
        )
    }
}

@Composable
private fun NavButton(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.onBackground,
        ),
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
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
