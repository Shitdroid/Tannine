package com.shidroid.tannine

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.app.AppOpsManager
import android.content.Context
import android.os.Process

/**
 * Tracks the foreground package by replaying UsageStats events incrementally.
 * Background events do not clear the current app: a fast app switch can log a background
 * event for the old app before the new app logs its foreground event.
 */
class ForegroundAppDetector(private val context: Context) {
    private val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val state = ForegroundState()
    private val event = UsageEvents.Event()
    private var lastQuery = 0L

    fun poll(): String? {
        val now = System.currentTimeMillis()
        val from = if (lastQuery == 0L) now - INITIAL_WINDOW else lastQuery
        lastQuery = now
        val events = usm.queryEvents(from, now)
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                // ACTIVITY_RESUMED is the new name of MOVE_TO_FOREGROUND (same value 1).
                UsageEvents.Event.ACTIVITY_RESUMED -> state.onForeground(event.packageName)
            }
        }
        return state.current
    }

    /**
     * Keeps the current app across screen-off, but clears the last query time so the next
     * poll reads recent history again. This avoids missing a chosen app after a long lock.
     */
    fun resetQuery() {
        lastQuery = 0L
    }

    companion object {
        /** History read on the first poll after screen-on. Short, to cut work at each unlock. */
        private const val INITIAL_WINDOW = 10 * 60 * 1000L

        /**
         * Accepts MODE_DEFAULT too: on some phones the usage-access permission is stored as
         * the default mode, which still allows reading usage events.
         */
        fun hasAccess(context: Context): Boolean {
            val ops = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = ops.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
            )
            return mode == AppOpsManager.MODE_ALLOWED || mode == AppOpsManager.MODE_DEFAULT
        }
    }
}
