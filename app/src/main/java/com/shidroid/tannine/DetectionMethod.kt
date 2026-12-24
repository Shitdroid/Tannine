package com.shidroid.tannine

import android.content.Context

/** How Tannine learns which app is in the foreground. */
enum class DetectionMethod {
    /** Not chosen yet. Selected-apps mode cannot run until the user picks a method. */
    NONE,

    /** Polls usage events on a timer while the screen is on. */
    USAGE_ACCESS,

    /** Gets window-change events from an accessibility service. */
    ACCESSIBILITY;

    fun isReady(context: Context): Boolean = when (this) {
        NONE -> false
        USAGE_ACCESS -> ForegroundAppDetector.hasAccess(context)
        ACCESSIBILITY -> TannineAccessibilityService.isEnabled(context)
    }
}
