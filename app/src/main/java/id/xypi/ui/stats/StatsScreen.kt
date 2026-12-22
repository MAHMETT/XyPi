package id.xypi.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.xypi.R
import id.xypi.data.AppUsageSummary
import id.xypi.data.DayTotal
import id.xypi.data.UsageRange
import id.xypi.data.UsageStatsLogic
import id.xypi.data.UsageStatsSummary
import id.xypi.ui.theme.XypiTheme
import java.time.LocalDate

private data class StatsSegment(
    val label: String,
    val seconds: Long,
    val color: Color,
)

private fun segmentAlpha(rank: Int): Float = when (rank) {
    1 -> 0.75f
    2 -> 0.55f
    3 -> 0.4f
    4 -> 0.3f
    else -> 0.25f
}

@Composable
fun StatsScreen(
    hasUsagePermission: Boolean,
    loading: Boolean,
    summary: UsageStatsSummary?,
    range: UsageRange,
    disturbingPercent: Int,
    onRangeSelected: (UsageRange) -> Unit,
    onUsagePermissionClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, top = 32.dp, end = 32.dp, bottom = 32.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.limit_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(16.dp))

        when {
            !hasUsagePermission -> {
                Text(
                    text = stringResource(R.string.stats_no_permission_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = onUsagePermissionClick,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.stats_open_usage_settings),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            loading -> {
                Text(
                    text = stringResource(R.string.stats_loading),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            summary == null -> {
                Text(
                    text = stringResource(R.string.stats_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            else -> {
                StatsContent(
                    summary = summary,
                    range = range,
                    disturbingPercent = disturbingPercent,
                    onRangeSelected = onRangeSelected,
                )
            }
        }
    }
}

@Composable
private fun StatsContent(
    summary: UsageStatsSummary,
    range: UsageRange,
    disturbingPercent: Int,
    onRangeSelected: (UsageRange) -> Unit,
) {
    val onBackground = MaterialTheme.colorScheme.onBackground
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    fun segmentColor(rank: Int): Color =
        if (rank == 0) onBackground else onSurfaceVariant.copy(alpha = segmentAlpha(rank))

    RangeSelector(
        range = range,
        onRangeSelected = onRangeSelected,
    )
    Spacer(Modifier.height(24.dp))

    Text(
        text = stringResource(R.string.stats_total_label),
        style = MaterialTheme.typography.bodyLarge,
        color = onSurfaceVariant,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = UsageStatsLogic.formatDuration(summary.totalSeconds),
        style = MaterialTheme.typography.titleLarge,
        color = onBackground,
    )
    Spacer(Modifier.height(24.dp))

    Text(
        text = stringResource(R.string.stats_trend_title),
        style = MaterialTheme.typography.titleLarge,
        color = onBackground,
    )
    Spacer(Modifier.height(16.dp))
    val maxDay = summary.dailyTotalsLast7.maxOfOrNull { it.totalSeconds } ?: 0L
    val lastDayIndex = summary.dailyTotalsLast7.lastIndex
    Row(modifier = Modifier.fillMaxWidth()) {
        summary.dailyTotalsLast7.forEachIndexed { index, day ->
            val fraction = if (maxDay > 0L) day.totalSeconds.toFloat() / maxDay else 0f
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(120.dp * fraction)
                            .background(
                                if (index == lastDayIndex) onBackground else onSurfaceVariant,
                            ),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = day.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceVariant,
                )
            }
        }
    }
    Spacer(Modifier.height(24.dp))

    Text(
        text = stringResource(R.string.stats_top_apps_title),
        style = MaterialTheme.typography.titleLarge,
        color = onBackground,
    )
    Spacer(Modifier.height(16.dp))
    val othersLabel = stringResource(R.string.stats_others)
    val segments = buildList {
        summary.topApps.forEachIndexed { index, app ->
            add(StatsSegment(app.label, app.totalSeconds, segmentColor(index)))
        }
        if (summary.othersSeconds > 0L) {
            add(
                StatsSegment(
                    label = othersLabel,
                    seconds = summary.othersSeconds,
                    color = segmentColor(summary.topApps.size),
                ),
            )
        }
    }
    if (segments.isNotEmpty()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UsageDonut(
                segments = segments,
                modifier = Modifier.size(140.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                segments.forEach { segment ->
                    AppUsageRow(segment = segment)
                }
            }
        }
    }
    Spacer(Modifier.height(24.dp))

    Text(
        text = stringResource(R.string.stats_disturbing_title),
        style = MaterialTheme.typography.titleLarge,
        color = onBackground,
    )
    Spacer(Modifier.height(16.dp))
    val otherSeconds = (summary.totalSeconds - summary.disturbingSeconds).coerceAtLeast(0L)
    DisturbingGauge(
        percent = disturbingPercent,
        modifier = Modifier,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        StatsLegend(
            color = onBackground,
            label = stringResource(R.string.stats_disturbing_label),
            seconds = summary.disturbingSeconds,
            modifier = Modifier.weight(1f),
        )
        StatsLegend(
            color = onSurfaceVariant,
            label = stringResource(R.string.stats_other_label),
            seconds = otherSeconds,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun rangeLabelRes(range: UsageRange): Int = when (range) {
    UsageRange.Last1Hour -> R.string.stats_range_last_1h
    UsageRange.Last3Hours -> R.string.stats_range_last_3h
    UsageRange.Last12Hours -> R.string.stats_range_last_12h
    UsageRange.Last24Hours -> R.string.stats_range_last_24h
    UsageRange.Yesterday -> R.string.stats_range_yesterday
    UsageRange.Last7Days -> R.string.stats_range_week
    UsageRange.Last30Days -> R.string.stats_range_month
}

@Composable
private fun RangeSelector(
    range: UsageRange,
    onRangeSelected: (UsageRange) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val onBackground = MaterialTheme.colorScheme.onBackground
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(role = Role.Button) { expanded = true }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.stats_range_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = onSurfaceVariant,
                )
                Text(
                    text = stringResource(rangeLabelRes(range)),
                    style = MaterialTheme.typography.titleLarge,
                    color = onBackground,
                )
            }
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = onBackground,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            UsageRange.entries.forEach { option ->
                val selected = option == range
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(rangeLabelRes(option)),
                            style = MaterialTheme.typography.bodyLarge,
                            color = onBackground,
                        )
                    },
                    trailingIcon = if (selected) {
                        {
                            Text(
                                text = stringResource(R.string.status_active),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = onBackground,
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onRangeSelected(option)
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
            }
        }
    }
}

@Composable
private fun UsageDonut(
    segments: List<StatsSegment>,
    modifier: Modifier = Modifier,
) {
    val total = segments.sumOf { it.seconds }
    Canvas(modifier = modifier) {
        if (total <= 0L) return@Canvas
        val strokeWidth = 16.dp.toPx()
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        var startAngle = -90f
        segments.forEach { segment ->
            val sweep = 360f * (segment.seconds.toFloat() / total)
            if (sweep > 0f) {
                drawArc(
                    color = segment.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth),
                )
            }
            startAngle += sweep
        }
    }
}

@Composable
private fun AppUsageRow(segment: StatsSegment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(segment.color),
        )
        Text(
            text = segment.label,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = UsageStatsLogic.formatDuration(segment.seconds),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun DisturbingGauge(
    percent: Int,
    modifier: Modifier = Modifier,
) {
    val clamped = percent.coerceIn(0, 100)
    val onBackground = MaterialTheme.colorScheme.onBackground
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = modifier
            .width(180.dp)
            .height(100.dp),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.width - strokeWidth)
            drawArc(
                color = onSurfaceVariant,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            if (clamped > 0) {
                drawArc(
                    color = onBackground,
                    startAngle = 180f,
                    sweepAngle = 180f * clamped / 100f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth),
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.headlineSmall,
                color = onBackground,
            )
            Text(
                text = stringResource(R.string.stats_disturbing_label),
                style = MaterialTheme.typography.bodyMedium,
                color = onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatsLegend(
    color: Color,
    label: String,
    seconds: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = UsageStatsLogic.formatDuration(seconds),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

private val PreviewSummary = UsageStatsSummary(
    totalSeconds = 15120,
    topApps = listOf(
        AppUsageSummary("com.instagram.android", "Instagram", 5400),
        AppUsageSummary("com.whatsapp", "WhatsApp", 3600),
        AppUsageSummary("com.android.chrome", "Chrome", 2400),
        AppUsageSummary("com.google.android.youtube", "YouTube", 1800),
        AppUsageSummary("com.spotify.music", "Spotify", 900),
    ),
    othersSeconds = 1020,
    disturbingSeconds = 5400,
    dailyTotalsLast7 = listOf(
        DayTotal(LocalDate.of(2026, 12, 16), 3600),
        DayTotal(LocalDate.of(2026, 12, 17), 5400),
        DayTotal(LocalDate.of(2026, 12, 18), 2700),
        DayTotal(LocalDate.of(2026, 12, 19), 7200),
        DayTotal(LocalDate.of(2026, 12, 20), 1800),
        DayTotal(LocalDate.of(2026, 12, 21), 6300),
        DayTotal(LocalDate.of(2026, 12, 22), 4500),
    ),
)

@Composable
private fun StatsPreviewContent(
    darkTheme: Boolean,
    hasUsagePermission: Boolean = true,
) {
    XypiTheme(darkTheme = darkTheme) {
        StatsScreen(
            hasUsagePermission = hasUsagePermission,
            loading = false,
            summary = if (hasUsagePermission) PreviewSummary else null,
            range = UsageRange.Last24Hours,
            disturbingPercent = if (hasUsagePermission) {
                UsageStatsLogic.disturbingPercent(
                    PreviewSummary.disturbingSeconds,
                    PreviewSummary.totalSeconds,
                )
            } else {
                0
            },
            onRangeSelected = {},
            onUsagePermissionClick = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun StatsPreviewLight() {
    StatsPreviewContent(darkTheme = false)
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun StatsPreviewDark() {
    StatsPreviewContent(darkTheme = true)
}

@Preview(showBackground = true, heightDp = 1400, fontScale = 2f)
@Composable
private fun StatsPreviewLargeFont() {
    StatsPreviewContent(darkTheme = false)
}

@Preview(showBackground = true)
@Composable
private fun StatsPreviewNoPermission() {
    StatsPreviewContent(darkTheme = false, hasUsagePermission = false)
}
