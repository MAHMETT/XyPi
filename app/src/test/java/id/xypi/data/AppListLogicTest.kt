package id.xypi.data

import org.junit.Assert.assertEquals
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
}
