package com.northfield.lugtone.domain.tuning

import com.northfield.lugtone.domain.model.AcousticRatioAssessment
import com.northfield.lugtone.domain.model.DrumShell
import com.northfield.lugtone.domain.model.KitIntervalRow
import com.northfield.lugtone.domain.model.RatioCharacter
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Computes batter-to-resonant Hz ratios, musical note names, cents offsets,
 * and kit-wide musical interval spacing across drum shells.
 */
object DrumIntervalEngine {

    private val NOTE_NAMES = arrayOf(
        "C", "C#", "D", "D#", "E", "F",
        "F#", "G", "G#", "A", "A#", "B",
    )

    private val INTERVAL_NAMES = arrayOf(
        "Unison",
        "Minor 2nd",
        "Major 2nd",
        "Minor 3rd",
        "Major 3rd",
        "Perfect 4th",
        "Tritone",
        "Perfect 5th",
        "Minor 6th",
        "Major 6th",
        "Minor 7th",
        "Major 7th",
        "Octave",
    )

    fun semitonesBetween(fromHz: Double, toHz: Double): Double {
        if (fromHz <= 0.0 || toHz <= 0.0) return 0.0
        return 12.0 * ln(toHz / fromHz) / ln(2.0)
    }

    fun hzToNoteAndCents(hz: Double, a4ReferenceHz: Double = 440.0): Pair<String, Int> {
        if (hz <= 0.0 || a4ReferenceHz <= 0.0) return "--" to 0
        val midiExact = 69.0 + 12.0 * ln(hz / a4ReferenceHz) / ln(2.0)
        val midiNearest = midiExact.roundToInt()
        val cents = ((midiExact - midiNearest) * 100.0).roundToInt()
        val noteIndex = ((midiNearest % 12) + 12) % 12
        val octave = (midiNearest / 12) - 1
        return "${NOTE_NAMES[noteIndex]}$octave" to cents
    }

    fun assessBatterResoRatio(batterHz: Double, resoHz: Double): AcousticRatioAssessment {
        if (batterHz <= 0.0 || resoHz <= 0.0) {
            return AcousticRatioAssessment(1.0, 0.0, RatioCharacter.BALANCED_FUNDAMENTAL)
        }
        val ratio = resoHz / batterHz
        val semitones = semitonesBetween(batterHz, resoHz)
        val character = when {
            ratio < 0.88 -> RatioCharacter.CHOKED_TIGHT
            ratio in 0.88..0.96 -> RatioCharacter.PITCH_DROP
            ratio > 1.32 -> RatioCharacter.SNAPPY_PUNCH
            ratio in 1.06..1.32 -> RatioCharacter.OPEN_RESONANT
            else -> RatioCharacter.BALANCED_FUNDAMENTAL
        }
        return AcousticRatioAssessment(
            ratio = ratio,
            semitones = semitones,
            characterKey = character,
        )
    }

    fun intervalLabel(semitones: Double): String {
        val roundedAbs = abs(semitones).roundToInt().coerceIn(0, 24)
        val modOctave = if (roundedAbs > 12) roundedAbs % 12 else roundedAbs
        val base = INTERVAL_NAMES[modOctave.coerceIn(0, 12)]
        return if (roundedAbs > 12) "$base + Oct" else base
    }

    fun computeKitIntervals(
        shells: List<DrumShell>,
        a4ReferenceHz: Double = 440.0,
    ): List<KitIntervalRow> {
        val ordered = shells.sortedBy { it.sortOrder }
        return ordered.mapIndexed { idx, shell ->
            val (note, cents) = hzToNoteAndCents(shell.batterTargetHz, a4ReferenceHz)
            val ratio = assessBatterResoRatio(shell.batterTargetHz, shell.resoTargetHz)
            val prev = if (idx > 0) ordered[idx - 1] else null
            val semiDelta = prev?.let { semitonesBetween(it.batterTargetHz, shell.batterTargetHz) }
            val label = semiDelta?.let { intervalLabel(it) }

            KitIntervalRow(
                shellId = shell.id,
                shellName = shell.name,
                diameterInches = shell.diameterInches,
                batterHz = shell.batterTargetHz,
                resoHz = shell.resoTargetHz,
                nearestNote = note,
                centsOffset = cents,
                ratioAssessment = ratio,
                intervalFromPrevious = label,
                semitonesFromPrevious = semiDelta,
            )
        }
    }
}
