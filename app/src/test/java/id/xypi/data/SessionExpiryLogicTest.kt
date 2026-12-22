package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionLogicTest {
    @Test
    fun remainingMsWithoutSegmentStaysConstant() {
        val state = SessionState(remainingMs = 5_000L)
        assertEquals(5_000L, SessionLogic.remainingMs(state, 999_999L))
    }

    @Test
    fun remainingMsWithRunningSegmentDecreases() {
        val state = SessionState(remainingMs = 60_000L, segmentStartedAtMs = 1_000L)
        assertEquals(59_000L, SessionLogic.remainingMs(state, 2_000L))
    }

    @Test
    fun remainingMsClampsAtZeroWhenSegmentExceedsRemaining() {
        val state = SessionState(remainingMs = 5_000L, segmentStartedAtMs = 1_000L)
        assertEquals(0L, SessionLogic.remainingMs(state, 10_000L))
    }

    @Test
    fun isActiveHandlesMissingExpiredActiveAndPaused() {
        assertFalse(SessionLogic.isActive(null, 1_000L))
        assertFalse(SessionLogic.isActive(SessionState(0L), 1_000L))
        assertTrue(SessionLogic.isActive(SessionState(1L), 1_000L))
        assertTrue(SessionLogic.isActive(SessionState(10_000L, 1_000L), 2_000L))
        assertFalse(SessionLogic.isActive(SessionState(10_000L, 1_000L), 20_000L))
    }

    @Test
    fun grantedMinutesMsAddsMinutesAndClamps() {
        assertEquals(15 * 60_000L, SessionLogic.grantedMinutesMs(15))
        assertEquals(60_000L, SessionLogic.grantedMinutesMs(0))
        assertEquals(120 * 60_000L, SessionLogic.grantedMinutesMs(999))
    }

    @Test
    fun startedDoesNotOverwriteRunningSegment() {
        val paused = SessionState(remainingMs = 10_000L)
        assertEquals(
            SessionState(remainingMs = 10_000L, segmentStartedAtMs = 1_000L),
            SessionLogic.started(paused, 1_000L),
        )
        val running = SessionState(remainingMs = 10_000L, segmentStartedAtMs = 1_000L)
        assertEquals(running, SessionLogic.started(running, 5_000L))
    }

    @Test
    fun pausedSubtractsSegmentAndClearsStart() {
        val running = SessionState(remainingMs = 10_000L, segmentStartedAtMs = 1_000L)
        assertEquals(
            SessionState(remainingMs = 7_000L, segmentStartedAtMs = null),
            SessionLogic.paused(running, 4_000L),
        )
    }

    @Test
    fun pausedWithNullSegmentIsUnchanged() {
        val paused = SessionState(remainingMs = 10_000L, segmentStartedAtMs = null)
        assertEquals(paused, SessionLogic.paused(paused, 99_000L))
    }
}
