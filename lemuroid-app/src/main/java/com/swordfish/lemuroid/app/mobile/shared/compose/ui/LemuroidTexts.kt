package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.lib.library.ArcadeChineseNames
import com.swordfish.lemuroid.lib.library.db.entity.Game

/** 亮底上的精绘浮雕字：白色柔光 + 深色字面，三套浅色主题都可读。 */
private val TitleShadow = TextStyle(
    shadow = androidx.compose.ui.graphics.Shadow(
        color = Color(0x80FFFFFF),
        offset = androidx.compose.ui.geometry.Offset(0f, 1.5f),
        blurRadius = 5f,
    ),
)

/** 第二行显示的"模拟器/平台名字"，不依赖副标题接口，保证只有两行。 */
private fun systemDisplayName(systemId: String): String =
    when (systemId.lowercase()) {
        "nes" -> "任天堂 NES"
        "snes" -> "超任 SNES"
        "gb" -> "Game Boy"
        "gbc" -> "Game Boy Color"
        "gba" -> "GBA 掌机"
        "n64" -> "Nintendo 64"
        "nds" -> "Nintendo DS"
        "genesis", "megadrive", "segacd" -> "世嘉 MD"
        "sms" -> "世嘉 SMS"
        "gg" -> "Game Gear"
        "psp" -> "PSP"
        "psx" -> "PlayStation"
        "ps2" -> "PlayStation 2"
        "gcn", "gamecube" -> "GameCube"
        "fbneo" -> "街机 FBNeo"
        "mame2003plus" -> "街机 MAME2003Plus"
        "arcade" -> "街机"
        "atari2600" -> "Atari 2600"
        "atari7800" -> "Atari 7800"
        "lynx" -> "Atari Lynx"
        "pc_engine", "pce" -> "PC Engine"
        "ngp", "ngpc" -> "Neo Geo Pocket"
        "ws", "wsc" -> "WonderSwan"
        "dos" -> "DOS PC"
        "nintendo_3ds", "3ds" -> "Nintendo 3DS"
        else -> systemId.uppercase()
    }

@Composable
fun LemuroidGameTexts(
    modifier: Modifier = Modifier,
    game: Game,
) {
    val title =
        remember(game) {
            if (game.systemId == "fbneo" || game.systemId == "mame2003plus") {
                // 街机：中文名表命中显示中文，未命中则清洗掉括号/地区后缀再显示
                ArcadeChineseNames.displayName(game.fileName, game.systemId)
            } else {
                game.title
            }
        }
    val system = remember(game) { systemDisplayName(game.systemId) }
    LemuroidTexts(modifier, title, system)
}

@Composable
fun LemuroidTexts(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleSmall.merge(TitleShadow),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
