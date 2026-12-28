package com.northfield.lugtone.domain.dsp

import com.northfield.lugtone.domain.model.BesselAnalysisResult
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure-Kotlin circular-membrane acoustic analyzer.
 * Uses transient-gated Hann-windowed FFT with parabolic interpolation plus fine Goertzel
 * refinement to isolate (0,1) center fundamental and (1,1) lug-edge pitch inside a
 * user-locked frequency band so measurements near tension rods do not jump modes.
 */
object BesselModeAnalyzer {

    const val IDEAL_BESSEL_11_OVER_01 = 3.8317 / 2.4048 // ~1.5934
    private const val FFT_SIZE = 4096
    private const val MIN_HZ = 35.0
    private const val MAX_HZ = 650.0
    private const val RMS_THRESHOLD = 0.004

    fun analyzePcm(
        samples: FloatArray,
        sampleRateHz: Int = 44100,
        targetHz: Double = 220.0,
        bandLockEnabled: Boolean = true,
        bandHalfWidthHz: Double = 35.0,
    ): BesselAnalysisResult {
        if (samples.size < 512 || sampleRateHz <= 0) {
            return emptyResult(bandLockEnabled)
        }

        val gatedStart = detectPostTransientStart(samples, sampleRateHz)
        val frame = FloatArray(FFT_SIZE)
        val available = min(FFT_SIZE, samples.size - gatedStart)
        if (available < 256) return emptyResult(bandLockEnabled)

        var mean = 0.0
        for (i in 0 until available) {
            mean += samples[gatedStart + i]
        }
        mean /= available.toDouble()

        var energy = 0.0
        for (i in 0 until available) {
            val centered = samples[gatedStart + i].toDouble() - mean
            energy += centered * centered
            val hann = 0.5 * (1.0 - cos(2.0 * PI * i / (available - 1).coerceAtLeast(1)))
            frame[i] = (centered * hann).toFloat()
        }
        val rms = sqrt(energy / available.toDouble())
        if (rms < RMS_THRESHOLD) {
            return emptyResult(bandLockEnabled)
        }

        val magnitudes = computeFftMagnitudes(frame)
        val binHz = sampleRateHz.toDouble() / FFT_SIZE.toDouble()
        val minBin = max(2, (MIN_HZ / binHz).toInt())
        val maxBin = min(magnitudes.size - 3, (MAX_HZ / binHz).toInt())

        val candidates = collectTopPeaks(magnitudes, minBin, maxBin, binHz)
        if (candidates.isEmpty()) return emptyResult(bandLockEnabled)

        val strongest = candidates.first()
        val (fundamentalHz, lugEdgeHz) = separateBesselModes(
            candidates = candidates,
            strongestHz = strongest.first,
            frame = frame,
            sampleRateHz = sampleRateHz,
        )

        val lockedLow = max(MIN_HZ, targetHz - bandHalfWidthHz)
        val lockedHigh = min(MAX_HZ, targetHz + bandHalfWidthHz)
        val detectedHz = if (bandLockEnabled) {
            val inBand = candidates.firstOrNull { it.first in lockedLow..lockedHigh }?.first
            val seed = inBand ?: refineGoertzelRange(frame, sampleRateHz, lockedLow, lockedHigh, 0.5)
            refineGoertzel(frame, sampleRateHz, seed, spanHz = 2.0, stepHz = 0.05)
        } else {
            refineGoertzel(frame, sampleRateHz, lugEdgeHz, spanHz = 2.0, stepHz = 0.05)
        }

        val bandEnergy = goertzelMagnitude(frame, sampleRateHz, detectedHz)
        val totalPeakEnergy = strongest.second.coerceAtLeast(1e-6)
        val confidence = (bandEnergy / totalPeakEnergy).coerceIn(0.05, 1.0)
        val modeRatio = if (fundamentalHz > 1.0) lugEdgeHz / fundamentalHz else IDEAL_BESSEL_11_OVER_01

        return BesselAnalysisResult(
            fundamentalHz = fundamentalHz,
            lugEdgeHz = lugEdgeHz,
            detectedPitchHz = detectedHz,
            confidence = confidence,
            modeRatio = modeRatio,
            isSignalPresent = true,
            bandLocked = bandLockEnabled,
        )
    }

