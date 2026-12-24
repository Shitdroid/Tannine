package com.shidroid.tannine

/**
 * Pure foreground-app state.
 * A background event does not clear the current app while it is still the newest foreground app.
 * Only a newer foreground event or an explicit clear (screen off) replaces it.
 */
class ForegroundState {
    var current: String? = null
        private set

    fun onForeground(packageName: String) {
        if (packageName.isNotEmpty()) current = packageName
    }

    fun clear() {
        current = null
    }
}
