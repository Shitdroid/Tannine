package com.shidroid.tannine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForegroundStateTest {
    @Test
    fun startsEmpty() {
        assertNull(ForegroundState().current)
    }

    @Test
    fun foregroundEventSetsCurrent() {
        val state = ForegroundState()
        state.onForeground("com.example.a")
        assertEquals("com.example.a", state.current)
    }

    @Test
    fun newerForegroundEventReplacesCurrent() {
        val state = ForegroundState()
        state.onForeground("com.example.a")
        state.onForeground("com.example.b")
        assertEquals("com.example.b", state.current)
    }

    @Test
    fun emptyPackageNameIsIgnored() {
        val state = ForegroundState()
        state.onForeground("com.example.a")
        state.onForeground("")
        assertEquals("com.example.a", state.current)
    }

    @Test
    fun clearRemovesCurrent() {
        val state = ForegroundState()
        state.onForeground("com.example.a")
        state.clear()
        assertNull(state.current)
    }
}
