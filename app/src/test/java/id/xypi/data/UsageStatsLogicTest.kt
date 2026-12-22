package id.xypi.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageStatsLogicTest {
    @Test
    fun formatDurationHandlesRanges() {
        assertEquals("0 menit", UsageStatsLogic.formatDuration(0))
        assertEquals("0 menit", UsageStatsLogic.formatDuration(59))
        assertEquals("1 menit", UsageStatsLogic.formatDuration(60))
        assertEquals("59 menit", UsageStatsLogic.formatDuration(3599))
        assertEquals("1 jam", UsageStatsLogic.formatDuration(3600))
        assertEquals("1 jam 1 menit", UsageStatsLogic.formatDuration(3660))
        assertEquals("2 jam 20 menit", UsageStatsLogic.formatDuration(8400))
        assertEquals("0 menit", UsageStatsLogic.formatDuration(-5))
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
}
