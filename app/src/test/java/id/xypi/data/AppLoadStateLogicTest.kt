package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private fun entry(pkg: String, label: String, profile: String = "UserHandle{0}") =
    AppEntry(pkg, "Main", label, profile)

class AppLoadStateLogicTest {
    @Test
    fun emptyResultsIsLoadedEmptyNonPartial() {
        val result = AppLoadLogic.reduce(emptyList())
        assertEquals(AppLoadState.Loaded(emptyList(), partialFailure = false), result)
    }

    @Test
    fun allFailedIsFailed() {
        val result = AppLoadLogic.reduce(
            listOf(
                Result.failure(IllegalStateException("a")),
                Result.failure(IllegalStateException("b")),
            ),
        )
        assertEquals(AppLoadState.Failed, result)
    }

    @Test
    fun oneFailedOneSuccessIsPartial() {
        val apps = listOf(entry("com.a", "Alpha"))
        val result = AppLoadLogic.reduce(
            listOf(
                Result.failure(IllegalStateException("a")),
                Result.success(apps),
            ),
        ) as AppLoadState.Loaded
        assertEquals(apps, result.apps)
        assertTrue(result.partialFailure)
    }

    @Test
    fun allSuccessIsLoadedNonPartial() {
        val a = listOf(entry("com.a", "Alpha"))
        val b = listOf(entry("com.b", "Beta"))
        val result = AppLoadLogic.reduce(
            listOf(Result.success(a), Result.success(b)),
        ) as AppLoadState.Loaded
        assertEquals(a + b, result.apps)
        assertFalse(result.partialFailure)
    }

    @Test
    fun oneEmptyProfileAmongMultipleIsPartial() {
        val apps = listOf(entry("com.a", "Alpha"))
        val result = AppLoadLogic.reduce(
            listOf(
                Result.success(emptyList()),
                Result.success(apps),
            ),
        ) as AppLoadState.Loaded
        assertEquals(apps, result.apps)
        assertTrue(result.partialFailure)
    }

    @Test
    fun singleEmptyProfileIsLoadedNonPartial() {
        val result = AppLoadLogic.reduce(listOf(Result.success(emptyList())))
        assertEquals(AppLoadState.Loaded(emptyList(), partialFailure = false), result)
    }

    @Test
    fun preservesInputOrderWithoutSorting() {
        val first = listOf(entry("com.z", "Zeta"), entry("com.m", "Middle"))
        val second = listOf(entry("com.a", "Alpha"))
        val result = AppLoadLogic.reduce(
            listOf(Result.success(first), Result.success(second)),
        ) as AppLoadState.Loaded
        assertEquals(listOf("Zeta", "Middle", "Alpha"), result.apps.map { it.label })
    }
}
