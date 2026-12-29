package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator

/**
 * 界面操作音。优先走系统音效通道（不受媒体音量影响），失败再回退 ToneGenerator。
 * 由 LemuroidTheme 在启动时 init 一次。
 */
object UiSounds {
    private var appContext: Context? = null
    private var fallbackTone: ToneGenerator? = null

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    private fun systemEffect(effect: Int): Boolean {
        val manager = appContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        return if (manager != null) {
            runCatching { manager.playSoundEffect(effect) }.isSuccess
        } else false
    }

    private fun tone(type: Int, durationMs: Int) {
        if (fallbackTone == null) {
            fallbackTone = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 70) }.getOrNull()
        }
        runCatching { fallbackTone?.startTone(type, durationMs) }
    }

    fun tap() {
        if (!systemEffect(AudioManager.FX_KEY_CLICK)) tone(ToneGenerator.TONE_PROP_BEEP, 55)
    }

    fun confirm() {
        if (!systemEffect(AudioManager.FX_KEYPRESS_RETURN)) tone(ToneGenerator.TONE_PROP_ACK, 90)
    }

    fun launch() {
        if (!systemEffect(AudioManager.FX_FOCUS_NAVIGATION_UP)) tone(ToneGenerator.TONE_PROP_PROMPT, 150)
    }
}
