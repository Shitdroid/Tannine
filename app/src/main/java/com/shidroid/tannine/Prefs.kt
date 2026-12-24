package com.shidroid.tannine

import android.content.Context
import androidx.core.content.edit

/** Small key-value store, so [Prefs] can be tested without Android. */
interface KeyValueStore {
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun getInt(key: String, default: Int): Int
    fun putInt(key: String, value: Int)
    fun getString(key: String, default: String): String?
    fun putString(key: String, value: String)
    fun getStringSet(key: String, default: Set<String>): Set<String>?
    fun putStringSet(key: String, value: Set<String>)
}

private class SharedPreferencesStore(context: Context) : KeyValueStore {
    private val sp = context.applicationContext.getSharedPreferences("tannine", Context.MODE_PRIVATE)

    override fun getBoolean(key: String, default: Boolean) = sp.getBoolean(key, default)
    override fun putBoolean(key: String, value: Boolean) = sp.edit { putBoolean(key, value) }
    override fun getInt(key: String, default: Int) = sp.getInt(key, default)
    override fun putInt(key: String, value: Int) = sp.edit { putInt(key, value) }
    override fun getString(key: String, default: String) = sp.getString(key, default)
    override fun putString(key: String, value: String) = sp.edit { putString(key, value) }
    override fun getStringSet(key: String, default: Set<String>) = sp.getStringSet(key, default.toSet())
    override fun putStringSet(key: String, value: Set<String>) = sp.edit { putStringSet(key, value.toSet()) }
}

class Prefs internal constructor(private val store: KeyValueStore) {
    constructor(context: Context) : this(SharedPreferencesStore(context))

    var enabled: Boolean
        get() = store.getBoolean("enabled", false)
        set(v) = store.putBoolean("enabled", v)

    var universalMode: Boolean
        get() = store.getBoolean("universal_mode", store.getBoolean("universal_enabled", false))
        set(v) = store.putBoolean("universal_mode", v)

    var triggerApps: Set<String>
        get() = store.getStringSet("trigger_apps", emptySet()).orEmpty().toSet()
        set(v) = store.putStringSet("trigger_apps", v.toSet())

    /** How Tannine sees the open app. [DetectionMethod.NONE] until the user chooses. */
    var detectionMethod: DetectionMethod
        get() {
            val stored = store.getString("detection_method", DetectionMethod.NONE.name)
            return DetectionMethod.entries.firstOrNull { it.name == stored } ?: DetectionMethod.NONE
        }
        set(v) = store.putString("detection_method", v.name)

    /** True after the user finishes the first-launch onboarding (or taps "Set up later"). */
    var onboardingDone: Boolean
        get() = store.getBoolean("onboarding_done", false)
        set(v) = store.putBoolean("onboarding_done", v)

    /** 0 = follow system, 1 = light, 2 = dark. */
    var themeMode: Int
        get() = store.getInt("theme_mode", 0)
        set(v) = store.putInt("theme_mode", v)

    var palette: Int
        get() = store.getInt("palette", 0)
        set(v) = store.putInt("palette", v)

    var dynamicColor: Boolean
        get() = store.getBoolean("dynamic_color", false)
        set(v) = store.putBoolean("dynamic_color", v)

    /** Timeout to restore, or -1 when we have not overridden the system value. */
    var savedTimeout: Int
        get() = store.getInt("saved_timeout", TimeoutPolicy.NONE)
        set(v) = store.putInt("saved_timeout", v)
}
