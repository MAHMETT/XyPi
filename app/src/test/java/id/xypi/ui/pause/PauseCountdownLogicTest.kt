package id.xypi.ui.pause

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PauseCountdownLogicTest {
    @Test
    fun remainingSecondsCeilsUntilFinished() {
        assertEquals(5, PauseCountdownLogic.remainingSeconds(0, 5000))
        assertEquals(5, PauseCountdownLogic.remainingSeconds(1, 5000))
        assertEquals(5, PauseCountdownLogic.remainingSeconds(999, 5000))
        assertEquals(4, PauseCountdownLogic.remainingSeconds(1000, 5000))
        assertEquals(1, PauseCountdownLogic.remainingSeconds(4999, 5000))
        assertEquals(0, PauseCountdownLogic.remainingSeconds(5000, 5000))
        assertEquals(0, PauseCountdownLogic.remainingSeconds(6000, 5000))
    }

    @Test
    fun isFinishedAtBoundary() {
        assertFalse(PauseCountdownLogic.isFinished(4999, 5000))
        assertTrue(PauseCountdownLogic.isFinished(5000, 5000))
    }

    @Test
    fun zeroDurationIsFinishedImmediately() {
        assertEquals(0, PauseCountdownLogic.remainingSeconds(0, 0))
        assertTrue(PauseCountdownLogic.isFinished(0, 0))
    }

    @Test
    fun twentySecondDuration() {
        assertEquals(20, PauseCountdownLogic.remainingSeconds(0, 20000))
    }
}
