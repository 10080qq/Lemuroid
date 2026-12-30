package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.content.SharedPreferences
import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalRippleThemeConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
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
val THEME_NAMES = listOf("经典主机", "星云壁纸", "无主题（原版）")

val LocalThemeIndex = staticCompositionLocalOf { 0 }

/**
 * 主题组装层：配色/排版/精绘视觉系统全部来自 ConsoleArt.kt。
 * 这里只负责三件事：跟随设置切换主题、提供全局点击音效、绘制氛围背景。
 * 可交互的主机产品架在内容层（ConsoleShelf.kt），不会被本层吞掉触摸。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LemuroidTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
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
    val dynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colors = when (index) {
        0 -> ClassicScheme
        1 -> WallpaperScheme
        else -> when {
            dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
            dynamicColor && !darkTheme -> dynamicLightColorScheme(LocalContext.current)
            darkTheme -> darkColorScheme()
            else -> lightColorScheme()
        }
    }

    MaterialTheme(colorScheme = colors, typography = BigTypography) {
        CompositionLocalProvider(
            LocalRippleThemeConfiguration provides RippleDefaults.InsetFocusRingRippleThemeConfiguration,
            LocalBringIntoViewSpec provides CenterFocusedItemSpec,
            LocalThemeIndex provides index,
            LocalConsoleArt provides consoleArtState,
        ) {
            Box(
                modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.any { it.pressed && !it.previousPressed }) UiSounds.tap()
                        }
                    }
                }
            ) {
                ThemeBackdrop(index)
                content()
            }
        }
    }
}
