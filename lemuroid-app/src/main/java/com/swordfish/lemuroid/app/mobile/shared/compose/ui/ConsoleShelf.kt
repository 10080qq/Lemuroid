package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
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
 * 可交互主机产品架（内容层）。
 * 每台产品图 = 一个真实平台（MetaSystemInfo），只显示 25game 里实际扫到的平台。
 * 左右切换、点选中的大图直接进该平台游戏列表；选中项同步给主题的 LocalConsoleArt。
 */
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
                .fillMaxWidth()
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
            modifier = Modifier.fillMaxWidth().height(230.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            val left = if (systems.size > 1) (selected - 1 + systems.size) % systems.size else selected
            val right = if (systems.size > 1) (selected + 1) % systems.size else selected

            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(150.dp)
                        .clickable(enabled = systems.size > 1) { move(-1) },
                contentAlignment = Alignment.Center,
            ) {
                ConsoleCanvas(
                    modifier = Modifier.matchParentSize(),
                    art = ConsoleArt.from(systems[left].metaSystem.name),
                    scale = 0.46f,
                    alpha = 0.42f,
                )
            }

            Box(
                modifier =
                    Modifier
                        .weight(2f)
                        .height(230.dp)
                        .skinPanel(22f)
                        .clickable {
                            UiSounds.launch()
                            onOpenSystem(current)
                        },
                contentAlignment = Alignment.Center,
            ) {
                ConsoleCanvas(
                    modifier = Modifier.matchParentSize(),
                    art = art,
                    scale = 1f,
                    alpha = 1f,
                )
            }

            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(150.dp)
                        .clickable(enabled = systems.size > 1) { move(1) },
                contentAlignment = Alignment.Center,
            ) {
                ConsoleCanvas(
                    modifier = Modifier.matchParentSize(),
                    art = ConsoleArt.from(systems[right].metaSystem.name),
                    scale = 0.46f,
                    alpha = 0.42f,
                )
            }
        }

        Text(
            text = stringResource(current.metaSystem.titleResId),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "${art.label}  ·  ${art.year}  ·  " +
                stringResource(R.string.system_grid_details, current.count.toString()),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp),
        )
    }
}
