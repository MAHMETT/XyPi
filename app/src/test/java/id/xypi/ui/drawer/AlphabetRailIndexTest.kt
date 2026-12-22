package id.xypi.ui.drawer

import org.junit.Assert.assertEquals
import org.junit.Test

class AlphabetRailIndexTest {
    @Test
    fun nonPositiveLetterCount_returnsMinusOne() {
        assertEquals(-1, railLetterIndexForOffset(offsetY = 50f, totalHeight = 100f, letterCount = 0))
        assertEquals(-1, railLetterIndexForOffset(offsetY = 50f, totalHeight = 100f, letterCount = -3))
    }

    @Test
    fun nonPositiveHeight_returnsMinusOne() {
        assertEquals(-1, railLetterIndexForOffset(offsetY = 50f, totalHeight = 0f, letterCount = 5))
        assertEquals(-1, railLetterIndexForOffset(offsetY = 50f, totalHeight = -100f, letterCount = 5))
    }

    @Test
    fun offsetZero_returnsFirstIndex() {
        assertEquals(0, railLetterIndexForOffset(offsetY = 0f, totalHeight = 100f, letterCount = 5))
    }

    @Test
    fun offsetAtMiddle_returnsMiddleIndex() {
        assertEquals(2, railLetterIndexForOffset(offsetY = 50f, totalHeight = 100f, letterCount = 5))
    }

    @Test
    fun negativeOffset_clampsToZero() {
        assertEquals(0, railLetterIndexForOffset(offsetY = -25f, totalHeight = 100f, letterCount = 5))
    }

    @Test
    fun offsetBeyondHeight_clampsToLastIndex() {
        assertEquals(4, railLetterIndexForOffset(offsetY = 100f, totalHeight = 100f, letterCount = 5))
        assertEquals(4, railLetterIndexForOffset(offsetY = 250f, totalHeight = 100f, letterCount = 5))
    }

    @Test
    fun singleLetter_alwaysZeroForValidOffsets() {
        assertEquals(0, railLetterIndexForOffset(offsetY = 0f, totalHeight = 100f, letterCount = 1))
        assertEquals(0, railLetterIndexForOffset(offsetY = 50f, totalHeight = 100f, letterCount = 1))
        assertEquals(0, railLetterIndexForOffset(offsetY = 100f, totalHeight = 100f, letterCount = 1))
        assertEquals(0, railLetterIndexForOffset(offsetY = 500f, totalHeight = 100f, letterCount = 1))
    }
}
