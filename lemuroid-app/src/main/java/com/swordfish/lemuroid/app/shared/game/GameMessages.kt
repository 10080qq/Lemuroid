package com.swordfish.lemuroid.app.shared.game

import android.content.Context
import com.swordfish.lemuroid.lib.game.GameLoaderError
import com.swordfish.libretrodroid.session.LibretroDroidSession

/**
 * 启动失败的中文原因。
 * 街机额外给出能照着改的排错指引：BIOS 放哪、ROM 集版本怎么配。
 */
internal object GameMessages {
    fun sessionError(errorCode: Int): GameLoaderError =
        when (errorCode) {
            LibretroDroidSession.ERROR_GL_NOT_COMPATIBLE -> GameLoaderError.GLIncompatible
            LibretroDroidSession.ERROR_LOAD_GAME -> GameLoaderError.LoadGame
            LibretroDroidSession.ERROR_LOAD_LIBRARY -> GameLoaderError.LoadCore
            else -> GameLoaderError.Generic
        }

    fun gameErrorMessage(
        context: Context,
        error: GameLoaderError,
    ): String {
        val reason =
            when (error) {
                GameLoaderError.GLIncompatible -> "设备图形接口不兼容，无法启动核心"
                GameLoaderError.Generic -> "启动失败，原因未明确"
                GameLoaderError.LoadCore -> "核心加载失败"
                GameLoaderError.LoadGame -> "游戏加载失败"
                GameLoaderError.Saves -> "存档读取失败"
                GameLoaderError.UnsupportedArchitecture -> "当前机型架构不支持这个核心"
                is GameLoaderError.MissingBiosFiles ->
                    "缺少 BIOS 文件：${error.missingFiles.joinToString("、")}"
            }

        val hint =
            when (error) {
                is GameLoaderError.MissingBiosFiles ->
                    "\n请把同版 BIOS 放进游戏所在的同一个文件夹（不要解压、不要改名），再重新扫描。"
                GameLoaderError.LoadGame ->
                    "\n街机常见原因：ROM 集版本与核心不匹配（FBNeo 用现行集，MAME2003Plus 用 0.78 集）；" +
                        "zip 不要解压、不要改名；缺 neogeo.zip 时先补齐。"
                GameLoaderError.LoadCore -> "\n请确认 ROM 目录里放的是该平台支持的文件格式。"
                GameLoaderError.UnsupportedArchitecture -> "\n本包只包含 arm64-v8a / armeabi-v7a 两种架构的核心。"
                else -> ""
            }

        return reason + hint
    }
}
