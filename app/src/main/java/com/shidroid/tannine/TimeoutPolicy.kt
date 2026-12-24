package com.shidroid.tannine

/**
 * Screen-timeout decisions with no Android dependencies, so they can be unit tested on the JVM.
 */
object TimeoutPolicy {
    /** The value Android uses for "never" screen timeout. */
    const val NEVER = Int.MAX_VALUE

    /** Marker for "we have not changed the timeout, so there is nothing to restore". */
    const val NONE = -1

    /** Plan for the "keep screen on" step. [write] is null when no write is needed. */
    data class Apply(val write: Int?, val saved: Int)

    /**
     * Plan what to write to keep the screen on.
     * The first stored timeout is kept, so later calls do not replace it with [NEVER].
     */
    fun applyNever(current: Int, saved: Int): Apply {
        if (current == NEVER) return Apply(null, saved)
        return Apply(NEVER, if (saved == NONE) current else saved)
    }

    /** The timeout to restore, or null when we cannot write or have nothing to restore. */
    fun restoreValue(canWrite: Boolean, saved: Int): Int? {
        if (!canWrite || saved == NONE) return null
        return saved
    }

    /** Saved value after a restore write. Kept when the write failed. */
    fun savedAfterRestore(saved: Int, writeSucceeded: Boolean): Int =
        if (writeSucceeded) NONE else saved
}
