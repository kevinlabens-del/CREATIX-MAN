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
            else -> ToneGenerator.TONE_PROP_BEEP
        }
        toneGenerator.startTone(tone, if (cue == "retro_error") 260 else 120)
    }

    fun release() {
        toneGenerator.release()
    }
}
