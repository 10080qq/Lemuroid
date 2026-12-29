package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.content.SharedPreferences
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalRippleThemeConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.swordfish.lemuroid.app.utils.android.compose.CenterFocusedItemSpec
import com.swordfish.lemuroid.lib.preferences.SharedPreferencesHelper

const val THEME_KEY = "app_theme"
val THEME_VALUES = listOf("neon", "grid", "plain")
val THEME_NAMES = listOf("经典主机", "星云壁纸", "无主题（原版）")

val LocalThemeIndex = staticCompositionLocalOf { 0 }

/** 程序化主机产品图类型：不需要任何图片文件，随选中的平台切换。 */
enum class ConsoleArt(
    val label: String,
    val year: String,
) {
    NDS("NINTENDO DS", "2004"),
    GBA("GAME BOY ADVANCE", "2001"),
    PSP("PlayStation Portable", "2004"),
    NES("Nintendo Entertainment System", "1983"),
    SNES("Super Nintendo", "1990"),
    GENESIS("SEGA GENESIS", "1988"),
    GB("GAME BOY", "1989"),
    GBC("GAME BOY COLOR", "1998"),
    N64("NINTENDO 64", "1996"),
    PSX("PlayStation", "1994"),
    ARCADE("ARCADE", "1978"),
    GENERIC("RETRO CONSOLE", ""),
    ;

    companion object {
        fun from(metaSystemName: String): ConsoleArt =
            when (metaSystemName.uppercase()) {
                "NDS" -> NDS
                "GBA" -> GBA
                "PSP" -> PSP
                "NES" -> NES
                "SNES" -> SNES
                "GENESIS", "SEGACD" -> GENESIS
                "GB" -> GB
                "GBC" -> GBC
                "N64" -> N64
                "PSX", "PS2" -> PSX
                "ARCADE", "FBNEO", "MAME2003PLUS" -> ARCADE
                else -> GENERIC
            }
    }
}

/** 当前选中的主机产品图；平台页点击时写入，主题背景随即重绘。 */
val LocalConsoleArt =
    staticCompositionLocalOf<MutableState<ConsoleArt>> {
        error("LocalConsoleArt is not provided")
    }

// 主题① 经典主机：复刻参考图 —— 炭灰底、白字、细横线、上下暗带
private val ClassicScheme = darkColorScheme(
    primary = Color(0xFFEDEDED),
    onPrimary = Color(0xFF1B1B1B),
    primaryContainer = Color(0xFF454545),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFB8C6C9),
    onSecondary = Color(0xFF1B1B1B),
    secondaryContainer = Color(0xFF3D4749),
    onSecondaryContainer = Color(0xFFE4F0F2),
    background = Color(0xFF383838),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xCC333333),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xB83E3E3E),
    onSurfaceVariant = Color(0xFFD8D8D8),
    surfaceContainerLow = Color(0xB32F2F2F),
    surfaceContainer = Color(0xC4363636),
    surfaceContainerHigh = Color(0xD9414141),
    outline = Color(0xFF8A8A8A),
)

// 主题② 星云壁纸：紫蓝渐变壁纸 + 冷白高亮
private val WallpaperScheme = darkColorScheme(
    primary = Color(0xFFC4B2FF),
    onPrimary = Color(0xFF241653),
    primaryContainer = Color(0xFF4A3A86),
    onPrimaryContainer = Color(0xFFEDE6FF),
    secondary = Color(0xFF8FD8F0),
    onSecondary = Color(0xFF0A2C3A),
    secondaryContainer = Color(0xFF2B4E68),
    onSecondaryContainer = Color(0xFFD5F1FF),
    background = Color(0xFF191340),
    onBackground = Color(0xFFF0EDFF),
    surface = Color(0xFF241C55),
    onSurface = Color(0xFFF0EDFF),
    surfaceVariant = Color(0xFF352A70),
    onSurfaceVariant = Color(0xFFDCD4FF),
    surfaceContainerLow = Color(0xFF201851),
    surfaceContainer = Color(0xFF281F60),
    surfaceContainerHigh = Color(0xFF332876),
    outline = Color(0xFF8E82C4),
)

// 全局字号放大一档
private val BigTypography = Typography(
    bodyLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    titleLarge = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    labelLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
)

/** 程序化背景：不需要任何图片文件，随主题与选中的主机一起切换。 */
@Composable
private fun ThemeBackdrop(index: Int) {
    val art = LocalConsoleArt.current.value
    Canvas(modifier = Modifier.fillMaxSize()) {
        when (index) {
            0 -> {
                // 纯炭灰平涂 + 上下纯黑带 + 两条细横线（复刻参考图）
                drawRect(color = Color(0xFF383838))
                val band = size.height * 0.09f
                drawRect(color = Color(0xFF000000), topLeft = Offset.Zero, size = Size(size.width, band))
                drawRect(
                    color = Color(0xFF000000),
                    topLeft = Offset(0f, size.height - band),
                    size = Size(size.width, band),
                )
                // 陈列区底部的环境光晕，让机器"落"在地面上
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(Color(0x22FFFFFF), Color(0x00FFFFFF)),
                        center = Offset(size.width * 0.50f, size.height * 0.74f),
                        radius = size.width * 0.34f,
                    ),
                    topLeft = Offset(size.width * 0.16f, size.height * 0.62f),
                    size = Size(size.width * 0.68f, size.height * 0.24f),
                )
                val lineColor = Color(0x66FFFFFF)
                listOf(0.365f, 0.635f).forEach { f ->
                    val y = size.height * f
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1.5f)
                }
                // 横向主机陈列：居中大图，左右相邻缩小
                val cy = size.height * 0.46f
                val order = ConsoleArt.entries
                val at = order.indexOf(art).coerceAtLeast(0)
                val prev = order[(at - 1 + order.size) % order.size]
                val next = order[(at + 1) % order.size]
                drawConsole(prev, size.width * 0.19f, cy, 0.46f, 0.42f)
                drawConsole(next, size.width * 0.81f, cy, 0.46f, 0.42f)
                drawConsole(art, size.width * 0.50f, cy, 1f, 1f)
                drawArtLabel(art, size.width * 0.50f, size.height * 0.82f)
            }
            1 -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF120C33), Color(0xFF2A1E63), Color(0xFF4B3A95), Color(0xFF1B1550))
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x55C4A8FF), Color(0x00C4A8FF)),
                        center = Offset(size.width * 0.24f, size.height * 0.28f),
                        radius = size.minDimension * 0.62f,
                    ),
                    center = Offset(size.width * 0.24f, size.height * 0.28f),
                    radius = size.minDimension * 0.62f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x447FD8F5), Color(0x007FD8F5)),
                        center = Offset(size.width * 0.82f, size.height * 0.74f),
                        radius = size.minDimension * 0.55f,
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.74f),
                    radius = size.minDimension * 0.55f,
                )
                val lineColor = Color(0x14FFFFFF)
                var x = 0f
                while (x < size.width) {
                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), 1f)
                    x += 64f
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1f)
                    y += 64f
                }
            }
        }
    }
}

/** 调亮（f>0）/ 调暗（f<0），用来生成塑料受光的亮面与暗面。 */
private fun shade(c: Color, f: Float): Color =
    if (f >= 0f) {
        Color(c.red + (1f - c.red) * f, c.green + (1f - c.green) * f, c.blue + (1f - c.blue) * f, c.alpha)
    } else {
        Color(c.red * (1f + f), c.green * (1f + f), c.blue * (1f + f), c.alpha)
    }

private data class ConsolePalette(
    val top: Color,
    val bottom: Co
