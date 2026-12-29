package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.media.AudioManager
import android.media.ToneGenerator

object UiSounds {
    private val tone by lazy { ToneGenerator(AudioManager.STREAM_MUSIC, 70) }

    fun tap() = tone.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
    fun confirm() = tone.startTone(ToneGenerator.TONE_PROP_ACK, 90)
    fun launch() = tone.startTone(ToneGenerator.TONE_PROP_PROMPT, 150)
}
