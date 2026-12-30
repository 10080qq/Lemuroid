package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class ConsoleArt(
    val label: String,
    val year: String,
) {
    NES("Nintendo Entertainment System", "1983"),
    SNES("Super Nintendo", "1990"),
    GENESIS("SEGA GENESIS", "1988"),
    GB("GAME BOY", "1989"),
    GBC("GAME BOY COLOR", "1998"),
    GBA("GAME BOY ADVANCE", "2001"),
    N64("NINTENDO 64", "1996"),
    GCN("NINTENDO GAMECUBE", "2001"),
    SMS("SEGA MASTER SYSTEM", "1985"),
    PSP("PlayStation Portable", "2004"),
    NDS("NINTENDO DS", "2004"),
    GG("SEGA GAME GEAR", "1990"),
    ATARI2600("ATARI 2600", "1977"),
    PSX("PlayStation", "1994"),
    PS2("PlayStation 2", "2000"),
    ARCADE("ARCADE", "1978"),
    ATARI7800("ATARI 7800", "1986"),
    LYNX("ATARI LYNX", "1989"),
    PC_ENGINE("PC ENGINE", "1987"),
    NGP("NEO GEO POCKET", "1998"),
    WS("WONDERSWAN", "1999"),
    DOS("DOS PC", "1981"),
    NINTENDO_3DS("NINTENDO 3DS", "2011"),
    GENERIC("RETRO CONSOLE", ""),
    ;

    companion object {
        /** 产品架每台机器严格对应一个真实平台（MetaSystemID 的枚举名）。 */
        fun from(metaSystemName: String): ConsoleArt =
            when (metaSystemName.uppercase()) {
                "NES" -> NES
                "SNES" -> SNES
                "GENESIS", "SEGACD" -> GENESIS
                "GB" -> GB
                "GBC" -> GBC
                "GBA" -> GBA
                "N64" -> N64
                "GCN" -> GCN
                "SMS" -> SMS
                "PSP" -> PSP
                "NDS" -> NDS
                "GG" -> GG
                "ATARI2600" -> ATARI2600
                "PSX" -> PSX
                "PS2" -> PS2
                "ARCADE", "FBNEO", "MAME2003PLUS" -> ARCADE
                "ATARI7800" -> ATARI7800
                "LYNX" -> LYNX
                "PC_ENGINE" -> PC_ENGINE
                "NGP" -> NGP
                "WS" -> WS
                "DOS" -> DOS
                "NINTENDO_3DS" -> NINTENDO_3DS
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
internal val ClassicScheme = darkColorScheme(
    primary = Color(0xFFEDEDED),
    onPrimary = Color(0xFF1B1B1B),
    primaryContainer = Color(0xFF454545),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFB8C6C9),
    onSecondary = Color(0xFF1B1B1B),
    secondaryContainer = Color(0xFF3D4749),
    onSecondaryContainer = Color(0xFFE4F0F2),
    background = Color.Transparent,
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
internal val WallpaperScheme = darkColorScheme(
    primary = Color(0xFFC4B2FF),
    onPrimary = Color(0xFF241653),
    primaryContainer = Color(0xFF4A3A86),
    onPrimaryContainer = Color(0xFFEDE6FF),
    secondary = Color(0xFF8FD8F0),
    onSecondary = Color(0xFF0A2C3A),
    secondaryContainer = Color(0xFF2B4E68),
    onSecondaryContainer = Color(0xFFD5F1FF),
    background = Color.Transparent,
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
internal val BigTypography = Typography(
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
internal fun ThemeBackdrop(index: Int) {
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
                // 主机产品图交给内容层 ConsoleShelf 绘制，背景只保留氛围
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
internal fun shade(c: Color, f: Float): Color =
    if (f >= 0f) {
        Color(c.red + (1f - c.red) * f, c.green + (1f - c.green) * f, c.blue + (1f - c.blue) * f, c.alpha)
    } else {
        Color(c.red * (1f + f), c.green * (1f + f), c.blue * (1f + f), c.alpha)
    }

internal data class ConsolePalette(
    val top: Color,
    val bottom: Color,
    val edge: Color,
    val bevel: Color,
    val accent: Color,
    val screenTop: Color,
    val screenBottom: Color,
    val glossy: Boolean,
)

internal fun paletteOf(art: ConsoleArt): ConsolePalette =
    when (art) {
        ConsoleArt.NDS -> ConsolePalette(
            Color(0xFFFCFCF8), Color(0xFFC4C9CE), Color(0xFF7E858D), Color(0xFFFFFFFF),
            Color(0xFFB2B8C0), Color(0xFF26364A), Color(0xFF080E16), false,
        )
        ConsoleArt.GBA -> ConsolePalette(
            Color(0xFFA877EC), Color(0xFF4A2589), Color(0xFF2A1154), Color(0xFFE0C9FF),
            Color(0xFF7146B4), Color(0xFF2A3C52), Color(0xFF090E17), false,
        )
        ConsoleArt.PSP -> ConsolePalette(
            Color(0xFF4A4C54), Color(0xFF0D0D11), Color(0xFF000000), Color(0xFF9A9DA8),
            Color(0xFF6B6E78), Color(0xFF2C4260), Color(0xFF070B12), true,
        )
        ConsoleArt.GB, ConsoleArt.GBC -> ConsolePalette(
            Color(0xFFEFEBDC), Color(0xFFA8A390), Color(0xFF6E6B5C), Color(0xFFFFFFF4),
            Color(0xFF8E8B79), Color(0xFF93A884), Color(0xFF43503A), false,
        )
        ConsoleArt.GENESIS -> ConsolePalette(
            Color(0xFF45464C), Color(0xFF17171B), Color(0xFF08080A), Color(0xFF8C8E98),
            Color(0xFF303138), Color(0xFF20303F), Color(0xFF070B12), false,
        )
        ConsoleArt.NES, ConsoleArt.SNES -> ConsolePalette(
            Color(0xFFDCD9CE), Color(0xFFA19D90), Color(0xFF6B675D), Color(0xFFFFFFF6),
            Color(0xFF8B877B), Color(0xFF22303D), Color(0xFF080E16), false,
        )
        ConsoleArt.PSX -> ConsolePalette(
            Color(0xFFE6E6E1), Color(0xFFA9A9A4), Color(0xFF6D6D69), Color(0xFFFFFFFF),
            Color(0xFF8E8E8A), Color(0xFF22303D), Color(0xFF080E16), false,
        )
        ConsoleArt.GCN -> ConsolePalette(
            Color(0xFF6B4BC4), Color(0xFF342070), Color(0xFF1B1046), Color(0xFFBFA8FF),
            Color(0xFF4A32A0), Color(0xFF22303D), Color(0xFF080E16), false,
        )
        ConsoleArt.SMS, ConsoleArt.GG -> ConsolePalette(
            Color(0xFF3B3B40), Color(0xFF131316), Color(0xFF08080A), Color(0xFF8A8C94),
            Color(0xFF2A2A30), Color(0xFF22303D), Color(0xFF080E16), false,
        )
        ConsoleArt.ATARI2600, ConsoleArt.ATARI7800 -> ConsolePalette(
            Color(0xFF2A2823), Color(0xFF0E0D0B), Color(0xFF070706), Color(0xFF8C8672),
            Color(0xFF5A5343), Color(0xFF22303D), Color(0xFF080E16), false,
        )
        ConsoleArt.LYNX, ConsoleArt.NGP, ConsoleArt.WS -> ConsolePalette(
            Color(0xFFD8DCE0), Color(0xFF7A828C), Color(0xFF454B54), Color(0xFFFFFFFF),
            Color(0xFF9AA2AC), Color(0xFF2A3C52), Color(0xFF090E17), false,
        )
        ConsoleArt.PC_ENGINE -> ConsolePalette(
            Color(0xFFF4F3EE), Color(0xFFB8B8B2), Color(0xFF77776F), Color(0xFFFFFFFF),
            Color(0xFF9C9C96), Color(0xFF22303D), Color(0xFF080E16), false,
        )
        ConsoleArt.DOS -> ConsolePalette(
            Color(0xFFC9C6BC), Color(0xFF6E6C66), Color(0xFF41403B), Color(0xFFF2F0E8),
            Color(0xFF8D8B84), Color(0xFF1E3050), Color(0xFF070B12), false,
        )
        ConsoleArt.NINTENDO_3DS -> ConsolePalette(
            Color(0xFF2F6FD0), Color(0xFF123E86), Color(0xFF0A2350), Color(0xFF9CC6FF),
            Color(0xFF1E529F), Color(0xFF26364A), Color(0xFF080E16), true,
        )
        ConsoleArt.PS2 -> ConsolePalette(
            Color(0xFF2C2C32), Color(0xFF0B0B0E), Color(0xFF050507), Color(0xFF8E909A),
            Color(0xFF41424A), Color(0xFF22303D), Color(0xFF080E16), false,
        )
        else -> ConsolePalette(
            Color(0xFFB4B8BE), Color(0xFF5A6068), Color(0xFF333840), Color(0xFFE6EAF0),
            Color(0xFF767C86), Color(0xFF22303D), Color(0xFF080E16), false,
        )
    }
/** 接地软阴影：径向渐变椭圆。 */
internal fun DrawScope.groundShadow(cx: Float, y: Float, rx: Float, ry: Float, alpha: Float) {
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color(0x66000000), Color(0x00000000)),
            center = Offset(cx, y),
            radius = rx,
        ),
        topLeft = Offset(cx - rx, y - ry),
        size = Size(rx * 2f, ry * 2f),
        alpha = alpha,
    )
}

/** 机身：竖向渐变 + 外描边 + 顶部倒角高光 + 底部暗边。 */
internal fun DrawScope.shell(
    left: Float, top: Float, w: Float, h: Float, r: Float, p: ConsolePalette, alpha: Float,
) {
    drawRoundRect(
        Brush.verticalGradient(listOf(p.top, shade(p.top, -0.18f), p.bottom), top, top + h),
        Offset(left, top), Size(w, h), CornerRadius(r), alpha,
    )
    drawRoundRect(p.edge, Offset(left, top), Size(w, h), CornerRadius(r), style = Stroke(r * 0.16f), alpha = alpha * 0.85f)
    drawLine(
        shade(p.bevel, 0f).copy(alpha = 0.62f),
        Offset(left + r, top + r * 0.16f), Offset(left + w - r, top + r * 0.16f),
        maxOf(1.2f, r * 0.075f), alpha = alpha,
    )
    drawLine(
        shade(p.edge, 0.25f).copy(alpha = 0.55f),
        Offset(left + r, top + h - r * 0.16f), Offset(left + w - r, top + h - r * 0.16f),
        maxOf(1.2f, r * 0.075f), alpha = alpha,
    )
    if (p.glossy) {
        drawRoundRect(
            Brush.verticalGradient(
                listOf(Color(0x30FFFFFF), Color(0x00FFFFFF)), top, top + h * 0.42f,
            ),
            Offset(left + r * 0.2f, top + r * 0.2f),
            Size(w - r * 0.4f, h * 0.42f - r * 0.2f), CornerRadius(r * 0.8f), alpha,
        )
    }
}

/** 屏幕总成：外框、渐变玻璃、斜向反光、顶部高光。 */
internal fun DrawScope.screen(
    left: Float, top: Float, w: Float, h: Float, p: ConsolePalette, alpha: Float,
) {
    val inset = maxOf(2f, w * 0.018f)
    drawRoundRect(
        shade(p.edge, -0.35f), Offset(left - inset, top - inset),
        Size(w + inset * 2f, h + inset * 2f), CornerRadius(inset * 1.6f), alpha = alpha,
    )
    drawRoundRect(
        Brush.verticalGradient(listOf(p.screenTop, p.screenBottom), top, top + h),
        Offset(left, top), Size(w, h), CornerRadius(inset), alpha,
    )
    // 玻璃斜向反光
    val g = Path().apply {
        moveTo(left + w * 0.10f, top)
        lineTo(left + w * 0.46f, top)
        lineTo(left + w * 0.20f, top + h)
        lineTo(left, top + h)
        close()
    }
    drawPath(g, Color(0x14FFFFFF), alpha)
    val g2 = Path().apply {
        moveTo(left + w * 0.56f, top)
        lineTo(left + w * 0.66f, top)
        lineTo(left + w * 0.40f, top + h)
        lineTo(left + w * 0.30f, top + h)
        close()
    }
    drawPath(g2, Color(0x0CFFFFFF), alpha)
    drawLine(
        Color(0x33FFFFFF), Offset(left + inset, top + inset),
        Offset(left + w - inset, top + inset), maxOf(1f, w * 0.006f), alpha = alpha,
    )
}

/** 立体圆键：径向渐变 + 高光点 + 暗环。 */
internal fun DrawScope.button(cx: Float, cy: Float, r: Float, p: ConsolePalette, alpha: Float, tint: Color = p.accent) {
    drawCircle(shade(p.edge, -0.25f), r * 1.14f, Offset(cx, cy), alpha)
    drawCircle(
        Brush.radialGradient(
            listOf(shade(tint, 0.42f), tint, shade(tint, -0.42f)),
            center = Offset(cx - r * 0.25f, cy - r * 0.30f), radius = r * 1.5f,
        ),
        r, Offset(cx, cy), alpha,
    )
    drawCircle(Color(0x55FFFFFF), r * 0.30f, Offset(cx - r * 0.28f, cy - r * 0.34f), alpha)
}

/** 十字方向键。 */
internal fun DrawScope.dpad(cx: Float, cy: Float, r: Float, p: ConsolePalette, alpha: Float) {
    val t = r * 0.42f
    val dark = shade(p.accent, -0.52f)
    drawRoundRect(dark, Offset(cx - t, cy - r), Size(t * 2f, r * 2f), CornerRadius(t * 0.35f), alpha = alpha)
    drawRoundRect(dark, Offset(cx - r, cy - t), Size(r * 2f, t * 2f), CornerRadius(t * 0.35f), alpha = alpha)
    drawRoundRect(
        Brush.verticalGradient(listOf(shade(p.accent, 0.30f), shade(p.accent, -0.30f)), cy - r, cy + r),
        Offset(cx - t * 0.78f, cy - r * 0.78f), Size(t * 1.56f, r * 1.56f),
        CornerRadius(t * 0.3f), alpha,
    )
    drawLine(Color(0x33FFFFFF), Offset(cx - t * 0.6f, cy - t * 0.4f), Offset(cx + t * 0.6f, cy - t * 0.4f), 1.2f, alpha = alpha)
}

/** 扬声器孔阵列。 */
internal fun DrawScope.speaker(cx: Float, cy: Float, r: Float, count: Int, p: ConsolePalette, alpha: Float) {
    val step = r * 2.6f
    val start = cx - step * (count - 1) / 2f
    repeat(count) { i ->
        drawCircle(shade(p.edge, -0.45f), r, Offset(start + i * step, cy + i * r * 0.28f), alpha)
        drawCircle(shade(p.bevel, -0.1f).copy(alpha = 0.28f), r * 0.55f,
            Offset(start + i * step - r * 0.2f, cy + i * r * 0.28f - r * 0.2f), alpha)
    }
}

internal fun DrawScope.capsule(cx: Float, cy: Float, w: Float, h: Float, p: ConsolePalette, alpha: Float) {
    drawRoundRect(
        Brush.verticalGradient(listOf(shade(p.accent, 0.20f), shade(p.accent, -0.40f)), cy, cy + h),
        Offset(cx - w / 2f, cy), Size(w, h), CornerRadius(h / 2f), alpha,
    )
    drawLine(Color(0x33FFFFFF), Offset(cx - w * 0.35f, cy + h * 0.22f),
        Offset(cx + w * 0.35f, cy + h * 0.22f), 1f, alpha = alpha)
}
/** 程序化主机产品图：分层渐变、描边、倒角、玻璃反光、立体按键、接地阴影。 */
internal fun DrawScope.drawConsole(
    art: ConsoleArt,
    cx: Float,
    cy: Float,
    scale: Float,
    alpha: Float,
) {
    val u = size.minDimension * 0.20f * scale
    val p = paletteOf(art)
    val cr = CornerRadius(u * 0.10f)

    when (art) {
        ConsoleArt.NDS -> {
            val w = u * 1.05f
            val h = u * 0.82f
            val gap = h * 0.12f
            groundShadow(cx, cy + h * 1.12f, w * 0.72f, u * 0.13f, alpha)
            // 上盖
            shell(cx - w / 2f, cy - h - gap / 2f, w, h, cr.x, p, alpha)
            screen(cx - w * 0.40f, cy - h - gap / 2f + h * 0.16f, w * 0.80f, h * 0.62f, p, alpha)
            drawCircle(Color(0x889AA8B4), u * 0.012f, Offset(cx, cy - h - gap / 2f + h * 0.07f), alpha)
            // 铰链
            drawRoundRect(
                Brush.verticalGradient(listOf(shade(p.accent, 0.45f), p.accent, shade(p.accent, -0.45f)),
                    cy - gap / 2f, cy + gap / 2f),
                Offset(cx - w * 0.46f, cy - gap / 2f), Size(w * 0.92f, gap), CornerRadius(gap * 0.4f), alpha,
            )
            drawCircle(shade(p.accent, -0.40f), gap * 0.42f, Offset(cx - w * 0.46f, cy), alpha)
            drawCircle(shade(p.accent, -0.40f), gap * 0.42f, Offset(cx + w * 0.46f, cy), alpha)
            // 下盖
            shell(cx - w / 2f, cy + gap / 2f, w, h, cr.x, p, alpha)
            screen(cx - w * 0.36f, cy + gap / 2f + h * 0.10f, w * 0.72f, h * 0.44f, p, alpha)
            dpad(cx - w * 0.30f, cy + gap / 2f + h * 0.70f, u * 0.070f, p, alpha)
            val br = u * 0.036f
            button(cx + w * 0.30f, cy + gap / 2f + h * 0.62f, br, p, alpha)
            button(cx + w * 0.40f, cy + gap / 2f + h * 0.70f, br, p, alpha)
            button(cx + w * 0.30f, cy + gap / 2f + h * 0.78f, br, p, alpha)
            button(cx + w * 0.20f, cy + gap / 2f + h * 0.70f, br, p, alpha)
            capsule(cx - u * 0.02f, cy + gap / 2f + h * 0.90f, u * 0.075f, u * 0.020f, p, alpha)
            capsule(cx + u * 0.10f, cy + gap / 2f + h * 0.90f, u * 0.075f, u * 0.020f, p, alpha)
        }
        ConsoleArt.PSP -> {
            val w = u * 1.75f
            val h = u * 0.80f
            val left = cx - w / 2f
            val top = cy - h / 2f
            groundShadow(cx, top + h + u * 0.05f, w * 0.58f, u * 0.11f, alpha)
            shell(left, top, w, h, u * 0.24f, p, alpha)
            // 肩键暗示
            drawLine(shade(p.bevel, -0.15f), Offset(left + w * 0.16f, top + u * 0.012f),
                Offset(left + w * 0.36f, top + u * 0.012f), u * 0.018f, alpha = alpha * 0.8f)
            drawLine(shade(p.bevel, -0.15f), Offset(left + w * 0.64f, top + u * 0.012f),
                Offset(left + w * 0.84f, top + u * 0.012f), u * 0.018f, alpha = alpha * 0.8f)
            screen(cx - w * 0.32f, top + h * 0.16f, w * 0.64f, h * 0.68f, p, alpha)
            // 左：十字键 + 摇杆
            dpad(left + w * 0.115f, cy + h * 0.06f, u * 0.082f, p, alpha)
            button(left + w * 0.115f, cy - h * 0.28f, u * 0.045f, p, alpha, shade(p.accent, -0.12f))
            // 右：△○×□ 菱形
            val br = u * 0.040f
            val bx = left + w * 0.885f
            button(bx, cy - h * 0.26f, br, p, alpha, Color(0xFF8FB6C9))
            button(bx + u * 0.085f, cy + h * 0.02f, br, p, alpha, Color(0xFFC79A9A))
            button(bx, cy + h * 0.30f, br, p, alpha, Color(0xFF9FBBA0))
            button(bx - u * 0.085f, cy + h * 0.02f, br, p, alpha, Color(0xFFC0B39A))
            capsule(left + w * 0.42f, top + h - u * 0.055f, u * 0.090f, u * 0.016f, p, alpha)
            capsule(left + w * 0.58f, top + h - u * 0.055f, u * 0.090f, u * 0.016f, p, alpha)
            speaker(cx, top + h - u * 0.018f, u * 0.008f, 6, p, alpha)
        }
        else -> {
            val w = u * 1.20f
            val h = u * 0.95f
            val left = cx - w / 2f
            val top = cy - h / 2f
            groundShadow(cx, top + h + u * 0.05f, w * 0.62f, u * 0.12f, alpha)
            shell(left, top, w, h, cr.x, p, alpha)
            screen(cx - w * 0.28f, top + h * 0.14f, w * 0.56f, h * 0.50f, p, alpha)
            dpad(left + w * 0.17f, top + h * 0.72f, u * 0.075f, p, alpha)
            button(left + w * 0.83f, top + h * 0.66f, u * 0.045f, p, alpha)
            button(left + w * 0.92f, top + h * 0.78f, u * 0.045f, p, alpha)
            capsule(cx, top + h * 0.82f, u * 0.10f, u * 0.018f, p, alpha)
            speaker(cx + w * 0.14f, top + h - u * 0.055f, u * 0.010f, 5, p, alpha)
        }
    }
}

internal fun DrawScope.drawArtLabel(art: ConsoleArt, cx: Float, cy: Float) {
    val canvas = drawContext.canvas.nativeCanvas
    val name = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = size.minDimension * 0.032f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
        setShadowLayer(6f, 0f, 2f, android.graphics.Color.argb(140, 0, 0, 0))
    }
    val year = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = size.minDimension * 0.022f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
        setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(120, 0, 0, 0))
    }
    canvas.drawText(art.label, cx, cy, name)
    if (art.year.isNotEmpty()) canvas.drawText(art.year, cx, cy + size.minDimension * 0.05f, year)
}

/**
 * 单台主机产品图的可复用绘制组件。
 * 产品架、主题氛围层、平台页共用同一套精绘逻辑，保证全软件质感一致。
 */
@Composable
internal fun ConsoleCanvas(
    modifier: Modifier = Modifier,
    art: ConsoleArt,
    scale: Float = 1f,
    alpha: Float = 1f,
    showLabel: Boolean = false,
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.46f
        drawConsole(art, cx, cy, scale, alpha)
        if (showLabel) drawArtLabel(art, cx, size.height * 0.82f)
    }
}
