package com.shidroid.tannine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeoutPolicyTest {
    @Test
    fun applyNever_savesCurrentTimeoutAndWritesNever() {
        val plan = TimeoutPolicy.applyNever(current = 30_000, saved = TimeoutPolicy.NONE)
        assertEquals(TimeoutPolicy.NEVER, plan.write)
        assertEquals(30_000, plan.saved)
    }

    @Test
    fun applyNever_keepsFirstSavedTimeoutOnLaterCalls() {
        val plan = TimeoutPolicy.applyNever(current = 30_000, saved = 60_000)
        assertEquals(TimeoutPolicy.NEVER, plan.write)
        assertEquals(60_000, plan.saved)
    }

    @Test
    fun applyNever_doesNothingWhenAlreadyNever() {
        val plan = TimeoutPolicy.applyNever(current = TimeoutPolicy.NEVER, saved = TimeoutPolicy.NONE)
        assertNull(plan.write)
        assertEquals(TimeoutPolicy.NONE, plan.saved)
    }

    @Test
    fun applyNever_keepsSavedValueWhenAlreadyNever() {
        val plan = TimeoutPolicy.applyNever(current = TimeoutPolicy.NEVER, saved = 60_000)
        assertNull(plan.write)
        assertEquals(60_000, plan.saved)
    }

    @Test
    fun restoreValue_returnsSavedTimeoutWhenAllowed() {
        assertEquals(60_000, TimeoutPolicy.restoreValue(canWrite = true, saved = 60_000))
    }

    @Test
    fun restoreValue_returnsNullWhenNothingSaved() {
        assertNull(TimeoutPolicy.restoreValue(canWrite = true, saved = TimeoutPolicy.NONE))
    }

    @Test
    fun restoreValue_returnsNullWhenCannotWrite() {
        assertNull(TimeoutPolicy.restoreValue(canWrite = false, saved = 60_000))
    }

    @Test
    fun savedAfterRestore_clearsWhenWriteSucceeded() {
        assertEquals(TimeoutPolicy.NONE, TimeoutPolicy.savedAfterRestore(saved = 60_000, writeSucceeded = true))
    }

    @Test
    fun savedAfterRestore_keepsSavedTimeoutWhenWriteFailed() {
        assertEquals(60_000, TimeoutPolicy.savedAfterRestore(saved = 60_000, writeSucceeded = false))
    }
}
