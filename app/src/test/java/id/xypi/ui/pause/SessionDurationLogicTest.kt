package id.xypi.ui.pause

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionDurationLogicTest {
    @Test
    fun presetsAreThreeMainOptions() {
        assertEquals(listOf(15, 30, 60), SessionDurationLogic.PRESETS)
    }

    @Test
    fun customMinutesParsesAndValidatesRange() {
        assertEquals(15, SessionDurationLogic.customMinutesOrNull("15"))
        assertEquals(30, SessionDurationLogic.customMinutesOrNull(" 30 "))
        assertNull(SessionDurationLogic.customMinutesOrNull("0"))
        assertNull(SessionDurationLogic.customMinutesOrNull("121"))
        assertNull(SessionDurationLogic.customMinutesOrNull("abc"))
        assertNull(SessionDurationLogic.customMinutesOrNull(""))
        assertEquals(1, SessionDurationLogic.customMinutesOrNull("1"))
        assertEquals(120, SessionDurationLogic.customMinutesOrNull("120"))
    }
}
