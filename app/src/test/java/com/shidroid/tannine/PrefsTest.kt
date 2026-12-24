package com.shidroid.tannine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@Suppress("UNCHECKED_CAST")
private class FakeStore : KeyValueStore {
    val values = mutableMapOf<String, Any?>()

    override fun getBoolean(key: String, default: Boolean) = values[key] as? Boolean ?: default
    override fun putBoolean(key: String, value: Boolean) { values[key] = value }
    override fun getInt(key: String, default: Int) = values[key] as? Int ?: default
    override fun putInt(key: String, value: Int) { values[key] = value }
    override fun getString(key: String, default: String) = values[key] as? String ?: default
    override fun putString(key: String, value: String) { values[key] = value }
    override fun getStringSet(key: String, default: Set<String>) = values[key] as? Set<String> ?: default
    override fun putStringSet(key: String, value: Set<String>) { values[key] = value.toSet() }
}

class PrefsTest {
    private val store = FakeStore()
    private val prefs = Prefs(store)

    @Test
    fun defaults() {
        assertFalse(prefs.enabled)
        assertFalse(prefs.universalMode)
        assertTrue(prefs.triggerApps.isEmpty())
        assertEquals(0, prefs.themeMode)
        assertEquals(0, prefs.palette)
        assertFalse(prefs.dynamicColor)
        assertEquals(TimeoutPolicy.NONE, prefs.savedTimeout)
        assertEquals(DetectionMethod.NONE, prefs.detectionMethod)
        assertFalse(prefs.onboardingDone)
    }

    @Test
    fun valuesRoundTrip() {
        prefs.enabled = true
        prefs.universalMode = true
        prefs.triggerApps = setOf("com.example.a", "com.example.b")
        prefs.themeMode = 2
        prefs.palette = 3
        prefs.dynamicColor = true
        prefs.savedTimeout = 30_000
        prefs.detectionMethod = DetectionMethod.ACCESSIBILITY
        prefs.onboardingDone = true

        assertTrue(prefs.enabled)
        assertTrue(prefs.universalMode)
        assertEquals(setOf("com.example.a", "com.example.b"), prefs.triggerApps)
        assertEquals(2, prefs.themeMode)
        assertEquals(3, prefs.palette)
        assertTrue(prefs.dynamicColor)
        assertEquals(30_000, prefs.savedTimeout)
        assertEquals(DetectionMethod.ACCESSIBILITY, prefs.detectionMethod)
        assertTrue(prefs.onboardingDone)
    }

    @Test
    fun detectionMethod_unknownStoredValueFallsBackToNone() {
        store.putString("detection_method", "not_a_method")
        assertEquals(DetectionMethod.NONE, prefs.detectionMethod)
    }

    @Test
    fun universalMode_readsLegacyKeyWhenNewKeyMissing() {
        store.putBoolean("universal_enabled", true)
        assertTrue(prefs.universalMode)
    }

    @Test
    fun universalMode_prefersNewKey() {
        store.putBoolean("universal_enabled", true)
        prefs.universalMode = false
        assertFalse(prefs.universalMode)
    }

    @Test
    fun triggerApps_setterCopiesInput() {
        val input = mutableSetOf("com.example.a")
        prefs.triggerApps = input
        input.add("com.example.b")
        assertEquals(setOf("com.example.a"), prefs.triggerApps)
    }

    @Test
    fun triggerApps_getterReturnsCopy() {
        prefs.triggerApps = setOf("com.example.a")
        val first = prefs.triggerApps
        store.putStringSet("trigger_apps", setOf("com.example.a", "com.example.b"))
        assertEquals(setOf("com.example.a"), first)
        assertEquals(setOf("com.example.a", "com.example.b"), prefs.triggerApps)
    }

    @Test
    fun valuesPersistAcrossInstances() {
        prefs.savedTimeout = 45_000
        prefs.detectionMethod = DetectionMethod.USAGE_ACCESS
        val other = Prefs(store)
        assertEquals(45_000, other.savedTimeout)
        assertEquals(DetectionMethod.USAGE_ACCESS, other.detectionMethod)
    }
}
