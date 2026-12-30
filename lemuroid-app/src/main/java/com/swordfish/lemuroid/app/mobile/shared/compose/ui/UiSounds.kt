package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * 界面操作音（柔和双音版）。
 * 自己合成 PCM 短音，不依赖系统"触摸提示音"开关（国产 ROM 常默认关闭）。
 * 走通知流、正弦波 + 淡入 + 快速衰减包络，低→高两声，柔和不刺耳。
 * 由 LemuroidTheme 在启动时 init 一次。
 */
object UiSounds {
    private const val SAMPLE_RATE = 44100
    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    /** 生成一声正弦短音：频率 freq、时长 ms、音量 vol，带淡入与指数衰减。 */
    private fun tonePcm(freq: Double, ms: Int, vol: Float): ShortArray {
        val n = SAMPLE_RATE * ms / 1000
        val pcm = ShortArray(n)
        val attack = (SAMPLE_RATE * 0.008).toInt().coerceAtLeast(1)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = min(1.0, i.toDouble() / attack) * exp(-t * 14.0)
            val s = sin(2.0 * PI * freq * t) * env * vol
            pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
        }
        return pcm
    }

    /** 低→高两声，间隔 gap ms，播完自动释放音轨。 */
    private fun dual(low: Double, high: Double, ms: Int, gap: Int, vol: Float) {
        if (appContext == null) return
        runCatching {
            val a = tonePcm(low, ms, vol)
            val b = tonePcm(high, ms, vol * 0.9f)
            val silence = ShortArray(SAMPLE_RATE * gap / 1000)
            val data = a + silence + b
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(data.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.setVolume(AudioTrack.getMaxVolume())
            track.write(data, 0, data.size)
            track.setNotificationMarkerPosition(data.size)
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(t: AudioTrack?) { runCatching { t?.release() } }
                override fun onPeriodicNotification(t: AudioTrack?) = Unit
            })
            track.play()
        }
    }

    fun tap() = dual(523.25, 659.25, 70, 35, 0.22f)      // C5→E5，轻点
    fun confirm() = dual(587.33, 880.0, 85, 40, 0.24f)  // D5→A5，确认
    fun launch() = dual(392.0, 587.33, 110, 55, 0.26f)  // G4→D5，启动，稍长
}
