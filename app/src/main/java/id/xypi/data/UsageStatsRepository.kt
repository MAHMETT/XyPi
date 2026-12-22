package id.xypi.data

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

enum class UsageRange(val days: Int) {
    Today(1),
    Week(7),
    Month(30),
}

object UsageStatsLogic {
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
        val today = LocalDate.now(zone)
        val rangeStart = today.minusDays((range.days - 1).toLong())
        val nowMillis = System.currentTimeMillis()

        val rangeStats = usageStatsManager?.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startOfDayMillis(rangeStart, zone),
            nowMillis,
        ).orEmpty()
        val totalByPackage = mutableMapOf<String, Long>()
        for (stat in rangeStats) {
            val seconds = stat.totalTimeInForeground / 1000L
            if (seconds <= 0) continue
            totalByPackage[stat.packageName] = (totalByPackage[stat.packageName] ?: 0L) + seconds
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
