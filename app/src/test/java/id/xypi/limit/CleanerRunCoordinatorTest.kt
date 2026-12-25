package id.xypi.limit

import id.xypi.data.CleanerRunTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private fun target(pkg: String, label: String, beforeBytes: Long? = 100L) =
    CleanerRunTarget(pkg, label, beforeBytes)

class CleanerRunCoordinatorTest {
    private val first = target("com.a", "A")
    private val second = target("com.b", "B")

    @Before
    fun setUp() {
        forceIdle()
    }

    @After
    fun tearDown() {
        forceIdle()
    }

    private fun forceIdle() {
        val state = CleanerRunCoordinator.state.value
        if (state is CleanerRunState.Running || state is CleanerRunState.Paused) {
            CleanerRunCoordinator.stop()
        }
        CleanerRunCoordinator.reset()
    }

    @Test
    fun startThenVerifiedAndFailedFinishesWithOrderedResults() {
        CleanerRunCoordinator.start(listOf(first, second))
        assertEquals(CleanerRunState.Running(0, 2, first), CleanerRunCoordinator.state.value)

        CleanerRunCoordinator.onStepVerifiedTap()
        assertEquals(CleanerRunState.Running(1, 2, second), CleanerRunCoordinator.state.value)

        CleanerRunCoordinator.onStepFailed("timeout-storage")
        assertEquals(
            CleanerRunState.Finished(
                listOf(
                    CleanerRunResult(first, CleanerRunStatus.VERIFIED_TAP, null),
                    CleanerRunResult(second, CleanerRunStatus.FAILED, "timeout-storage"),
                ),
            ),
            CleanerRunCoordinator.state.value,
        )
    }

    @Test
    fun resetFromTerminalStatesReturnsToIdle() {
        CleanerRunCoordinator.start(listOf(first))
        CleanerRunCoordinator.onStepVerifiedTap()
        assertEquals(CleanerRunState.Finished(listOf(CleanerRunResult(first, CleanerRunStatus.VERIFIED_TAP, null))), CleanerRunCoordinator.state.value)
        CleanerRunCoordinator.reset()
        assertEquals(CleanerRunState.Idle, CleanerRunCoordinator.state.value)

        CleanerRunCoordinator.start(listOf(first))
        CleanerRunCoordinator.stop()
        assertEquals(
            CleanerRunState.Stopped(listOf(CleanerRunResult(first, CleanerRunStatus.UNKNOWN, "stopped"))),
            CleanerRunCoordinator.state.value,
        )
        CleanerRunCoordinator.reset()
        assertEquals(CleanerRunState.Idle, CleanerRunCoordinator.state.value)

        CleanerRunCoordinator.start(listOf(first))
        CleanerRunCoordinator.onServiceUnbound()
        assertEquals(
            CleanerRunState.Interrupted(
                "service-unbound",
                listOf(CleanerRunResult(first, CleanerRunStatus.UNKNOWN, "service-unbound")),
            ),
            CleanerRunCoordinator.state.value,
        )
        CleanerRunCoordinator.reset()
        assertEquals(CleanerRunState.Idle, CleanerRunCoordinator.state.value)
    }

    @Test
    fun resetWhileRunningIsNoOp() {
        CleanerRunCoordinator.start(listOf(first, second))
        val before = CleanerRunCoordinator.state.value

        CleanerRunCoordinator.reset()

        assertEquals(before, CleanerRunCoordinator.state.value)
    }

    @Test
    fun stopFromRunningProducesStoppedWithUnknownAppended() {
        CleanerRunCoordinator.start(listOf(first, second))
        CleanerRunCoordinator.onStepVerifiedTap()

        CleanerRunCoordinator.stop()

        assertEquals(
            CleanerRunState.Stopped(
                listOf(
                    CleanerRunResult(first, CleanerRunStatus.VERIFIED_TAP, null),
                    CleanerRunResult(second, CleanerRunStatus.UNKNOWN, "stopped"),
                ),
            ),
            CleanerRunCoordinator.state.value,
        )
    }

    @Test
    fun startWhileRunningIsNoOp() {
        CleanerRunCoordinator.start(listOf(first, second))

        CleanerRunCoordinator.start(listOf(target("com.c", "C")))

        assertEquals(CleanerRunState.Running(0, 2, first), CleanerRunCoordinator.state.value)
    }

    @Test
    fun cleanedTotalBytesSumsOnlyVerifiedBeforeBytes() {
        val verifiedA = target("com.a", "A", 120L)
        val verifiedB = target("com.b", "B", 80L)
        val failed = target("com.fail", "Fail", 999L)
        val unknown = target("com.unknown", "Unknown", 500L)
        val nullBefore = target("com.null", "Null", null)
        val negative = target("com.neg", "Neg", -50L)

        assertEquals(
            200L,
            cleanedTotalBytes(
                listOf(
                    CleanerRunResult(verifiedA, CleanerRunStatus.VERIFIED_TAP, null),
                    CleanerRunResult(failed, CleanerRunStatus.FAILED, "timeout"),
                    CleanerRunResult(unknown, CleanerRunStatus.UNKNOWN, "stopped"),
                    CleanerRunResult(verifiedB, CleanerRunStatus.VERIFIED_TAP, null),
                    CleanerRunResult(nullBefore, CleanerRunStatus.VERIFIED_TAP, null),
                    CleanerRunResult(negative, CleanerRunStatus.VERIFIED_TAP, null),
                ),
            ),
        )
        assertEquals(0L, cleanedTotalBytes(emptyList()))
    }
}
