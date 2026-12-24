package id.xypi.ui.settings

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageOptionTest {
    @Test
    fun canonicalLanguageTagCanonicalizesLegacyCodes() {
        assertEquals("id", canonicalLanguageTag("in"))
        assertEquals("id", canonicalLanguageTag("id"))
        assertEquals("he", canonicalLanguageTag("iw"))
        assertEquals("he", canonicalLanguageTag("he"))
    }

    @Test
    fun languageTagMatchesPrimarySubtag() {
        assertTrue(languageTagMatches("en", "en"))
        assertTrue(languageTagMatches("en-GB", "en"))
        assertTrue(languageTagMatches("id", "in"))
        assertFalse(languageTagMatches("id", "en"))
        assertFalse(languageTagMatches("xx", "en"))
        assertFalse(languageTagMatches(null, "en"))
        assertFalse(languageTagMatches("", "en"))
        assertFalse(languageTagMatches("   ", "en"))
        assertFalse(languageTagMatches("en", ""))
    }

    @Test
    fun normalizeLanguageSearchStripsDiacriticsAndCasefolds() {
        assertEquals("espanol", normalizeLanguageSearch("Español"))
        assertEquals("espanol", normalizeLanguageSearch("  ESPAÑOL  "))
        assertTrue(
            normalizeLanguageSearch("Español").contains(normalizeLanguageSearch("espanol")),
        )
        assertEquals("bahasa indonesia", normalizeLanguageSearch("Bahasa Indonesia"))
    }

    @Test
    fun languageOptionsHaveUniqueTagsAndAreSortedByEndonym() {
        val tags = LANGUAGE_OPTIONS.map { canonicalLanguageTag(it.languageTag) }
        assertEquals(tags.size, tags.toSet().size)
        val endonyms = LANGUAGE_OPTIONS.map { it.endonym }
        assertEquals(endonyms.sortedBy { it.lowercase(Locale.ROOT) }, endonyms)
    }
}
