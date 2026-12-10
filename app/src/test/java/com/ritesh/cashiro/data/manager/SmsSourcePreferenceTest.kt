package com.ritesh.cashiro.data.manager

import org.junit.Assert.*
import org.junit.Test

class SmsSourcePreferenceTest {
    @Test fun allPreservesExistingBehavior() {
        assertTrue(SmsSourcePreference.matches(SmsSourcePreference.ALL, 7))
        assertTrue(SmsSourcePreference.matches(SmsSourcePreference.ALL, -1))
        assertEquals("date >= ?", SmsSourcePreference.selection("date >= ?", SmsSourcePreference.ALL))
        assertArrayEquals(arrayOf("100"), SmsSourcePreference.arguments(arrayOf("100"), SmsSourcePreference.ALL))
    }

    @Test fun selectedSubscriptionRejectsOtherAndUnknown() {
        assertTrue(SmsSourcePreference.matches(7, 7))
        assertFalse(SmsSourcePreference.matches(7, 8))
        assertFalse(SmsSourcePreference.matches(7, -1))
    }

    @Test fun providerQueryFiltersBeforeReadingMessages() {
        assertEquals("date >= ? AND sub_id = ?", SmsSourcePreference.selection("date >= ?", 7))
        assertArrayEquals(arrayOf("100", "7"), SmsSourcePreference.arguments(arrayOf("100"), 7))
    }
}
