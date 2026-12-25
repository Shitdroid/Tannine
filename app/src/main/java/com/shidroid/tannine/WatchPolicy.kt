package com.shidroid.tannine

/**
 * Pure watcher decisions: when to keep the screen awake, when to wait, and when to restore.
 * No Android dependencies, so it can be unit tested on the JVM.
 */
object WatchPolicy {
    /** Delay between polls while the screen is on. */
    const val POLL_MS = 3_000L

    /** Wait time before restoring the normal timeout when a chosen app leaves the screen. */
    const val GRACE_MS = 2_000L

    enum class Action { IGNORE, KEEP_AWAKE, RESTORE, WAIT_GRACE }

    fun decide(
        screenOn: Boolean,
        universalMode: Boolean,
        chosenAppInFront: Boolean,
        overridden: Boolean,
        gracePending: Boolean,
        graceExpired: Boolean,
    ): Action {
        if (!screenOn) return Action.RESTORE
        if (universalMode) return Action.KEEP_AWAKE
        if (chosenAppInFront) return Action.KEEP_AWAKE
        if (!overridden) return Action.IGNORE
        if (!gracePending) return Action.WAIT_GRACE
        return if (graceExpired) Action.RESTORE else Action.WAIT_GRACE
    }

    /** Polls only while the screen is on, selected-apps mode is active and apps are chosen. */
    fun shouldPoll(screenOn: Boolean, universalMode: Boolean, hasApps: Boolean): Boolean =
        screenOn && !universalMode && hasApps
}
