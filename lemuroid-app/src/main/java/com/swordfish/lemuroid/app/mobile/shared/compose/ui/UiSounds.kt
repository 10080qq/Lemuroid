package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator

/**
 * 界面操作音。自己发声，不依赖系统"触摸提示音"开关（国产 ROM 常默认关闭）。
 * 走通知流、满音量，避免被媒体音量或游戏音频焦点掐掉。
 * 由 LemuroidTheme 在启动时 init 一次。
 */
object UiSounds {
    private var appContext: Context? = null
    private var toneGenerator: ToneGenerator? = null

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    private fun tone(type: Int, durationMs: Int) {
        if (appContext == null) return
        if (toneGenerator == null) {
            toneGenerator = runCatching {
                ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
            }.getOrNull()
        }
        runCatching { toneGenerator?.startTone(type, durationMs) }
    }

    fun tap() = tone(ToneGenerator.TONE_PROP_BEEP, 55)

    fun confirm() = tone(ToneGenerator.TONE_PROP_ACK, 90)

    fun launch() = tone(ToneGenerator.TONE_PROP_PROMPT, 150)
}
