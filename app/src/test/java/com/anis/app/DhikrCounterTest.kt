package com.anis.app

import com.anis.app.core.DhikrCounter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrCounterTest {

    @Test
    fun tappingStopsAtTheTarget() {
        var count = 0
        repeat(5) { count = DhikrCounter.next(count, 3) }
        assertEquals(3, count)
        assertTrue(DhikrCounter.isComplete(count, 3))
        assertFalse(DhikrCounter.isComplete(2, 3))
    }

    @Test
    fun progressIsAFractionAndNeverOverflows() {
        assertEquals(0f, DhikrCounter.progress(0, 10), 0.001f)
        assertEquals(0.5f, DhikrCounter.progress(5, 10), 0.001f)
        assertEquals(1f, DhikrCounter.progress(99, 10), 0.001f)
        assertEquals(0f, DhikrCounter.progress(3, 0), 0.001f)
    }
}
