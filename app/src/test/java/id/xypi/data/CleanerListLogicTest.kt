package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val PRIMARY = "UserHandle{0}"

private fun entry(pkg: String, cls: String = "Main", label: String = pkg, profile: String = PRIMARY) =
    AppEntry(pkg, cls, label, profile)

class CleanerListLogicTest {
    @Test
    fun filtersHiddenByFullIdentityKey() {
        val visible = entry("com.a", profile = PRIMARY)
        val hidden = entry("com.b", profile = PRIMARY)
        val rows = CleanerListLogic.cleanerRows(
            apps = listOf(visible, hidden),
            hiddenKeys = setOf(hidden.identityKey()),
            cacheByPackage = mapOf("com.a" to 10L, "com.b" to 20L),
            myProfileKey = PRIMARY,
        )
        assertEquals(listOf("com.a"), rows.map { it.entry.packageName })
    }

    @Test
    fun excludesNonPrimaryProfileEvenSamePackage() {
        val rows = CleanerListLogic.cleanerRows(
            apps = listOf(
                entry("com.a", profile = PRIMARY),
                entry("com.a", profile = "UserHandle{10}"),
            ),
            hiddenKeys = emptySet(),
            cacheByPackage = mapOf("com.a" to 100L),
            myProfileKey = PRIMARY,
        )
        assertEquals(1, rows.size)
        assertEquals(PRIMARY, rows.single().entry.profileKey)
    }

    @Test
    fun sortsPositiveDescThenZeroThenUnknownWithLabelTieBreak() {
        val rows = CleanerListLogic.cleanerRows(
            apps = listOf(
                entry("com.unknown", label = "A Unknown"),
                entry("com.missing", label = "A Missing"),
                entry("com.zero", label = "A Zero"),
                entry("com.small", label = "Small"),
                entry("com.bigB", label = "Beta"),
                entry("com.bigA", label = "alpha"),
            ),
            hiddenKeys = emptySet(),
            cacheByPackage = mapOf(
                "com.unknown" to null,
                "com.zero" to 0L,
                "com.small" to 10L,
                "com.bigB" to 100L,
                "com.bigA" to 100L,
            ),
            myProfileKey = PRIMARY,
        )
        assertEquals(
            listOf("alpha", "Beta", "Small", "A Zero", "A Missing", "A Unknown"),
            rows.map { it.entry.label },
        )
        assertNull(rows[4].cacheBytes)
        assertNull(rows[5].cacheBytes)
    }

    @Test
    fun missingFromMapIsUnknownNotZero() {
        val measuredZero = entry("com.zero")
        val missing = entry("com.missing")
        val rows = CleanerListLogic.cleanerRows(
            apps = listOf(missing, measuredZero),
            hiddenKeys = emptySet(),
            cacheByPackage = mapOf("com.zero" to 0L),
            myProfileKey = PRIMARY,
        )
        assertEquals(listOf("com.zero", "com.missing"), rows.map { it.entry.packageName })
        assertEquals(0L, rows[0].cacheBytes)
        assertNull(rows[1].cacheBytes)
    }

    @Test
    fun totalCheckedExcludesExcludedAndUnknown() {
        val a = entry("com.a")
        val b = entry("com.b")
        val c = entry("com.c")
        val rows = listOf(
            CleanerRow(a, 100L),
            CleanerRow(b, 400L),
            CleanerRow(c, null),
        )
        assertEquals(500L, CleanerListLogic.totalCheckedCacheBytes(rows, emptySet()))
        assertEquals(400L, CleanerListLogic.totalCheckedCacheBytes(rows, setOf(a.identityKey())))
        assertEquals(0L, CleanerListLogic.totalCheckedCacheBytes(emptyList(), emptySet()))
    }

    @Test
    fun isCleanableMatrix() {
        val excluded = entry("com.excluded")
        val checked = entry("com.checked")
        val excludedKeys = setOf(excluded.identityKey())

        assertTrue(CleanerListLogic.isCleanable(CleanerRow(checked, 1L), excludedKeys))
        assertFalse(CleanerListLogic.isCleanable(CleanerRow(checked, 0L), excludedKeys))
        assertFalse(CleanerListLogic.isCleanable(CleanerRow(checked, null), excludedKeys))
        assertFalse(CleanerListLogic.isCleanable(CleanerRow(excluded, 1L), excludedKeys))
        assertFalse(CleanerListLogic.isCleanable(CleanerRow(excluded, 0L), excludedKeys))
        assertFalse(CleanerListLogic.isCleanable(CleanerRow(excluded, null), excludedKeys))
    }

    @Test
    fun isCheckedReflectsExcludedKeys() {
        val row = CleanerRow(entry("com.a"), 5L)
        assertTrue(CleanerListLogic.isChecked(row, emptySet()))
        assertFalse(CleanerListLogic.isChecked(row, setOf(row.entry.identityKey())))
    }

    @Test
    fun prunePendingVerifiedKeepsUntilStatsCatchUp() {
        val pending = mapOf(
            "com.dropped" to 100L,
            "com.equal" to 200L,
            "com.greater" to 300L,
            "com.null" to 400L,
            "com.absent" to 500L,
        )
        val fresh = mapOf(
            "com.dropped" to 99L,
            "com.equal" to 200L,
            "com.greater" to 301L,
            "com.null" to null,
            "com.notPending" to 10L,
        )
        assertEquals(
            mapOf(
                "com.equal" to 200L,
                "com.greater" to 300L,
                "com.null" to 400L,
                "com.absent" to 500L,
            ),
            CleanerListLogic.prunePendingVerified(pending, fresh),
        )
        assertEquals(
            emptyMap<String, Long>(),
            CleanerListLogic.prunePendingVerified(emptyMap(), mapOf("com.a" to 1L)),
        )
    }

    @Test
    fun mergePolledDroppedProtectsLowerMeasuredValues() {
        val fresh = mapOf(
            "com.staleHigher" to 500L,
            "com.equalDropped" to 100L,
            "com.lowerFresh" to 50L,
            "com.nullFresh" to null,
            "com.notDropped" to 999L,
            "com.notDroppedNull" to null,
        )
        val dropped = mapOf(
            "com.staleHigher" to 100L,
            "com.equalDropped" to 100L,
            "com.lowerFresh" to 100L,
            "com.nullFresh" to 100L,
            "com.absentFresh" to 100L,
        )
        val (display, remaining) = CleanerListLogic.mergePolledDropped(fresh, dropped)
        assertEquals(
            mapOf(
                "com.staleHigher" to 100L,
                "com.equalDropped" to 100L,
                "com.lowerFresh" to 50L,
                "com.nullFresh" to null,
                "com.notDropped" to 999L,
                "com.notDroppedNull" to null,
                "com.absentFresh" to null,
            ),
            display,
        )
        assertEquals(
            mapOf(
                "com.staleHigher" to 100L,
                "com.nullFresh" to 100L,
                "com.absentFresh" to 100L,
            ),
            remaining,
        )
        assertEquals(
            fresh to emptyMap<String, Long>(),
            CleanerListLogic.mergePolledDropped(fresh, emptyMap()),
        )
    }
}
