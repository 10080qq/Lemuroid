package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.systems.MetaSystemInfo

/**
 * 可交互主机产品架（内容层，系统页唯一分类入口）。
 * 每台产品图 = 一个真实平台（MetaSystemInfo），只显示 25game 里实际扫到的平台。
 * 外部已给 weight(1f)，这里撑满整页：居中大图放大、左右相邻同步放大。
 */
/** 产品图下方的主机简介，按精绘平台给一句中文短介。 */
private fun consoleBlurb(art: ConsoleArt): String =
    when (art) {
        ConsoleArt.NES -> "任天堂 8 位家用机，红白机时代的起点，以马力欧、塞尔达奠定家用游戏范式。"
        ConsoleArt.SNES -> "任天堂 16 位超任，Mode 7 缩放与手柄肩键，2D 游戏的黄金年代。"
        ConsoleArt.GENESIS -> "世嘉 MEGA DRIVE，16 位高速主机，以索尼克与街机移植见长。"
        ConsoleArt.GB -> "任天堂 1989 年掌机，四色点阵屏与可换卡带，把游戏带出客厅。"
        ConsoleArt.GBC -> "Game Boy 彩色版，兼容 GB 卡带，掌机画面首次进入彩色时代。"
        ConsoleArt.GBA -> "任天堂 32 位掌机，横握机身与肩键，2D 移植与原创作品的高峰。"
        ConsoleArt.N64 -> "任天堂首台 3D 主机，类比摇杆与震动包，开创三维游戏操作范式。"
        ConsoleArt.GCN -> "任天堂 128 位主机，光学 discs 与四手柄口，以第一方作品著称。"
        ConsoleArt.SMS -> "世嘉 8 位主机，早于红白机的双版本机型，街机风格色彩鲜明。"
        ConsoleArt.PSP -> "索尼首款掌机，UMD 光盘与宽屏，性能接近 PS2 的随身娱乐终端。"
        ConsoleArt.NDS -> "任天堂双屏掌机，触控下屏与麦克风，带来大量创新玩法。"
        ConsoleArt.GG -> "世嘉彩色掌机，背光彩屏与街机移植，耗电也出了名的快。"
        ConsoleArt.ATARI2600 -> "雅达利 1977 年家用机，可换卡带确立了家用游戏机的形态。"
        ConsoleArt.PSX -> "索尼初代 PlayStation，光盘介质与 3D 图形，改变整个行业格局。"
        ConsoleArt.PS2 -> "索尼史上销量最高的主机，兼容 PS1 游戏，DVD 播放与庞大游戏库。"
        ConsoleArt.ARCADE -> "街机基板合集，投币式机箱与摇杆按键，动作射击的源头。"
        ConsoleArt.ATARI7800 -> "雅达利 8 位后期主机，向后兼容 2600 卡带，强化图形与音效。"
        ConsoleArt.LYNX -> "雅达利彩色背光掌机，硬件缩放精灵，早于 Game Boy 的彩屏尝试。"
        ConsoleArt.PC_ENGINE -> "NEC 与 Hudson 的 8 位主机，HuCard 小卡带与出色街机移植。"
        ConsoleArt.NGP -> "SNK 掌机，微摇杆与黑白屏，格斗游戏与卡牌小品居多。"
        ConsoleArt.WS -> "万代 WonderSwan 掌机，横竖两向操作，日本本土作品丰富。"
        ConsoleArt.DOS -> "DOS PC 平台，早期电脑游戏与模拟器运行的通用环境。"
        ConsoleArt.NINTENDO_3DS -> "任天堂裸眼 3D 掌机，双屏与擦身通信，兼容 NDS 卡带。"
        else -> "复古游戏主机，收录该平台的经典作品。"
    }

@Composable
fun ConsoleShelf(
    modifier: Modifier = Modifier,
    systems: List<MetaSystemInfo>,
    onOpenSystem: (MetaSystemInfo) -> Unit,
) {
    if (systems.isEmpty()) return

    var selected by remember { mutableStateOf(0) }
    var totalDrag by remember { mutableStateOf(0f) }
    val consoleArt = LocalConsoleArt.current

    fun move(delta: Int) {
        if (systems.isEmpty()) return
        selected = (selected + delta + systems.size) % systems.size
        UiSounds.tap()
    }

    val current = systems[selected.coerceIn(0, systems.size - 1)]
    val art = ConsoleArt.from(current.metaSystem.name)

    LaunchedEffect(art) { consoleArt.value = art }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (kotlin.math.abs(totalDrag) > 90f) {
                                move(if (totalDrag < 0f) 1 else -1)
                            }
                            totalDrag = 0f
                        },
                        onDragCancel = { totalDrag = 0f },
                    ) { _, dragAmount -> totalDrag += dragAmount }
                },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            val left = if (systems.size > 1) (selected - 1 + systems.size) % systems.size else selected
            val right = if (systems.size > 1) (selected + 1) % systems.size else selected

            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(0.78f)
                        .clickable(enabled = systems.size > 1) { move(-1) },
                contentAlignment = Alignment.Center,
            ) {
                ConsoleCanvas(
                    modifier = Modifier.fillMaxSize(),
                    art = ConsoleArt.from(systems[left].metaSystem.name),
                    scale = 0.70f,
                    alpha = 0.50f,
                )
            }

            Box(
                modifier =
                    Modifier
                        .weight(2.4f)
                        .fillMaxHeight()
                        .skinPanel(26f)
                        .clickable {
                            UiSounds.launch()
                            onOpenSystem(current)
                        },
                contentAlignment = Alignment.Center,
            ) {
                ConsoleCanvas(
                    modifier = Modifier.fillMaxSize(),
                    art = art,
                    scale = 1.60f,
                    alpha = 1f,
                )
            }

            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(0.78f)
                        .clickable(enabled = systems.size > 1) { move(1) },
                contentAlignment = Alignment.Center,
            ) {
                ConsoleCanvas(
                    modifier = Modifier.fillMaxSize(),
                    art = ConsoleArt.from(systems[right].metaSystem.name),
                    scale = 0.70f,
                    alpha = 0.50f,
                )
            }
        }

        Text(
            text = stringResource(current.metaSystem.titleResId),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )
        Text(
            text = "${art.label}  ·  ${art.year}  ·  " +
                stringResource(R.string.system_grid_details, current.count.toString()),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            text = consoleBlurb(art),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 20.dp),
        )
    }
}