    /**
     * Synthesizes a realistic damped drum strike containing a short broadband transient
     * followed by circular-membrane (0,1) fundamental and (1,1) lug-edge modes.
     */
    fun synthesizeStrikePcm(
        fundamentalHz: Double,
        lugEdgeHz: Double,
        sampleRateHz: Int = 44100,
        durationSeconds: Double = 0.16,
        lugEdgeWeight: Double = 0.85,
        fundamentalWeight: Double = 0.45,
        includeTransientClick: Boolean = true,
    ): FloatArray {
        val count = (sampleRateHz * durationSeconds).toInt().coerceAtLeast(1024)
        val output = FloatArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRateHz.toDouble()
            val env01 = exp(-14.0 * t)
            val env11 = exp(-18.0 * t)
            val mode01 = fundamentalWeight * env01 * sin(2.0 * PI * fundamentalHz * t)
            val mode11 = lugEdgeWeight * env11 * sin(2.0 * PI * lugEdgeHz * t)
            val transient = if (includeTransientClick && t < 0.008) {
                0.7 * exp(-450.0 * t) * sin(2.0 * PI * 1450.0 * t)
            } else {
                0.0
            }
            output[i] = (mode01 + mode11 + transient).toFloat()
        }
        return output
    }

    private fun detectPostTransientStart(samples: FloatArray, sampleRateHz: Int): Int {
        var peakIndex = 0
        var peakAbs = 0f
        for (i in samples.indices) {
            val a = kotlin.math.abs(samples[i])
            if (a > peakAbs) {
                peakAbs = a
                peakIndex = i
            }
        }
        val skipSamples = (sampleRateHz * 0.012).toInt()
        val candidate = peakIndex + skipSamples
        return if (samples.size - candidate >= 1024) candidate else 0
    }

    private fun collectTopPeaks(
        magnitudes: DoubleArray,
        minBin: Int,
        maxBin: Int,
        binHz: Double,
    ): List<Pair<Double, Double>> {
        val peaks = mutableListOf<Pair<Double, Double>>()
        for (bin in minBin..maxBin) {
            val beta = magnitudes[bin]
            val alpha = magnitudes[bin - 1]
            val gamma = magnitudes[bin + 1]
            if (beta > alpha && beta >= gamma && beta > 0.0) {
                val denom = alpha - 2.0 * beta + gamma
                val delta = if (kotlin.math.abs(denom) > 1e-12) {
                    (0.5 * (alpha - gamma) / denom).coerceIn(-0.5, 0.5)
                } else {
                    0.0
                }
                val interpHz = (bin + delta) * binHz
                peaks.add(interpHz to beta)
            }
        }
        return peaks.sortedByDescending { it.second }.take(6)
    }

    private fun separateBesselModes(
        candidates: List<Pair<Double, Double>>,
        strongestHz: Double,
        frame: FloatArray,
        sampleRateHz: Int,
    ): Pair<Double, Double> {
        val orderedByFreq = candidates.sortedBy { it.first }
        for (low in orderedByFreq) {
            for (high in orderedByFreq) {
                if (high.first <= low.first) continue
                val ratio = high.first / low.first
                if (ratio in 1.42..1.78) {
                    val f01 = refineGoertzel(frame, sampleRateHz, low.first, 1.5, 0.05)
                    val f11 = refineGoertzel(frame, sampleRateHz, high.first, 1.5, 0.05)
                    return f01 to f11
                }
            }
        }
        val refined = refineGoertzel(frame, sampleRateHz, strongestHz, 1.5, 0.05)
        val est01 = (refined / IDEAL_BESSEL_11_OVER_01).coerceAtLeast(MIN_HZ)
        return est01 to refined
    }

    private fun refineGoertzelRange(
        frame: FloatArray,
        sampleRateHz: Int,
        lowHz: Double,
        highHz: Double,
        stepHz: Double,
    ): Double {
        var bestHz = (lowHz + highHz) / 2.0
        var bestMag = -1.0
        var f = lowHz
        while (f <= highHz + 1e-6) {
            val mag = goertzelMagnitude(frame, sampleRateHz, f)
            if (mag > bestMag) {
                bestMag = mag
                bestHz = f
            }
            f += stepHz
        }
        return bestHz
    }

    private fun refineGoertzel(
        frame: FloatArray,
        sampleRateHz: Int,
        centerHz: Double,
        spanHz: Double,
        stepHz: Double,
    ): Double {
        val low = max(MIN_HZ, centerHz - spanHz)
        val high = min(MAX_HZ, centerHz + spanHz)
        return refineGoertzelRange(frame, sampleRateHz, low, high, stepHz)
    }

    fun goertzelMagnitude(frame: FloatArray, sampleRateHz: Int, targetHz: Double): Double {
        val n = frame.size
        val omega = 2.0 * PI * targetHz / sampleRateHz.toDouble()
        val coeff = 2.0 * cos(omega)
        var sPrev = 0.0
        var sPrev2 = 0.0
        for (i in 0 until n) {
            val s = frame[i].toDouble() + coeff * sPrev - sPrev2
            sPrev2 = sPrev
            sPrev = s
        }
        val power = sPrev2 * sPrev2 + sPrev * sPrev - coeff * sPrev * sPrev2
        return sqrt(max(0.0, power))
    }

    private fun computeFftMagnitudes(input: FloatArray): DoubleArray {
        val n = input.size
        val real = DoubleArray(n) { input[it].toDouble() }
        val imag = DoubleArray(n)

        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = real[i]
                real[i] = real[j]
                real[j] = tr
            }
        }

        var len = 2
        while (len <= n) {
            val ang = -2.0 * PI / len.toDouble()
            val wLenCos = cos(ang)
            val wLenSin = sin(ang)
            var i = 0
            while (i < n) {
                var wCos = 1.0
                var wSin = 0.0
                val half = len shr 1
                for (k in 0 until half) {
                    val uR = real[i + k]
                    val uI = imag[i + k]
                    val vR = real[i + k + half] * wCos - imag[i + k + half] * wSin
                    val vI = real[i + k + half] * wSin + imag[i + k + half] * wCos
                    real[i + k] = uR + vR
                    imag[i + k] = uI + vI
                    real[i + k + half] = uR - vR
                    imag[i + k + half] = uI - vI
                    val nextCos = wCos * wLenCos - wSin * wLenSin
                    wSin = wCos * wLenSin + wSin * wLenCos
                    wCos = nextCos
                }
                i += len
            }
            len = len shl 1
        }

        val halfSize = n / 2
        return DoubleArray(halfSize) { idx ->
            sqrt(real[idx] * real[idx] + imag[idx] * imag[idx])
        }
    }

    private fun emptyResult(bandLockEnabled: Boolean) = BesselAnalysisResult(
        fundamentalHz = 0.0,
        lugEdgeHz = 0.0,
        detectedPitchHz = 0.0,
        confidence = 0.0,
        modeRatio = IDEAL_BESSEL_11_OVER_01,
        isSignalPresent = false,
        bandLocked = bandLockEnabled,
    )
}
