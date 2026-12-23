package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyLimitLogicTest {
    @Test
    fun rolledOverClearsOnDifferentDay() {
        val state = DailyUsageState(
            date = "2026-12-21",
            usedSecondsByPackage = mapOf("com.a" to 600L),
            bonusUsedPackages = setOf("com.a"),
        )
        val result = DailyLimitLogic.rolledOver(state, "2026-12-22")
        assertEquals(DailyUsageState("2026-12-22"), result)
        assertTrue(result.usedSecondsByPackage.isEmpty())
        assertTrue(result.bonusUsedPackages.isEmpty())
    }

    @Test
    fun rolledOverKeepsSameDay() {
        val state = DailyUsageState(
            date = "2026-12-22",
            usedSecondsByPackage = mapOf("com.a" to 600L),
            bonusUsedPackages = setOf("com.a"),
        )
        assertEquals(state, DailyLimitLogic.rolledOver(state, "2026-12-22"))
    }

    @Test
    fun creditAddsPositiveDeltasAndIgnoresNonPositive() {
        val state = DailyUsageState("2026-12-22", mapOf("com.a" to 100L), setOf("com.a"))
        val result = DailyLimitLogic.credit(
            state,
            mapOf("com.a" to 20L, "com.b" to 5L, "com.c" to 0L, "com.d" to -3L),
        )
        assertEquals(mapOf("com.a" to 120L, "com.b" to 5L), result.usedSecondsByPackage)
        assertEquals(setOf("com.a"), result.bonusUsedPackages)
        assertEquals(state, DailyLimitLogic.credit(state, mapOf("com.a" to -1L)))
    }

    @Test
    fun consumeBonusOncePerPackage() {
        val state = DailyUsageState("2026-12-22")
        val once = DailyLimitLogic.consumeBonus(state, "com.a")
        assertEquals(setOf("com.a"), once?.bonusUsedPackages)
        assertEquals("2026-12-22", once?.date)
        assertNull(DailyLimitLogic.consumeBonus(once!!, "com.a"))
        assertEquals(setOf("com.a", "com.b"), DailyLimitLogic.consumeBonus(once, "com.b")?.bonusUsedPackages)
    }

    @Test
    fun encodeUsedMapRoundTrip() {
        val map = mapOf("com.a" to 60L, "com.b" to 1234L)
        assertEquals(map, DailyLimitLogic.decodeUsedMap(DailyLimitLogic.encodeUsedMap(map)))
        assertEquals(emptyMap<String, Long>(), DailyLimitLogic.decodeUsedMap(""))
    }

    @Test
    fun decodeUsedMapIgnoresBrokenLines() {
        val encoded = "rusak\ntanpa-tab\ncom.a\t60\ncom.b\tbukan-angka\ncom.c\t-5\ncom.d\t0\n\t10\ncom.e\t90"
        assertEquals(
            mapOf("com.a" to 60L, "com.e" to 90L),
            DailyLimitLogic.decodeUsedMap(encoded),
        )
    }
}
