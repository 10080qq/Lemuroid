package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.content.SharedPreferences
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.swordfish.lemuroid.app.utils.android.compose.CenterFocusedItemSpec
import com.swordfish.lemuroid.common.preferences.SharedPreferencesHelper

const val THEME_KEY = "app_theme"
val THEME_VALUES = listOf("neon", "grid", "plain")
val THEME_NAMES = listOf("经典主机", "星云壁纸", "无主题（原版）")

val LocalThemeIndex = staticCompositionLocalOf { 0 }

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
    background = Color(0xFF2B2B2B),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF333333),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF3E3E3E),
    onSurfaceVariant = Color(0xFFD8D8D8),
    surfaceContainerLow = Color(0xFF2F2F2F),
    surfaceContainer = Color(0xFF363636),
    surfaceContainerHigh = Color(0xFF414141),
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

/** 程序化背景：不需要任何图片文件，随主题一起切换。 */
@Composable
private fun ThemeBackdrop(index: Int) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        when (index) {
            0 -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF1C1C1C), Color(0xFF2B2B2B), Color(0xFF363636), Color(0xFF2E2E2E))
                    )
                )
                val band = size.height * 0.09f
                drawRect(color = Color(0xFF000000), topLeft = Offset.Zero, size = Size(size.width, band))
                drawRect(
                    color = Color(0xFF000000),
                    topLeft = Offset(0f, size.height - band),
                    size = Size(size.width, band),
                )
                val lineColor = Color(0x44FFFFFF)
                listOf(0.365f, 0.635f).forEach { f ->
                    val y = size.height * f
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1.5f)
                }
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LemuroidTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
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
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                ThemeBackdrop(index)
                content()
            }
        }
    }
}
