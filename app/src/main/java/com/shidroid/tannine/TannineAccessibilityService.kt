package com.shidroid.tannine

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent

/**
 * Instant detection method: gets a callback when the window in front changes.
 * It does not read screen content (see res/xml/accessibility_service_config.xml).
 */
class TannineAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                val pkg = event.packageName?.toString() ?: return
                DetectionBridge.reportForeground(pkg)
            }
        }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        DetectionBridge.clearForeground()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        DetectionBridge.clearForeground()
        super.onDestroy()
    }

    companion object {
        /** True when the user has turned on Tannine's accessibility service in system settings. */
        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(context, TannineAccessibilityService::class.java)
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabled.split(':').any { ComponentName.unflattenFromString(it) == expected }
        }
    }
}
