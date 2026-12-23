package id.xypi.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageStatsLogicTest {
    @Test
    fun durationPartsHandlesRanges() {
        assertEquals(DurationParts(0, 0), UsageStatsLogic.durationParts(0))
        assertEquals(DurationParts(0, 0), UsageStatsLogic.durationParts(59))
        assertEquals(DurationParts(0, 1), UsageStatsLogic.durationParts(60))
        assertEquals(DurationParts(0, 59), UsageStatsLogic.durationParts(3599))
        assertEquals(DurationParts(1, 0), UsageStatsLogic.durationParts(3600))
        assertEquals(DurationParts(1, 1), UsageStatsLogic.durationParts(3660))
        assertEquals(DurationParts(2, 20), UsageStatsLogic.durationParts(8400))
        assertEquals(DurationParts(0, 0), UsageStatsLogic.durationParts(-5))
    }

    @Test
    fun disturbingPercentRoundsAndClamps() {
        assertEquals(0, UsageStatsLogic.disturbingPercent(100, 0))
        assertEquals(50, UsageStatsLogic.disturbingPercent(50, 100))
        assertEquals(33, UsageStatsLogic.disturbingPercent(1, 3))
        assertEquals(100, UsageStatsLogic.disturbingPercent(100, 100))
        assertEquals(100, UsageStatsLogic.disturbingPercent(150, 100))
        assertEquals(0, UsageStatsLogic.disturbingPercent(0, 100))
    }

    @Test
    fun topAppsSortsDescendingAndComputesOthers() {
        val entries = listOf(
            PackageSeconds("com.a", 100),
            PackageSeconds("com.b", 500),
            PackageSeconds("com.c", 200),
            PackageSeconds("com.d", 50),
            PackageSeconds("com.e", 300),
            PackageSeconds("com.f", 10),
        )
        val (top, others) = UsageStatsLogic.topApps(entries, topLimit = 3)
        assertEquals(listOf("com.b", "com.e", "com.c"), top.map { it.packageName })
        assertEquals(160L, others)
        assertEquals(1160L, top.sumOf { it.totalSeconds } + others)
    }

    @Test
    fun disturbingSecondsCountsOnlyRegisteredPackages() {
        val entries = listOf(
            PackageSeconds("com.instagram", 120),
            PackageSeconds("com.tiktok", 80),
            PackageSeconds("com.maps", 40),
        )
        assertEquals(
            200L,
            UsageStatsLogic.disturbingSeconds(entries, setOf("com.instagram", "com.tiktok")),
        )
        assertEquals(0L, UsageStatsLogic.disturbingSeconds(entries, emptySet()))
    }

    @Test
    fun fillDailyTotalsFillsEmptyDaysAndClipsRange() {
        val end = LocalDate.of(2026, 12, 22)
        val entries = listOf(
            DayTotal(LocalDate.of(2026, 12, 16), 10),
            DayTotal(LocalDate.of(2026, 12, 20), 30),
            DayTotal(LocalDate.of(2026, 12, 23), 99),
        )
        val result = UsageStatsLogic.fillDailyTotals(entries, end, days = 7)
        assertEquals(7, result.size)
        assertEquals(LocalDate.of(2026, 12, 16), result.first().date)
        assertEquals(end, result.last().date)
        assertTrue(result.zipWithNext().all { (a, b) -> a.date.isBefore(b.date) })
        assertEquals(listOf(10L, 0L, 0L, 0L, 30L, 0L, 0L), result.map { it.totalSeconds })
    }

    private val resumed = UsageStatsLogic.EVENT_RESUMED
    private val paused = UsageStatsLogic.EVENT_PAUSED_OR_STOPPED

    private fun event(pkg: String, type: Int, atMillis: Long) =
        UsageEventSample(pkg, type, atMillis)

    @Test
    fun foregroundSecondsCountsFullSessionInsideWindow() {
        val start = 1_000_000L
        val end = start + 100_000L
        val events = listOf(
            event("com.a", resumed, start + 10_000L),
            event("com.a", paused, start + 70_000L),
        )
        assertEquals(mapOf("com.a" to 60L), UsageStatsLogic.foregroundSeconds(events, start, end))
    }

    @Test
    fun foregroundSecondsClipsSessionCrossingWindowStart() {
        val start = 1_000_000L
        val end = start + 100_000L
        val events = listOf(
            event("com.a", resumed, start - 60_000L),
            event("com.a", paused, start + 30_000L),
        )
        assertEquals(mapOf("com.a" to 30L), UsageStatsLogic.foregroundSeconds(events, start, end))
    }

    @Test
    fun foregroundSecondsClipsSessionCrossingWindowEnd() {
        val start = 1_000_000L
        val end = start + 100_000L
        val events = listOf(
            event("com.a", resumed, end - 40_000L),
            event("com.a", paused, end + 10_000L),
        )
        assertEquals(mapOf("com.a" to 40L), UsageStatsLogic.foregroundSeconds(events, start, end))
    }

    @Test
    fun foregroundSecondsResumedReplacesRunningSession() {
        val start = 1_000_000L
        val end = start + 100_000L
        val events = listOf(
            event("com.a", resumed, start + 10_000L),
            event("com.b", resumed, start + 40_000L),
        )
        assertEquals(
            mapOf("com.a" to 30L, "com.b" to 60L),
            UsageStatsLogic.foregroundSeconds(events, start, end),
        )
    }

    @Test
    fun foregroundSecondsAccumulatesReopenedSessions() {
        val start = 1_000_000L
        val end = start + 100_000L
        val events = listOf(
            event("com.a", resumed, start + 10_000L),
            event("com.a", paused, start + 30_000L),
            event("com.a", resumed, start + 50_000L),
            event("com.a", paused, start + 80_000L),
        )
        assertEquals(mapOf("com.a" to 50L), UsageStatsLogic.foregroundSeconds(events, start, end))
    }

    @Test
    fun foregroundSecondsIgnoresPauseForOtherPackage() {
        val start = 1_000_000L
        val end = start + 100_000L
        val events = listOf(
            event("com.a", resumed, start + 10_000L),
            event("com.b", paused, start + 30_000L),
            event("com.a", paused, start + 60_000L),
        )
        assertEquals(mapOf("com.a" to 50L), UsageStatsLogic.foregroundSeconds(events, start, end))
    }

    @Test
    fun foregroundSecondsRestrictsToNarrowYesterdayWindow() {
        val start = 10_000L
        val end = 20_000L
        val events = listOf(
            event("com.a", resumed, 0L),
            event("com.a", paused, 15_000L),
            event("com.a", resumed, 18_000L),
            event("com.a", paused, 25_000L),
            event("com.b", resumed, 30_000L),
        )
        assertEquals(mapOf("com.a" to 7L), UsageStatsLogic.foregroundSeconds(events, start, end))
    }

    @Test
    fun rangeMillisUsesRollingHoursFromNow() {
        val zone = ZoneId.of("Asia/Jakarta")
        val now = LocalDateTime.of(2026, 12, 22, 15, 0).atZone(zone).toInstant().toEpochMilli()
        assertRange(UsageRange.Last1Hour, now - 3_600_000L, now, now, zone)
        assertRange(UsageRange.Last3Hours, now - 3 * 3_600_000L, now, now, zone)
        assertRange(UsageRange.Last12Hours, now - 12 * 3_600_000L, now, now, zone)
        assertRange(UsageRange.Last24Hours, now - 24 * 3_600_000L, now, now, zone)
    }

    @Test
    fun rangeMillisYesterdayIsExactMidnightToMidnight() {
        val zone = ZoneId.of("Asia/Jakarta")
        val now = LocalDateTime.of(2026, 12, 22, 15, 0).atZone(zone).toInstant().toEpochMilli()
        val expectedStart = LocalDate.of(2026, 12, 21).atStartOfDay(zone).toInstant().toEpochMilli()
        val expectedEnd = LocalDate.of(2026, 12, 22).atStartOfDay(zone).toInstant().toEpochMilli()
        assertRange(UsageRange.Yesterday, expectedStart, expectedEnd, now, zone)
    }

    @Test
    fun rangeMillisLast7DaysStartsAtStartOfTodayMinus6() {
        val zone = ZoneId.of("Asia/Jakarta")
        val now = LocalDateTime.of(2026, 12, 22, 15, 0).atZone(zone).toInstant().toEpochMilli()
        val expectedStart = LocalDate.of(2026, 12, 16).atStartOfDay(zone).toInstant().toEpochMilli()
        assertRange(UsageRange.Last7Days, expectedStart, now, now, zone)
    }

    private fun assertRange(
        range: UsageRange,
        expectedStart: Long,
        expectedEnd: Long,
        now: Long,
        zone: ZoneId,
    ) {
        assertEquals(expectedStart, UsageStatsLogic.rangeStartMillis(range, now, zone))
        assertEquals(expectedEnd, UsageStatsLogic.rangeEndMillis(range, now, zone))
    }
}
