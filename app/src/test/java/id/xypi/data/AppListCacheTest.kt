package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test


// Shortcut: helper lokal file ini (punya AppListLogicTest bersifat file-private).
private fun cacheEntry(pkg: String, cls: String = "Main", label: String, profile: String = "UserHandle{0}") =
    AppEntry(pkg, cls, label, profile)

class AppListCacheTest {
    @Test
    fun roundTripPreservesEntries() {
        val apps = listOf(
            AppEntry("com.b", "B", "Beta", "UserHandle{0}", isSystemApp = true),
            AppEntry("com.a", "A", "Alpha", "UserHandle{10}"),
        )
        assertEquals(apps, AppListCacheCodec.decode(AppListCacheCodec.encode(apps)))
    }

    @Test
    fun labelWithTabSurvivesViaLimitSplit() {
        val apps = listOf(AppEntry("com.a", "A", "Label\tBertab", "UserHandle{0}"))
        val decoded = AppListCacheCodec.decode(AppListCacheCodec.encode(apps))
        assertEquals(1, decoded?.size)
        assertEquals("Label Bertab", decoded?.first()?.label)
    }

    @Test
    fun blankTextDecodesNull() {
        assertNull(AppListCacheCodec.decode(""))
        assertNull(AppListCacheCodec.decode("   \n  "))
    }

    @Test
    fun corruptLineInvalidatesWholeSnapshot() {
        val good = AppListCacheCodec.encode(listOf(AppEntry("com.a", "A", "Alpha", "UserHandle{0}")))
        assertNull(AppListCacheCodec.decode("$good\nbaris-rusak-tanpa-tab"))
        assertNull(AppListCacheCodec.decode("\t\tUserHandle{0}\t0\tLabel"))
    }

    @Test
    fun blankLinesSkipped() {
        val good = AppListCacheCodec.encode(listOf(AppEntry("com.a", "A", "Alpha", "UserHandle{0}")))
        val decoded = AppListCacheCodec.decode("\n$good\n\n")
        assertEquals(1, decoded?.size)
    }

    @Test
    fun replacedPackageAddsAndReplacesOnlyMatchingProfile() {
        val current = listOf(
            cacheEntry("com.a", cls = "Main", label = "Alpha", profile = "UserHandle{0}"),
            cacheEntry("com.a", cls = "Main", label = "Alpha", profile = "UserHandle{10}"),
            cacheEntry("com.b", cls = "Main", label = "Beta", profile = "UserHandle{0}"),
        )
        val fresh = listOf(
            cacheEntry("com.a", cls = "Main", label = "Alpha Baru", profile = "UserHandle{0}"),
            cacheEntry("com.a", cls = "Other", label = "Alpha Lain", profile = "UserHandle{0}"),
        )
        val result = AppListLogic.replacedPackage(current, "com.a", "UserHandle{0}", fresh)
        assertEquals(
            listOf("Alpha", "Alpha Baru", "Alpha Lain", "Beta"),
            result.map { it.label },
        )
        assertTrue(result.any { it.profileKey == "UserHandle{10}" && it.label == "Alpha" })
    }

    @Test
    fun replacedPackageWithEmptyFreshRemovesPackage() {
        val current = listOf(
            cacheEntry("com.a", label = "Alpha"),
            cacheEntry("com.b", label = "Beta"),
        )
        val result = AppListLogic.replacedPackage(current, "com.a", "UserHandle{0}", emptyList())
        assertEquals(listOf("Beta"), result.map { it.label })
    }

    @Test
    fun withoutPackageRemovesOnlyMatchingPackageAndProfile() {
        val current = listOf(
            cacheEntry("com.a", label = "Alpha", profile = "UserHandle{0}"),
            cacheEntry("com.a", label = "Alpha", profile = "UserHandle{10}"),
            cacheEntry("com.b", label = "Beta", profile = "UserHandle{0}"),
        )
        val result = AppListLogic.withoutPackage(current, "com.a", "UserHandle{0}")
        assertEquals(listOf("Alpha", "Beta"), result.map { it.label })
        assertEquals("UserHandle{10}", result.first().profileKey)
    }
}
