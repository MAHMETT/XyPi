package id.xypi.data

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.round
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppUsageSummary(
    val packageName: String,
    val label: String,
    val totalSeconds: Long,
)

data class DayTotal(
    val date: LocalDate,
    val totalSeconds: Long,
)

data class UsageStatsSummary(
    val totalSeconds: Long,
    val topApps: List<AppUsageSummary>,
    val othersSeconds: Long,
    val disturbingSeconds: Long,
    val dailyTotalsLast7: List<DayTotal>,
)

data class PackageSeconds(
    val packageName: String,
    val totalSeconds: Long,
)

data class UsageEventSample(
    val packageName: String,
    val eventType: Int,
    val atMillis: Long,
)

enum class UsageRange {
    Last1Hour,
    Last3Hours,
    Last12Hours,
    Last24Hours,
    Yesterday,
    Last7Days,
    Last30Days,
}

object UsageStatsLogic {
    const val EVENT_RESUMED = 1 // UsageEvents.Event.ACTIVITY_RESUMED
    const val EVENT_PAUSED_OR_STOPPED = 2 // UsageEvents.Event.ACTIVITY_PAUSED (ACTIVITY_STOPPED=23 dipetakan di query)

    fun formatDuration(totalSeconds: Long): String {
        val seconds = totalSeconds.coerceAtLeast(0)
        if (seconds < 3600) return "${seconds / 60} menit"
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        return if (minutes == 0L) "$hours jam" else "$hours jam $minutes menit"
    }

    fun disturbingPercent(disturbingSeconds: Long, totalSeconds: Long): Int {
        if (totalSeconds <= 0) return 0
        return round(disturbingSeconds * 100.0 / totalSeconds).toInt().coerceIn(0, 100)
    }

    fun topApps(entries: List<PackageSeconds>, topLimit: Int = 5): Pair<List<PackageSeconds>, Long> {
        val sorted = entries
            .filter { it.totalSeconds > 0 }
            .sortedWith(
                compareByDescending<PackageSeconds> { it.totalSeconds }
                    .thenBy { it.packageName },
            )
        val top = sorted.take(topLimit.coerceAtLeast(0))
        val total = entries.sumOf { it.totalSeconds }
        val topSum = top.sumOf { it.totalSeconds }
        return top to (total - topSum).coerceAtLeast(0)
    }

    fun disturbingSeconds(entries: List<PackageSeconds>, disturbingPackages: Set<String>): Long {
        val targets = disturbingPackages.map { it.substringBefore('/') }.toSet()
        return entries.filter { it.packageName in targets }.sumOf { it.totalSeconds }
    }

    fun fillDailyTotals(
        entries: List<DayTotal>,
        endInclusive: LocalDate,
        days: Int = 7,
    ): List<DayTotal> {
        val count = days.coerceAtLeast(0)
        val byDate = entries.groupBy { it.date }.mapValues { (_, list) -> list.sumOf { it.totalSeconds } }
        val start = endInclusive.minusDays((count - 1).toLong())
        return (0 until count).map { offset ->
            val date = start.plusDays(offset.toLong())
            DayTotal(date, byDate[date] ?: 0L)
        }
    }

    fun foregroundSeconds(
        events: List<UsageEventSample>,
        startMs: Long,
        endMs: Long,
    ): Map<String, Long> {
        if (endMs <= startMs) return emptyMap()
        val seconds = mutableMapOf<String, Long>()
        var activePackage: String? = null
        var sessionStart = 0L

        fun closeSession(atMillis: Long) {
            val pkg = activePackage ?: return
            val from = maxOf(sessionStart, startMs)
            val to = minOf(atMillis, endMs)
            if (to > from) {
                val credit = (to - from) / 1000L
                if (credit > 0) seconds[pkg] = (seconds[pkg] ?: 0L) + credit
            }
            activePackage = null
        }

        for (event in events.sortedBy { it.atMillis }) {
            if (event.atMillis < startMs) {
                when (event.eventType) {
                    EVENT_RESUMED -> {
                        activePackage = event.packageName
                        sessionStart = event.atMillis
                    }
                    EVENT_PAUSED_OR_STOPPED -> {
                        if (activePackage == event.packageName) activePackage = null
                    }
                }
                continue
            }
            if (event.atMillis > endMs) continue
            when (event.eventType) {
                EVENT_RESUMED -> {
                    closeSession(event.atMillis)
                    activePackage = event.packageName
                    sessionStart = event.atMillis
                }
                EVENT_PAUSED_OR_STOPPED -> {
                    if (activePackage == event.packageName) closeSession(event.atMillis)
                }
            }
        }
        closeSession(endMs)
        return seconds.filterValues { it > 0 }
    }

    fun rangeStartMillis(range: UsageRange, nowMs: Long, zone: ZoneId): Long {
        val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        return when (range) {
            UsageRange.Last1Hour -> nowMs - 1 * 3600_000L
            UsageRange.Last3Hours -> nowMs - 3 * 3600_000L
            UsageRange.Last12Hours -> nowMs - 12 * 3600_000L
            UsageRange.Last24Hours -> nowMs - 24 * 3600_000L
            UsageRange.Yesterday -> startOfDayMillis(today.minusDays(1), zone)
            UsageRange.Last7Days -> startOfDayMillis(today.minusDays(6), zone)
            UsageRange.Last30Days -> startOfDayMillis(today.minusDays(29), zone)
        }
    }

