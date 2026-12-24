package com.shidroid.tannine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchPolicyTest {
    private fun decide(
        screenOn: Boolean = true,
        universalMode: Boolean = false,
        chosenAppInFront: Boolean = false,
        overridden: Boolean = true,
        gracePending: Boolean = false,
        graceExpired: Boolean = false,
    ) = WatchPolicy.decide(screenOn, universalMode, chosenAppInFront, overridden, gracePending, graceExpired)

    @Test
    fun screenOff_alwaysRestores() {
        assertEquals(WatchPolicy.Action.RESTORE, decide(screenOn = false, chosenAppInFront = true))
        assertEquals(WatchPolicy.Action.RESTORE, decide(screenOn = false, universalMode = true))
    }

    @Test
    fun universalMode_keepsAwakeWhileScreenOn() {
        assertEquals(WatchPolicy.Action.KEEP_AWAKE, decide(universalMode = true))
    }

    @Test
    fun chosenAppInFront_keepsAwake() {
        assertEquals(WatchPolicy.Action.KEEP_AWAKE, decide(chosenAppInFront = true))
    }

    @Test
    fun notChosenAndNothingOverridden_ignores() {
        assertEquals(WatchPolicy.Action.IGNORE, decide(overridden = false))
    }

    @Test
    fun notChosenAndOverridden_startsGraceWait() {
        assertEquals(WatchPolicy.Action.WAIT_GRACE, decide(overridden = true, gracePending = false))
    }

    @Test
    fun notChosenDuringGrace_keepsWaiting() {
        assertEquals(
            WatchPolicy.Action.WAIT_GRACE,
            decide(overridden = true, gracePending = true, graceExpired = false)
        )
    }

    @Test
    fun notChosenAfterGrace_restores() {
        assertEquals(
            WatchPolicy.Action.RESTORE,
            decide(overridden = true, gracePending = true, graceExpired = true)
        )
    }

    @Test
    fun poll_onlyInTimerMethodWhileScreenOnInSelectedMode() {
        assertTrue(WatchPolicy.shouldPoll(true, false, DetectionMethod.USAGE_ACCESS))
        assertFalse(WatchPolicy.shouldPoll(false, false, DetectionMethod.USAGE_ACCESS))
        assertFalse(WatchPolicy.shouldPoll(true, true, DetectionMethod.USAGE_ACCESS))
        assertFalse(WatchPolicy.shouldPoll(true, false, DetectionMethod.ACCESSIBILITY))
        assertFalse(WatchPolicy.shouldPoll(true, false, DetectionMethod.NONE))
    }

    @Test
    fun seedFromHistory_onlyInAccessibilityModeWithUnknownForeground() {
        assertTrue(WatchPolicy.shouldSeedFromHistory(true, false, DetectionMethod.ACCESSIBILITY, null))
    }

    @Test
    fun seedFromHistory_skipsWhenForegroundIsKnown() {
        assertFalse(WatchPolicy.shouldSeedFromHistory(true, false, DetectionMethod.ACCESSIBILITY, "com.example.a"))
    }

    @Test
    fun seedFromHistory_skipsOtherMethodsAndInactiveStates() {
        assertFalse(WatchPolicy.shouldSeedFromHistory(true, false, DetectionMethod.USAGE_ACCESS, null))
        assertFalse(WatchPolicy.shouldSeedFromHistory(true, false, DetectionMethod.NONE, null))
        assertFalse(WatchPolicy.shouldSeedFromHistory(false, false, DetectionMethod.ACCESSIBILITY, null))
        assertFalse(WatchPolicy.shouldSeedFromHistory(true, true, DetectionMethod.ACCESSIBILITY, null))
    }

    @Test
    fun pollAndGraceConstants() {
        assertEquals(3_000L, WatchPolicy.POLL_MS)
        assertEquals(2_000L, WatchPolicy.GRACE_MS)
    }
}
