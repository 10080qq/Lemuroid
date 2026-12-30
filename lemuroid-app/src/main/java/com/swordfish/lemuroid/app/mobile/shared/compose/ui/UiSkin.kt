package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * 全软件统一的精绘质感参数。
 * 卡片、按钮、标题栏、对话框共用这一套：珠光渐变、倒角高光、玻璃斜反光、软阴影、描边圆角。
 * 不改容器底色与封面图，避免把白字压在白底上。
 */
internal object UiSkin {
    val CardShape = RoundedCornerShape(18.dp)
    val BarShape = RoundedCornerShape(0.dp)

    private val PearlTop = Color(0xFFFFFFFF)
    private val PearlBottom = Color(0xFFB9BFC6)
    private val Edge = Color(0xFF70777F)
    private val Bevel = Color(0xFFFFFFFF)
    private val Glass = Color(0x14FFFFFF)

    /** 面板底：竖向珠光渐变 + 外描边 + 顶部倒角高光 + 底部暗边 + 两道玻璃斜反光。 */
    fun DrawScope.panel(corner: Float = 18f, alpha: Float = 1f) {
        val w = size.width
        val h = size.height
        val r = CornerRadius(corner)
        drawRoundRect(
            Brush.verticalGradient(listOf(PearlTop, PearlBottom), 0f, h),
            Offset.Zero, Size(w, h), r, alpha = alpha * 0.16f,
        )
        drawRoundRect(Edge, Offset.Zero, Size(w, h), r, style = Stroke(2f), alpha = alpha * 0.65f)
        drawLine(
            Bevel.copy(alpha = 0.62f),
            Offset(corner, 1.5f), Offset(w - corner, 1.5f), 2f, alpha = alpha,
        )
        drawLine(
            Color(0xFF3A3F45).copy(alpha = 0.45f),
            Offset(corner, h - 1.5f), Offset(w - corner, h - 1.5f), 2f, alpha = alpha,
        )
        val g = Path().apply {
            moveTo(w * 0.08f, 0f)
            lineTo(w * 0.40f, 0f)
            lineTo(w * 0.18f, h)
            lineTo(0f, h)
            close()
        }
        drawPath(g, Glass, alpha = alpha)
    }

    /** 面板外的接地软阴影，制造浮起的产品感。 */
    fun DrawScope.ground(rx: Float, ry: Float, alpha: Float = 1f) {
        val cx = size.width * 0.5f
        val y = size.height
        drawOval(
            Brush.radialGradient(listOf(Color(0x66000000), Color(0x00000000)), Offset(cx, y), rx),
            Offset(cx - rx, y - ry), Size(rx * 2f, ry * 2f), alpha = alpha,
        )
    }
}

/** 卡片/面板统一质感：接地阴影 + 珠光面板层。 */
internal fun Modifier.skinPanel(cornerDp: Float = 18f): Modifier =
    this.drawBehind {
        with(UiSkin) {
            ground(size.width * 0.42f, 14f, 0.7f)
            panel(cornerDp.dp.toPx())
        }
    }

/** 标题栏统一质感：底部软阴影 + 细分隔线 + 珠光描边。 */
internal fun Modifier.skinTopBar(): Modifier =
    this.drawBehind {
        with(UiSkin) {
            panel(0f, 0.5f)
        }
        drawLine(
            Color(0x88FFFFFF),
            Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), 1.5f,
        )
    }
