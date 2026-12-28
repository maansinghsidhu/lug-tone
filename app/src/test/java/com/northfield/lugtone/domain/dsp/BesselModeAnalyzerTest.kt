package com.northfield.lugtone.domain.dsp

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BesselModeAnalyzerTest {

    @Test
    fun `analyzes synthetic circular membrane isolating lug edge pitch inside locked band`() {
        val fundamental = 135.0
        val lugEdge = 215.4
        val pcm = BesselModeAnalyzer.synthesizeStrikePcm(
            fundamentalHz = fundamental,
            lugEdgeHz = lugEdge,
            fundamentalWeight = 0.90,
            lugEdgeWeight = 0.70,
            includeTransientClick = true,
        )

        val result = BesselModeAnalyzer.analyzePcm(
            samples = pcm,
            sampleRateHz = 44100,
            targetHz = 215.0,
            bandLockEnabled = true,
            bandHalfWidthHz = 30.0,
        )

        assertTrue(result.isSignalPresent)
        assertTrue(result.bandLocked)
        assertTrue(
            "Expected detected pitch near 215.4 Hz, got ${result.detectedPitchHz}",
            abs(result.detectedPitchHz - lugEdge) <= 2.5,
        )
        assertTrue(
            "Expected (0,1) fundamental near 135 Hz, got ${result.fundamentalHz}",
            abs(result.fundamentalHz - fundamental) <= 3.0,
        )
    }

    @Test
    fun `returns silent signal result for zeroed pcm buffer`() {
        val silence = FloatArray(4096)
        val result = BesselModeAnalyzer.analyzePcm(silence)
        assertFalse(result.isSignalPresent)
        assertEquals(0.0, result.detectedPitchHz, 0.001)
    }
}
