package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionExpiryLogicTest {
    @Test
    fun isActiveRejectsMissingAndExpired() {
        assertFalse(SessionExpiryLogic.isActive(null, 1_000L))
        assertFalse(SessionExpiryLogic.isActive(999L, 1_000L))
        assertFalse(SessionExpiryLogic.isActive(1_000L, 1_000L))
        assertTrue(SessionExpiryLogic.isActive(1_001L, 1_000L))
    }

    @Test
    fun expiryFromAddsMinutesAndClamps() {
        val now = 1_000L
        assertEquals(now + 15 * 60_000L, SessionExpiryLogic.expiryFrom(now, 15))
        assertEquals(now + 60_000L, SessionExpiryLogic.expiryFrom(now, 0))
        assertEquals(now + 120 * 60_000L, SessionExpiryLogic.expiryFrom(now, 999))
    }
}
