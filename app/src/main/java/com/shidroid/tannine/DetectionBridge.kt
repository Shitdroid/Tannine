package com.shidroid.tannine

/** Shares foreground updates from the accessibility service with the watcher service. */
object DetectionBridge {
    private val state = ForegroundState()

    /** Called on the main thread when the accessibility service reports a change. */
    @Volatile
    var listener: (() -> Unit)? = null

    val foreground: String?
        get() = state.current

    fun reportForeground(packageName: String) {
        state.onForeground(packageName)
        listener?.invoke()
    }

    /** Sets the foreground app from a usage-history read. No event is needed. */
    fun seedForeground(packageName: String) {
        state.onForeground(packageName)
    }

    fun clearForeground() {
        state.clear()
        listener?.invoke()
    }
}