    fun rangeEndMillis(range: UsageRange, nowMs: Long, zone: ZoneId): Long {
        val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        return when (range) {
            UsageRange.Last1Hour,
            UsageRange.Last3Hours,
            UsageRange.Last12Hours,
            UsageRange.Last24Hours,
            UsageRange.Last7Days,
            UsageRange.Last30Days,
            -> nowMs
            UsageRange.Yesterday -> startOfDayMillis(today, zone)
        }
    }

    private fun startOfDayMillis(date: LocalDate, zone: ZoneId): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()
}

class UsageStatsRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager
    private val usageStatsManager = appContext.getSystemService(UsageStatsManager::class.java)

    suspend fun loadSummary(
        range: UsageRange,
        disturbingPackages: Set<String>,
    ): UsageStatsSummary = withContext(ioDispatcher) {
        val zone = ZoneId.systemDefault()
        val nowMillis = System.currentTimeMillis()
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        val rangeStart = UsageStatsLogic.rangeStartMillis(range, nowMillis, zone)
        val rangeEnd = UsageStatsLogic.rangeEndMillis(range, nowMillis, zone)

        val totalByPackage: Map<String, Long> = when (range) {
            UsageRange.Last7Days, UsageRange.Last30Days -> {
                val rangeStats = usageStatsManager?.queryUsageStats(
                    UsageStatsManager.INTERVAL_DAILY,
                    rangeStart,
                    rangeEnd,
                ).orEmpty()
                val byPackage = mutableMapOf<String, Long>()
                for (stat in rangeStats) {
                    val seconds = stat.totalTimeInForeground / 1000L
                    if (seconds <= 0) continue
                    byPackage[stat.packageName] = (byPackage[stat.packageName] ?: 0L) + seconds
                }
                byPackage
            }
            else -> {
                // Lookback 24 jam agar sesi yang berjalan lintas batas awal tetap terdeteksi.
                val queryStart = (rangeStart - 24 * 3600_000L).coerceAtLeast(0L)
                val samples = mutableListOf<UsageEventSample>()
                val events = usageStatsManager?.queryEvents(queryStart, rangeEnd)
                if (events != null) {
                    val event = UsageEvents.Event()
                    while (events.hasNextEvent()) {
                        events.getNextEvent(event)
                        val pkg = event.packageName ?: continue
                        val type = when (event.eventType) {
                            UsageEvents.Event.ACTIVITY_RESUMED -> UsageStatsLogic.EVENT_RESUMED
                            UsageEvents.Event.ACTIVITY_PAUSED,
                            UsageEvents.Event.ACTIVITY_STOPPED,
                            -> UsageStatsLogic.EVENT_PAUSED_OR_STOPPED
                            else -> continue
                        }
                        samples += UsageEventSample(pkg, type, event.timeStamp)
                    }
                }
                UsageStatsLogic.foregroundSeconds(samples, rangeStart, rangeEnd)
            }
        }

        val entries = totalByPackage.map { (pkg, seconds) -> PackageSeconds(pkg, seconds) }
        val totalSeconds = entries.sumOf { it.totalSeconds }
        val (top, othersSeconds) = UsageStatsLogic.topApps(entries, TOP_LIMIT)
        val topApps = top.map { item ->
            AppUsageSummary(
                packageName = item.packageName,
                label = labelFor(item.packageName),
                totalSeconds = item.totalSeconds,
            )
        }
        val disturbingSeconds = UsageStatsLogic.disturbingSeconds(entries, disturbingPackages)

        val weekStart = today.minusDays(6)
        val weekStats = usageStatsManager?.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startOfDayMillis(weekStart, zone),
            nowMillis,
        ).orEmpty()
        val dailyByDate = mutableMapOf<LocalDate, Long>()
        for (stat in weekStats) {
            val seconds = stat.totalTimeInForeground / 1000L
            if (seconds <= 0) continue
            val date = Instant.ofEpochMilli(stat.firstTimeStamp).atZone(zone).toLocalDate()
            dailyByDate[date] = (dailyByDate[date] ?: 0L) + seconds
        }
        val dailyTotals = UsageStatsLogic.fillDailyTotals(
            entries = dailyByDate.map { (date, seconds) -> DayTotal(date, seconds) },
            endInclusive = today,
            days = 7,
        )

        UsageStatsSummary(
            totalSeconds = totalSeconds,
            topApps = topApps,
            othersSeconds = othersSeconds,
            disturbingSeconds = disturbingSeconds,
            dailyTotalsLast7 = dailyTotals,
        )
    }

    private fun startOfDayMillis(date: LocalDate, zone: ZoneId): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    private fun labelFor(packageName: String): String = try {
        packageManager.getApplicationLabel(
            packageManager.getApplicationInfo(packageName, 0),
        ).toString()
    } catch (e: Exception) {
        packageName
    }

    companion object {
        private const val TOP_LIMIT = 5
    }
}
