package com.northfield.lugtone.domain.tuning

import com.northfield.lugtone.domain.model.DrumShell
import com.northfield.lugtone.domain.model.RatioCharacter
import com.northfield.lugtone.domain.model.ShellType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DrumIntervalEngineTest {

    @Test
    fun `converts concert frequencies to exact notes and cents`() {
        val (a4, c4) = DrumIntervalEngine.hzToNoteAndCents(440.0, 440.0)
        assertEquals("A4", a4)
        assertEquals(0, c4)

        val (a3, c3) = DrumIntervalEngine.hzToNoteAndCents(220.0, 440.0)
        assertEquals("A3", a3)
        assertEquals(0, c3)
    }

    @Test
    fun `evaluates batter to resonant ratio and kit intervals`() {
        val snappy = DrumIntervalEngine.assessBatterResoRatio(200.0, 280.0)
        assertEquals(RatioCharacter.SNAPPY_PUNCH, snappy.characterKey)

        val shells = listOf(
            DrumShell("s1", "k1", 0, "10\" Tom", ShellType.RACK_TOM, 10, 6, 196.0, 216.0, emptyList(), emptyList()),
            DrumShell("s2", "k1", 1, "12\" Tom", ShellType.RACK_TOM, 12, 6, 147.0, 162.0, emptyList(), emptyList()),
        )
        val rows = DrumIntervalEngine.computeKitIntervals(shells, 440.0)
        assertEquals(2, rows.size)
        assertNull(rows[0].intervalFromPrevious)
        assertEquals("Perfect 4th", rows[1].intervalFromPrevious)
    }
}
