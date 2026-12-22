package id.xypi.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeClockFormatTest {
    @Test
    fun formatClockId_usesDotSeparatorWithTwoDigits() {
        assertEquals("09.41", formatClockId(9, 41))
        assertEquals("09.05", formatClockId(9, 5))
        assertEquals("00.00", formatClockId(0, 0))
        assertEquals("23.59", formatClockId(23, 59))
    }
}
