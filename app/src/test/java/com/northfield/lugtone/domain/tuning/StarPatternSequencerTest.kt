package com.northfield.lugtone.domain.tuning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StarPatternSequencerTest {

    @Test
    fun `star sequences cover every lug index exactly once across supported counts`() {
        StarPatternSequencer.SUPPORTED_LUG_COUNTS.forEach { count ->
            val seq = StarPatternSequencer.sequenceFor(count)
            assertEquals("Sequence size mismatch for $count lugs", count, seq.size)
            assertEquals((0 until count).toSet(), seq.toSet())
        }
    }

    @Test
    fun `classifies lug tension within 0_5 Hz tolerance and computes spread`() {
        assertEquals(LugAction.LOCKED, StarPatternSequencer.classifyLug(215.4, 215.0))
        assertEquals(LugAction.LOCKED, StarPatternSequencer.classifyLug(214.5, 215.0))
        assertEquals(LugAction.TIGHTEN, StarPatternSequencer.classifyLug(212.0, 215.0))
        assertEquals(LugAction.LOOSEN, StarPatternSequencer.classifyLug(218.2, 215.0))
        assertEquals(LugAction.UNMEASURED, StarPatternSequencer.classifyLug(null, 215.0))

        val lugs = listOf(215.0, 215.2, 214.8, 217.5, 215.0, 215.1)
        val status = StarPatternSequencer.evaluate(lugs, targetHz = 215.0, currentStep = 0)
        assertEquals(2.7, status.spreadHz ?: 0.0, 0.01)
        assertEquals(5, status.lockedCount)
        assertFalse(status.isAllBalanced)

        val lockedAll = List(6) { 215.1 }
        val balancedStatus = StarPatternSequencer.evaluate(lockedAll, targetHz = 215.0, currentStep = 0)
        assertTrue(balancedStatus.isAllBalanced)
    }
}
