package id.xypi.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class HiddenGateLogicTest {
    @Test
    fun noSecureLockDominatesAllOtherInputs() {
        for (intentAvailable in listOf(true, false)) {
            for (resultOk in listOf(null, true, false)) {
                assertEquals(
                    HiddenGateDecision.NoLock,
                    hiddenGateDecision(
                        hasSecureLock = false,
                        intentAvailable = intentAvailable,
                        resultOk = resultOk,
                    ),
                )
            }
        }
    }

    @Test
    fun secureLockWithoutIntentIgnoresEvenWhenResultOk() {
        for (resultOk in listOf(null, true, false)) {
            assertEquals(
                HiddenGateDecision.Ignore,
                hiddenGateDecision(
                    hasSecureLock = true,
                    intentAvailable = false,
                    resultOk = resultOk,
                ),
            )
        }
    }

    @Test
    fun secureLockWithIntentBeforePromptLaunches() {
        assertEquals(
            HiddenGateDecision.Launch,
            hiddenGateDecision(
                hasSecureLock = true,
                intentAvailable = true,
                resultOk = null,
            ),
        )
    }

    @Test
    fun secureLockWithIntentAndOkResultOpens() {
        assertEquals(
            HiddenGateDecision.Open,
            hiddenGateDecision(
                hasSecureLock = true,
                intentAvailable = true,
                resultOk = true,
            ),
        )
    }

    @Test
    fun secureLockWithIntentAndFailedResultIgnores() {
        assertEquals(
            HiddenGateDecision.Ignore,
            hiddenGateDecision(
                hasSecureLock = true,
                intentAvailable = true,
                resultOk = false,
            ),
        )
    }
}
