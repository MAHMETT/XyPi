package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FontSizeOptionTest {
    @Test
    fun fromStorageKeyRecognizesAllKeys() {
        assertEquals(FontSizeOption.Small, FontSizeOption.fromStorageKey("small"))
        assertEquals(FontSizeOption.Normal, FontSizeOption.fromStorageKey("normal"))
        assertEquals(FontSizeOption.Large, FontSizeOption.fromStorageKey("large"))
        assertEquals(FontSizeOption.ExtraLarge, FontSizeOption.fromStorageKey("extra_large"))
    }

    @Test
    fun fromStorageKeyFallsBackToNormal() {
        assertEquals(FontSizeOption.Normal, FontSizeOption.fromStorageKey(null))
        assertEquals(FontSizeOption.Normal, FontSizeOption.fromStorageKey(""))
        assertEquals(FontSizeOption.Normal, FontSizeOption.fromStorageKey("huge"))
    }

    @Test
    fun factorsAreStrictlyIncreasing() {
        assertTrue(FontSizeOption.Small.factor < FontSizeOption.Normal.factor)
        assertTrue(FontSizeOption.Normal.factor < FontSizeOption.Large.factor)
        assertTrue(FontSizeOption.Large.factor < FontSizeOption.ExtraLarge.factor)
    }
}
