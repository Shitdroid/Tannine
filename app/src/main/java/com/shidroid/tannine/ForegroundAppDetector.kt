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
    private var lastQuery = 0L

    val current: String?
        get() = state.current

    fun poll(): String? {
        val now = System.currentTimeMillis()
        val from = if (lastQuery == 0L) now - INITIAL_WINDOW else lastQuery
        lastQuery = now
        val events = usm.queryEvents(from, now)
        val e = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            when (e.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> state.onForeground(e.packageName)
            }
        }
        return state.current
    }

    /** Returns the newest foreground app in recent history. Does not change the poll state. */
    fun recentForeground(): String? {
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - INITIAL_WINDOW, now)
        val e = UsageEvents.Event()
        var newest: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND && !e.packageName.isNullOrEmpty()) {
                newest = e.packageName
            }
        }
        return newest
    }

    /** Forgets the current app and the last query time, so the next poll reads recent history again. */
    fun reset() {
        state.clear()
        lastQuery = 0L
    }

    companion object {
        private const val INITIAL_WINDOW = 2 * 60 * 60 * 1000L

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
