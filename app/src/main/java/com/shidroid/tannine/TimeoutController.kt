package com.shidroid.tannine

import android.content.Context
import android.provider.Settings

/** Switches the system screen timeout to "never" and back, remembering the original value. */
class TimeoutController(private val context: Context) {
    private val prefs = Prefs(context)
    private val resolver get() = context.contentResolver

    fun canWrite() = Settings.System.canWrite(context)

    val isOverridden get() = prefs.savedTimeout != TimeoutPolicy.NONE

    fun applyNever() {
        // Already holding the timeout at "never": skip the system calls.
        val saved = prefs.savedTimeout
        if (saved != TimeoutPolicy.NONE) return
        if (!canWrite()) return
        val current = Settings.System.getInt(resolver, Settings.System.SCREEN_OFF_TIMEOUT, DEFAULT_TIMEOUT)
        val plan = TimeoutPolicy.applyNever(current, saved)
        val value = plan.write ?: return
        if (Settings.System.putInt(resolver, Settings.System.SCREEN_OFF_TIMEOUT, value)) {
            prefs.savedTimeout = plan.saved
        }
    }

    fun restore() {
        val saved = prefs.savedTimeout
        val value = TimeoutPolicy.restoreValue(canWrite(), saved) ?: return
        val ok = Settings.System.putInt(resolver, Settings.System.SCREEN_OFF_TIMEOUT, value)
        prefs.savedTimeout = TimeoutPolicy.savedAfterRestore(saved, ok)
    }

    companion object {
        private const val DEFAULT_TIMEOUT = 60_000
    }
}
