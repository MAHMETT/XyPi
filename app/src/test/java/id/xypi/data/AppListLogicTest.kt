package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Shortcut: accent stripping & per-locale collation not needed for MVP; only ASCII A-Z/# sections.
private fun entry(pkg: String, cls: String = "Main", label: String, profile: String = "UserHandle{0}") =
    AppEntry(pkg, cls, label, profile)

class AppListLogicTest {
    @Test
    fun sortIsCaseInsensitive() {
        val result = AppListLogic.sortedApps(
            listOf(
                entry("com.whatsapp", label = "WhatsApp"),
                entry("com.drive", label = "Drive"),
                entry("com.chrome", label = "chrome"),
            ),
        )
        assertEquals(listOf("chrome", "Drive", "WhatsApp"), result.map { it.label })
    }

    @Test
    fun sortTieBreaksByPackageThenClass() {
        val result = AppListLogic.sortedApps(
            listOf(
                entry("com.b", cls = "B", label = "Same"),
                entry("com.a", cls = "Z", label = "Same"),
                entry("com.a", cls = "A", label = "Same"),
            ),
        )
        assertEquals(listOf("com.a/A", "com.a/Z", "com.b/B"), result.map { "${it.packageName}/${it.className}" })
    }

    @Test
    fun dedupeSameComponentAndProfile() {
        val result = AppListLogic.sortedApps(
            listOf(
                entry("com.a", cls = "Main", label = "A", profile = "UserHandle{0}"),
                entry("com.a", cls = "Main", label = "A", profile = "UserHandle{0}"),
                entry("com.a", cls = "Other", label = "A2", profile = "UserHandle{0}"),
            ),
        )
        assertEquals(2, result.size)
    }

    @Test
    fun sameLabelDifferentProfileNotDeduped() {
        val result = AppListLogic.sortedApps(
            listOf(
                entry("com.a", label = "Kamera", profile = "UserHandle{0}"),
                entry("com.a", label = "Kamera", profile = "UserHandle{10}"),
            ),
        )
        assertEquals(2, result.size)
        assertEquals(setOf("UserHandle{0}", "UserHandle{10}"), result.map { it.profileKey }.toSet())
    }

    @Test
    fun sectionKeyUppercasesFirstLetter() {
        assertEquals("W", AppListLogic.sectionKey("WhatsApp"))
        assertEquals("C", AppListLogic.sectionKey("chrome"))
    }

    @Test
    fun sectionKeyDigitOrSymbolOrEmptyIsHash() {
        assertEquals("#", AppListLogic.sectionKey("3D Agile"))
        assertEquals("#", AppListLogic.sectionKey("!Camera"))
        assertEquals("#", AppListLogic.sectionKey(""))
    }

    @Test
    fun searchMatchesLabelCaseInsensitive() {
        val apps = listOf(
            entry("com.whatsapp", label = "WhatsApp"),
            entry("com.drive", label = "Drive"),
        )
        val result = AppListLogic.searchApps(apps, "whats", emptyMap())
        assertEquals(listOf("WhatsApp"), result.map { it.label })
    }

    @Test
    fun searchMatchesPackageName() {
        val apps = listOf(
            entry("com.whatsapp", label = "WhatsApp"),
            entry("com.drive", label = "Drive"),
        )
        val result = AppListLogic.searchApps(apps, "DRIVE", emptyMap())
        assertEquals(listOf("Drive"), result.map { it.label })
    }

    @Test
    fun searchMatchesCustomLabel() {
        val apps = listOf(entry("com.a", label = "Original"))
        val result = AppListLogic.searchApps(apps, "alias", mapOf("com.a/Main/UserHandle{0}" to "Alias"))
        assertEquals(1, result.size)
    }

    @Test
    fun searchNoMatchReturnsEmpty() {
        val apps = listOf(entry("com.a", label = "Alpha"))
        assertEquals(emptyList<AppEntry>(), AppListLogic.searchApps(apps, "zzz", emptyMap()))
    }

    @Test
    fun searchKeepsAlphabeticalOrder() {
        val apps = listOf(
            entry("com.z", label = "Zeta"),
            entry("com.a", label = "alpha"),
            entry("com.m", label = "Middle"),
        )
        val result = AppListLogic.searchApps(apps, "a", emptyMap())
        assertEquals(listOf("alpha", "Zeta"), result.map { it.label })
    }

    @Test
    fun searchBlankQueryReturnsAllAsIs() {
        val apps = listOf(
            entry("com.z", label = "Zeta"),
            entry("com.a", label = "Alpha"),
        )
        assertEquals(apps, AppListLogic.searchApps(apps, "   ", emptyMap()))
        assertEquals(apps, AppListLogic.searchApps(apps, "", emptyMap()))
    }

    @Test
    fun sectionRankFavoritesThenHashThenLetters() {
        assertEquals(0, AppListLogic.sectionRank("★"))
        assertEquals(1, AppListLogic.sectionRank("#"))
        assertEquals(1, AppListLogic.sectionRank(AppListLogic.sectionKey("3D Agile")))
        assertEquals(2, AppListLogic.sectionRank("A"))
        assertEquals(2, AppListLogic.sectionRank("Z"))
        assertTrue(AppListLogic.sectionRank("★") < AppListLogic.sectionRank("#"))
        assertTrue(AppListLogic.sectionRank("#") < AppListLogic.sectionRank("A"))
    }

    @Test
    fun filterAppsBlankQueryReturnsInputIdenticalIncludingOrder() {
        val apps = listOf(
            entry("com.z", label = "Zeta"),
            entry("com.a", label = "Alpha"),
            entry("com.m", label = "Middle"),
        )
        assertEquals(apps, AppListLogic.filterApps(apps, "  ", emptyMap()))
        assertEquals(apps, AppListLogic.filterApps(apps, "", emptyMap()))
    }

    @Test
    fun filterAppsMatchesCustomLabelAndPackage() {
        val apps = listOf(
            entry("com.a", label = "Original"),
            entry("com.whatsapp", label = "WhatsApp"),
        )
        val labels = mapOf("com.a/Main/UserHandle{0}" to "Alias")
        assertEquals(
            listOf("Original"),
            AppListLogic.filterApps(apps, "alias", labels).map { it.label },
        )
        assertEquals(
            listOf("WhatsApp"),
            AppListLogic.filterApps(apps, "WHATSAPP", labels).map { it.label },
        )
    }

    @Test
    fun filterAppsDoesNotResortInputOrder() {
        val apps = listOf(
            entry("com.z", label = "Zeta"),
            entry("com.a", label = "Apple"),
            entry("com.m", label = "beta"),
        )
        val result = AppListLogic.filterApps(apps, "a", emptyMap())
        assertEquals(listOf("Zeta", "Apple", "beta"), result.map { it.label })
        val unsorted = listOf(
            entry("com.z", label = "Zeta"),
            entry("com.b", label = "Beta"),
        )
        assertEquals(listOf("Zeta", "Beta"), AppListLogic.filterApps(unsorted, "a", emptyMap()).map { it.label })
    }
}
