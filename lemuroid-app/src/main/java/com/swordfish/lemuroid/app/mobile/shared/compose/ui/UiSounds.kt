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
 * 界面操作音（钢琴音版）。
 * 自合成 PCM：基频 + 多次谐波叠加、各自不同衰减，带极短击弦瞬态，
 * 听感接近钢琴单音而非纯电子"嘀"声。
 * 每次触发从固定音列里取下一个音循环播放；走通知流，不依赖系统触摸提示音开关。
 * 由 LemuroidTheme 在启动时 init 一次，接口 init/tap/confirm/launch 不变。
 */
object UiSounds {
    private const val SAMPLE_RATE = 44100
    private var appContext: Context? = null

    /** C 大调五声音阶，跨两个八度，循环取用。 */
    private val NOTES = doubleArrayOf(
        261.63, 293.66, 329.63, 392.00, 440.00,
        523.25, 587.33, 659.25, 783.99, 880.00,
    )
    private var cursor = 0

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    /** 一个钢琴音：谐波叠加 + 分谐波衰减 + 击弦瞬态。 */
    private fun pianoPcm(freq: Double, ms: Int, vol: Float): ShortArray {
        val n = SAMPLE_RATE * ms / 1000
        val pcm = ShortArray(n)
        val partials = doubleArrayOf(1.0, 0.50, 0.26, 0.13, 0.06)
        val decays = doubleArrayOf(3.4, 5.0, 7.2, 9.4, 12.0)
        val attack = (SAMPLE_RATE * 0.004).toInt().coerceAtLeast(1)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            var s = 0.0
            for (k in partials.indices) {
                s += partials[k] * sin(2.0 * PI * freq * (k + 1) * t) * exp(-t * decays[k])
            }
            s += 0.035 * sin(2.0 * PI * freq * 8.3 * t) * exp(-t * 30.0)
            val env = min(1.0, i.toDouble() / attack)
            pcm[i] = (s * env * vol * 0.42 * Short.MAX_VALUE)
                .toInt().coerceIn(-32768, 32767).toShort()
        }
        return pcm
    }

    @Synchronized
    private fun nextNote(): Double {
        val f = NOTES[cursor]
        cursor = (cursor + 1) % NOTES.size
        return f
    }

    /** 连续弹 count 个音，拼成一段静态音轨，播完自动释放。 */
    private fun play(count: Int, ms: Int, gap: Int, vol: Float) {
        if (appContext == null) return
        val notes = Array(count) { nextNote() }
        runCatching {
            val chunks = mutableListOf<ShortArray>()
            notes.forEachIndexed { i, f ->
                chunks.add(pianoPcm(f, ms, vol))
                if (i < notes.size - 1) chunks.add(ShortArray(SAMPLE_RATE * gap / 1000))
            }
            val total = chunks.sumOf { it.size }
            val data = ShortArray(total)
            var pos = 0
            for (c in chunks) { c.copyInto(data, pos); pos += c.size }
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

    fun tap() = play(1, 420, 0, 0.30f)          // 每次一个钢琴音，按音列循环
    fun confirm() = play(2, 360, 90, 0.30f)     // 确认弹连续两个音
    /** 进游戏不发声：点击音(tap)与确认音(confirm)保留钢琴循环，仅关掉启动音。 */
    fun launch() = Unit
}
