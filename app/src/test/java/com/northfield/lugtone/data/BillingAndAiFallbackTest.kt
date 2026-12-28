package com.northfield.lugtone.data

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.lugtone.data.ai.LugToneAiAdvisor
import com.northfield.lugtone.data.billing.BillingUiState
import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.DrumShell
import com.northfield.lugtone.domain.model.GenrePreset
import com.northfield.lugtone.domain.model.ShellType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {

    @Test
    fun `billing state gates pro unlock across play and debug preview`() {
        assertFalse(BillingUiState().isPro)
        assertTrue(BillingUiState(isPlayProActive = true).isPro)
        assertTrue(BillingUiState(isProPreviewActive = true).isPro)
        assertFalse(BillingUiState(hasPendingPurchase = true).isPro)
    }

    @Test
    fun `ai advisor offline fallback computes genre-accurate targets and buzz tip`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val advisor = LugToneAiAdvisor(app)
        val kit = DrumKit(
            id = "k1",
            name = "Test Kit",
            genre = "Bebop Jazz",
            venue = "Room A",
            isDefault = true,
            shells = listOf(
                DrumShell("sn", "k1", 0, "14\" Snare", ShellType.SNARE, 14, 10, 215.0, 290.0, emptyList(), emptyList()),
                DrumShell("t1", "k1", 1, "12\" Tom", ShellType.RACK_TOM, 12, 6, 148.0, 165.0, emptyList(), emptyList()),
                DrumShell("kk", "k1", 2, "22\" Kick", ShellType.KICK, 22, 10, 62.0, 74.0, emptyList(), emptyList()),
            ),
        )

        val advice = advisor.offlineAcousticFallback(
            kit = kit,
            genre = GenrePreset.BEBOP_JAZZ,
            userNotes = "excessive snare wire buzz",
            hasPhoto = false,
        )

        assertFalse(advice.isLiveAi)
        assertEquals(3, advice.recommendations.size)
        assertEquals(248.0, advice.recommendations.first().batterHz, 0.1)
        assertTrue(advice.buzzDiagnostics.contains("snare bed", ignoreCase = true))
    }
}
