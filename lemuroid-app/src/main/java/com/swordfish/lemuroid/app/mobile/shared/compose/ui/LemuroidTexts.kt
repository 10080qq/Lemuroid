package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.app.utils.games.GameUtils
import com.swordfish.lemuroid.lib.library.ArcadeChineseNames
import com.swordfish.lemuroid.lib.library.db.entity.Game

private val TitleShadow = TextStyle(
    shadow = androidx.compose.ui.graphics.Shadow(
        color = Color(0x99000000),
        offset = androidx.compose.ui.geometry.Offset(0f, 2f),
        blurRadius = 6f,
    ),
)

@Composable
fun LemuroidGameTexts(
    modifier: Modifier = Modifier,
    game: Game,
) {
    val context = LocalContext.current
    val title =
        remember(game) {
            if (game.systemId == "fbneo" || game.systemId == "mame2003plus") {
                // 街机：中文名表命中显示中文，未命中则清洗掉括号/地区后缀再显示
                ArcadeChineseNames.displayName(game.fileName, game.systemId)
            } else {
                game.title
            }
        }
    val subtitle =
        remember(game) {
            GameUtils.getGameSubtitle(context, game)
        }

    LemuroidTexts(modifier, title, subtitle)
}

@Composable
fun LemuroidTexts(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
) {
    Column(
        modifier = modifier.padding(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.merge(TitleShadow),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
