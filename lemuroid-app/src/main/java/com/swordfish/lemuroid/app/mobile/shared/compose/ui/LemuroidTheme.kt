package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.swordfish.lemuroid.app.utils.android.compose.CenterFocusedItemSpec
import com.swordfish.lemuroid.app.utils.android.settings.indexPreferenceState

const val THEME_KEY = "app_theme"
val THEME_VALUES = listOf("neon", "grid", "plain")
val THEME_NAMES = listOf("霓虹图标格", "封面网格墙", "无主题（原版）")

// ④ 霓虹图标格：深蓝黑底 + 青蓝发光
private val NeonScheme = darkColorScheme(
    primary = Color(0xFF7BE0D0),
    onPrimary = Color(0xFF00332F),
    primaryContainer = Color(0xFF1F4A46),
    onPrimaryContainer = Color(0xFFA8F2E4),
    secondary = Color(0xFF9CC9E8),
    onSecondary = Color(0xFF102A38),
    secondaryContainer = Color(0xFF23404F),
    onSecondaryContainer = Color(0xFFC8E6F6),
    background = Color(0xFF0D1418),
    onBackground = Color(0xFFE4EFF2),
    surface = Color(0xFF0D1418),
    onSurface = Color(0xFFE4EFF2),
    surfaceVariant = Color(0xFF1B2A31),
    onSurfaceVariant = Color(0xFFBDD1D8),
    surfaceContainerLow = Color(0xFF151F24),
    surfaceContainer = Color(0xFF19242A),
    surfaceContainerHigh = Color(0xFF223038),
    outline = Color(0xFF5A7C86),
)

// ② 封面网格墙：亮底 + 暖橙高亮，让彩色封面更跳
private val GridScheme = lightColorScheme(
    primary = Color(0xFFB44A1E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9C4),
    onPrimaryContainer = Color(0xFF4A1800),
    secondary = Color(0xFF6B5B4A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2E1D0),
    onSecondaryContainer = Color(0xFF2A1C10),
    background = Color(0xFFFBF6F0),
    onBackground = Color(0xFF241C16),
    surface = Color(0xFFFBF6F0),
    onSurface = Color(0xFF241C16),
    surfaceVariant = Color(0xFFF0E3D4),
    onSurfaceVariant = Color(0xFF4E4034),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF6EDE3),
    surfaceContainerHigh = Color(0xFFF0E4D6),
    outline = Color(0xFF9A8876),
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LemuroidTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val themeState = indexPreferenceState(
        key = THEME_KEY,
        default = "neon",
        values = THEME_VALUES,
    )

    val dynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colors = when (themeState.value) {
        0 -> NeonScheme
        1 -> GridScheme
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
        ) {
            content()
        }
    }
}
