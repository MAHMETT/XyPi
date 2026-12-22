package id.xypi.limit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ForegroundTrackerTest {
    @Test
    fun detector_returnsPackageOfLatestEvent() {
        val events = listOf(
            ForegroundEvent("com.b", 300L),
            ForegroundEvent("com.a", 100L),
            ForegroundEvent("com.c", 200L),
        )
        assertEquals("com.b", ForegroundDetector.foregroundPackage(events, "id.xypi"))
    }

    @Test
    fun detector_returnsNullWhenLatestIsOwnPackage() {
        val events = listOf(
            ForegroundEvent("com.a", 100L),
            ForegroundEvent("id.xypi", 200L),
        )
        assertNull(ForegroundDetector.foregroundPackage(events, "id.xypi"))
    }

    @Test
    fun detector_returnsNullForEmptyList() {
        assertNull(ForegroundDetector.foregroundPackage(emptyList(), "id.xypi"))
    }

    @Test
    fun tracker_falseBeforeThreshold_trueAtThreshold() {
        val tracker = ForegroundStintTracker()
        assertFalse(tracker.onForeground("com.a", 0L))
        assertFalse(tracker.onForeground("com.a", 59_999L))
        assertTrue(tracker.onForeground("com.a", 60_000L))
    }

    @Test
    fun tracker_trueOnlyOncePerStint() {
        val tracker = ForegroundStintTracker()
        tracker.onForeground("com.a", 0L)
        assertTrue(tracker.onForeground("com.a", 60_000L))
        assertFalse(tracker.onForeground("com.a", 60_001L))
        assertFalse(tracker.onForeground("com.a", 120_000L))
    }

    @Test
    fun tracker_packageChangeResetsStint() {
        val tracker = ForegroundStintTracker()
        tracker.onForeground("com.a", 0L)
        assertFalse(tracker.onForeground("com.b", 50_000L))
        assertFalse(tracker.onForeground("com.b", 109_999L))
        assertTrue(tracker.onForeground("com.b", 110_000L))
    }

    @Test
    fun tracker_nullResetsThenSamePackageNeedsFullThresholdAgain() {
        val tracker = ForegroundStintTracker()
        tracker.onForeground("com.a", 0L)
        assertTrue(tracker.onForeground("com.a", 60_000L))
        assertFalse(tracker.onForeground(null, 60_001L))
        assertFalse(tracker.onForeground("com.a", 60_002L))
        assertFalse(tracker.onForeground("com.a", 119_999L))
        assertTrue(tracker.onForeground("com.a", 120_002L))
    }
}
