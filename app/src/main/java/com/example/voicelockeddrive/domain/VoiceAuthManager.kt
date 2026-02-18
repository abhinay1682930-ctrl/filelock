package com.example.voicelockeddrive.domain

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.*
import kotlin.math.abs

class VoiceAuthManager(
    private val onVoiceDetected: () -> Unit,
    private val onVoiceLost: () -> Unit
) {

    private val sampleRate = 16000
    private val bufferSize = AudioRecord.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )

    private var recorder: AudioRecord? = null
    private var job: Job? = null

    private var voiceFrames = 0
    private var unlocked = false

    fun startListening() {

        recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )

        recorder?.startRecording()

        job = CoroutineScope(Dispatchers.IO).launch {
            val buffer = ShortArray(bufferSize)

            while (isActive) {

                val read = recorder?.read(buffer, 0, buffer.size) ?: 0
                if (read <= 0) continue

                var sum = 0L
                for (i in 0 until read) {
                    sum += abs(buffer[i].toInt())
                }

                val amplitude = sum / read

                // 🔧 STRONGER threshold
                if (amplitude > 1200) {
                    voiceFrames++
                } else {
                    voiceFrames = 0
                    unlocked = false
                    withContext(Dispatchers.Main) {
                        onVoiceLost()
                    }
                }

                // ✅ require sustained voice ~1.5 sec
                if (voiceFrames > 15 && !unlocked) {
                    unlocked = true
                    withContext(Dispatchers.Main) {
                        onVoiceDetected()
                    }
                }

                delay(100)
            }
        }
    }

    fun stopListening() {
        job?.cancel()
        recorder?.stop()
        recorder?.release()
        recorder = null
    }
}