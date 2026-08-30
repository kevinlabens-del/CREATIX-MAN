package com.creatix.man.render

import android.media.AudioManager
import android.media.ToneGenerator

class RetroSoundPlayer {
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 48)

    fun play(cue: String) {
        val tone = when (cue) {
            "hello" -> ToneGenerator.TONE_PROP_ACK
            "impact" -> ToneGenerator.TONE_PROP_NACK
            "retro_error" -> ToneGenerator.TONE_SUP_ERROR
            "pixel" -> ToneGenerator.TONE_DTMF_8
            "rope" -> ToneGenerator.TONE_DTMF_2
            "jump" -> ToneGenerator.TONE_PROP_PROMPT
            "zap" -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
            "victory" -> ToneGenerator.TONE_PROP_ACK
            "pop" -> ToneGenerator.TONE_PROP_BEEP2
            else -> ToneGenerator.TONE_PROP_BEEP
        }
        val durationMs = when (cue) {
            "retro_error" -> 260
            "victory" -> 320
            "zap" -> 190
            else -> 120
        }
        toneGenerator.startTone(tone, durationMs)
    }

    fun release() {
        toneGenerator.release()
    }
}
