package com.shidroid.tannine

/**
 * Pure watcher decisions: when to keep the screen awake, when to wait, and when to restore.
 * No Android dependencies, so it can be unit tested on the JVM.
 */
object WatchPolicy {
    /** Delay between polls in the Usage access method while the screen is on. */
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

    /** The timer method polls only while the screen is on and selected-apps mode is active. */
    fun shouldPoll(screenOn: Boolean, universalMode: Boolean, method: DetectionMethod): Boolean =
        screenOn && !universalMode && method == DetectionMethod.USAGE_ACCESS

    /**
     * Accessibility mode gets events only when the window changes. When no app is known yet,
     * one usage-history read finds the app that is already in front.
     */
    fun shouldSeedFromHistory(
        screenOn: Boolean,
        universalMode: Boolean,
        method: DetectionMethod,
        knownForeground: String?,
    ): Boolean = screenOn && !universalMode && method == DetectionMethod.ACCESSIBILITY && knownForeground == null
}
