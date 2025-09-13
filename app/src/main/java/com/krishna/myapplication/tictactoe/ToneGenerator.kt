package com.krishna.myapplication.tictactoe

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.sin

class ToneGenerator {
    companion object {
        private const val SAMPLE_RATE = 44100
        private const val DURATION_MS = 200

        fun playTone(context: Context, frequency: Int, durationMs: Int = DURATION_MS) {
            try {
                val numSamples = SAMPLE_RATE * durationMs / 1000
                val samples = ShortArray(numSamples)
                val amplitude = Short.MAX_VALUE / 4

                for (i in 0 until numSamples) {
                    samples[i] = (amplitude * sin(2 * Math.PI * i / (SAMPLE_RATE / frequency))).toInt().toShort()
                }

                val audioTrack = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    numSamples * 2,
                    AudioTrack.MODE_STATIC
                )

                audioTrack.write(samples, 0, numSamples)
                audioTrack.play()

                // Release resources after playing
                Thread {
                    Thread.sleep(durationMs.toLong())
                    audioTrack.release()
                }.start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}