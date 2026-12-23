package id.xypi.limit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
