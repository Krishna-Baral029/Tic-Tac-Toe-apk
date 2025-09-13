package com.krishna.myapplication.tictactoe

import android.content.Context
import android.media.ToneGenerator
import android.media.AudioManager

class SoundManager(private val context: Context) {
    private var toneGenerator: ToneGenerator? = null

    fun initialize() {
        toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, ToneGenerator.MAX_VOLUME)
    }

    fun playMoveSound() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
    }

    fun playWinSound() {
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
    }

    fun playDrawSound() {
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 300)
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}