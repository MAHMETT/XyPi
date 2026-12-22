package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPreferencesLogicTest {
    @Test
    fun toggledFavoriteAddsAtEnd() {
        val result = UserAppSettingsLogic.toggledFavorite(listOf("a", "b"), "c")
        assertEquals(listOf("a", "b", "c"), result)
    }

    @Test
    fun toggledFavoriteRemoves() {
        val result = UserAppSettingsLogic.toggledFavorite(listOf("a", "b", "c"), "b")
        assertEquals(listOf("a", "c"), result)
    }

    @Test
    fun toggledFavoriteReturnsNullAtLimit() {
        val seven = (1..7).map { "k$it" }
        assertNull(UserAppSettingsLogic.toggledFavorite(seven, "k8"))
        assertEquals(listOf("k1", "k2"), UserAppSettingsLogic.toggledFavorite(listOf("k1"), "k2", max = 2))
        assertEquals(listOf("k1"), UserAppSettingsLogic.toggledFavorite(listOf("k1", "k2"), "k2", max = 2))
    }

    @Test
    fun withHiddenRemovesFromFavorites() {
        val settings = UserAppSettings(favoriteKeys = listOf("a", "b"), hiddenKeys = emptySet())
        val result = UserAppSettingsLogic.withHidden(settings, "a", true)
        assertEquals(listOf("b"), result.favoriteKeys)
        assertTrue("a" in result.hiddenKeys)
        assertFalse("b" in result.hiddenKeys)
    }

    @Test
    fun withUnhiddenKeepsFavorites() {
        val settings = UserAppSettings(favoriteKeys = listOf("a"), hiddenKeys = setOf("a"))
        val result = UserAppSettingsLogic.withHidden(settings, "a", false)
        assertEquals(listOf("a"), result.favoriteKeys)
        assertTrue(result.hiddenKeys.isEmpty())
    }

    @Test
    fun sanitizedLabelReplacesWhitespaceControlAndTrims() {
        assertEquals("Nama Baru", UserAppSettingsLogic.sanitizedLabel("  Nama\tBaru\r\n "))
        assertEquals("", UserAppSettingsLogic.sanitizedLabel("\t\n "))
    }

    @Test
    fun customLabelsRoundTripWithSpaces() {
        val map = mapOf(
            "com.a/Main/UserHandle{0}" to "Aplikasi A",
            "com.b/Main/UserHandle{10}" to "B Bank",
        )
        val encoded = UserAppSettingsLogic.encodeCustomLabels(map)
        assertEquals(map, UserAppSettingsLogic.decodeCustomLabels(encoded))
    }

    @Test
    fun decodeIgnoresBrokenLinesAndEmptyEncoded() {
        assertEquals(emptyMap<String, String>(), UserAppSettingsLogic.decodeCustomLabels(""))
        val expected = mapOf("k" to "Label")
        assertEquals(
            expected,
            UserAppSettingsLogic.decodeCustomLabels("rusak\ntanpa-tab\nk\tLabel\nk2\t\n\tno-key"),
        )
    }

    @Test
    fun normalizedPauseDurationKeepsValidValues() {
        assertEquals(5, UserAppSettingsLogic.normalizedPauseDuration(5))
        assertEquals(10, UserAppSettingsLogic.normalizedPauseDuration(10))
        assertEquals(20, UserAppSettingsLogic.normalizedPauseDuration(20))
    }

    @Test
    fun normalizedPauseDurationFallsBackToFive() {
        assertEquals(5, UserAppSettingsLogic.normalizedPauseDuration(7))
        assertEquals(5, UserAppSettingsLogic.normalizedPauseDuration(0))
        assertEquals(5, UserAppSettingsLogic.normalizedPauseDuration(-5))
        assertEquals(5, UserAppSettingsLogic.normalizedPauseDuration(60))
    }

    @Test
    fun limitMapRoundTrip() {
        val map = mapOf("com.a" to 15, "com.b" to 1440)
        assertEquals(map, UserAppSettingsLogic.decodeLimitMap(UserAppSettingsLogic.encodeLimitMap(map)))
        assertEquals(emptyMap<String, Int>(), UserAppSettingsLogic.decodeLimitMap(""))
    }

    @Test
    fun normalizedRailSideOnlyAcceptsExactLeft() {
        assertEquals("left", UserAppSettingsLogic.normalizedRailSide("left"))
        assertEquals("right", UserAppSettingsLogic.normalizedRailSide("right"))
        assertEquals("right", UserAppSettingsLogic.normalizedRailSide("LEFT"))
        assertEquals("right", UserAppSettingsLogic.normalizedRailSide(""))
    }

    @Test
    fun normalizedFavoriteKeysDedupesKeepsOrderTruncatesAtSeven() {
        assertEquals(emptyList<String>(), UserAppSettingsLogic.normalizedFavoriteKeys(emptyList()))
        assertEquals(listOf("a", "b"), UserAppSettingsLogic.normalizedFavoriteKeys(listOf("a", "b", "a")))
        val eight = (1..8).map { "k$it" } + "k1"
        assertEquals((1..7).map { "k$it" }, UserAppSettingsLogic.normalizedFavoriteKeys(eight))
    }

    @Test
    fun decodeLimitMapIgnoresBrokenAndInvalidLines() {
        val encoded = "rusak\ntanpa-tab\ncom.a\t30\ncom.b\tbukan-angka\ncom.c\t0\ncom.d\t-5\ncom.e\t1441\n\t10\ncom.f\t60"
        assertEquals(
            mapOf("com.a" to 30, "com.f" to 60),
            UserAppSettingsLogic.decodeLimitMap(encoded),
        )
    }
}
