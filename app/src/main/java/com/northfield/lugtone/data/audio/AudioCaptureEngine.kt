package com.northfield.lugtone.data.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.northfield.lugtone.domain.dsp.BesselModeAnalyzer
import com.northfield.lugtone.domain.model.BesselAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

/**
 * Streams volatile PCM frames from AudioRecord directly into BesselModeAnalyzer.
 * Audio frames are never persisted or transmitted off-device.
 */
class AudioCaptureEngine {

    @SuppressLint("MissingPermission")
    fun observePitch(
        sampleRateHz: Int = 44100,
        targetHzProvider: () -> Double,
        bandLockProvider: () -> Boolean,
        bandWidthProvider: () -> Double,
    ): Flow<BesselAnalysisResult> = flow {
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRateHz,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuf <= 0) return@flow

        val frameSamples = 4096
        val bufferBytes = maxOf(minBuf, frameSamples * 2)
        val recorder = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.UNPROCESSED,
                sampleRateHz,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferBytes,
            )
        }.getOrElse {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRateHz,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferBytes,
            )
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return@flow
        }

        val shortBuf = ShortArray(frameSamples)
        val floatBuf = FloatArray(frameSamples)
        try {
            recorder.startRecording()
            while (currentCoroutineContext().isActive) {
                val read = recorder.read(shortBuf, 0, frameSamples)
                if (read > 512) {
                    for (i in 0 until read) {
                        floatBuf[i] = shortBuf[i] / 32768f
                    }
                    val result = BesselModeAnalyzer.analyzePcm(
                        samples = if (read == frameSamples) floatBuf else floatBuf.copyOf(read),
                        sampleRateHz = sampleRateHz,
                        targetHz = targetHzProvider(),
                        bandLockEnabled = bandLockProvider(),
                        bandHalfWidthHz = bandWidthProvider(),
                    )
                    emit(result)
                }
            }
        } finally {
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
        }
    }.flowOn(Dispatchers.Default)
}
