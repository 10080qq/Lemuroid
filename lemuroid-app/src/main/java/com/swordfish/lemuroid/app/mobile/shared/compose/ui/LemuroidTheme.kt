package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalRippleThemeConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.swordfish.lemuroid.app.utils.android.compose.CenterFocusedItemSpec
import com.swordfish.lemuroid.lib.preferences.SharedPreferencesHelper

const val THEME_KEY = "app_theme"
val THEME_VALUES = listOf("neon", "grid", "plain")
val THEME_NAMES = listOf("晨雾白", "奶油杏", "薄荷青")

val LocalThemeIndex = staticCompositionLocalOf { 0 }

/** 从 Compose 的 LocalContext 逐层解包到宿主 Activity。 */
private fun Context.unwrapActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/** 游戏界面（BaseGameActivity 及其子类）整层不挂全局点击音。 */
private fun isGameScreen(activity: Activity?): Boolean {
    var clazz: Class<*>? = activity?.javaClass
    while (clazz != null) {
        if (clazz.name == "com.swordfish.lemuroid.app.shared.game.BaseGameActivity") return true
        clazz = clazz.superclass
    }
    return false
}

/**
 * 主题组装层：三套浅色明亮配色与排版全部来自 ConsoleArt.kt。
 * 只负责跟随设置切换主题、提供全局点击音效、绘制明亮精绘氛围背景。
 * 可交互的主机产品架在内容层（ConsoleShelf.kt），不会被本层吞掉触摸。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LemuroidTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val inGame = isGameScreen(context.unwrapActivity())
    UiSounds.init(context)
    val prefs = remember { SharedPreferencesHelper.getSharedPreferences(context) }

    fun currentIndex(): Int {
        val stored = prefs.getString(THEME_KEY, THEME_VALUES[0]) ?: THEME_VALUES[0]
        return THEME_VALUES.indexOf(stored).takeIf { it >= 0 } ?: 0
    }

    val indexState = remember { mutableStateOf(currentIndex()) }

    DisposableEffect(prefs) {
        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener { _: SharedPreferences, key: String? ->
                if (key == THEME_KEY) {
                    indexState.value = currentIndex()
                }
            }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val index = indexState.value
    val consoleArtState = remember { mutableStateOf(ConsoleArt.NDS) }
    val colors = when (index) {
        0 -> PearlScheme
        1 -> CreamScheme
        else -> MintScheme
    }

    MaterialTheme(colorScheme = colors, typography = BigTypography) {
        CompositionLocalProvider(
            LocalRippleThemeConfiguration provides RippleDefaults.InsetFocusRingRippleThemeConfiguration,
            LocalBringIntoViewSpec provides CenterFocusedItemSpec,
            LocalThemeIndex provides index,
            LocalConsoleArt provides consoleArtState,
        ) {
            val boxModifier = if (inGame) {
                Modifier.fillMaxSize()
            } else {
                Modifier.fillMaxSize().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.any { it.pressed && !it.previousPressed }) UiSounds.tap()
                        }
                    }
                }
            }
            Box(modifier = boxModifier) {
                ThemeBackdrop(index)
                content()
            }
        }
    }
}
