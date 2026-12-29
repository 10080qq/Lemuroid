package com.swordfish.lemuroid.lib.library

/**
 * 街机 ROM 短名 -> 中文显示名。
 * 只影响显示标题，不参与平台识别：fileName 仍是原始 zip 名，libretro 数据库照常按它匹配。
 * 想加游戏，在下面加一行 "短名" to "中文名" 即可，短名不带 .zip、全小写。
 */
object ArcadeChineseNames {
    private val names =
        mapOf(
            // 合金弹头
            "mslug" to "合金弹头",
            "mslug2" to "合金弹头2",
            "mslug3" to "合金弹头3",
            "mslug4" to "合金弹头4",
            "mslug5" to "合金弹头5",
            "mslugx" to "合金弹头X",
            // 拳皇
            "kof94" to "拳皇94",
            "kof95" to "拳皇95",
            "kof96" to "拳皇96",
            "kof97" to "拳皇97",
            "kof98" to "拳皇98",
            "kof99" to "拳皇99",
            "kof2000" to "拳皇2000",
            "kof2001" to "拳皇2001",
            "kof2002" to "拳皇2002",
            "kof2003" to "拳皇2003",
            // 侍魂
            "samsho" to "侍魂",
            "samsho2" to "真侍魂·霸王丸地狱变",
            "samsho3" to "侍魂·斩红郎无双剑",
            "samsho4" to "侍魂·天草降临",
            "samsho5" to "侍魂·零",
            // 其他 SNK
            "lastblad" to "幕末浪漫·月华剑士",
            "lastbld2" to "幕末浪漫第二幕·月华剑士",
            "aof" to "龙虎之拳",
            "aof2" to "龙虎之拳2",
            "fatfury1" to "饿狼传说",
            "fatfury2" to "饿狼传说2",
            "rbff1" to "饿狼传说·Real Bout",
            "kizuna" to "风云默示录",
            "wakuwak7" to "火热火热7",
            "blazstar" to "闪亮之星",
            // 卡普空 CPS
            "sf2" to "街头霸王2",
            "sf2ce" to "街头霸王2·冠军版",
            "ssf2t" to "超级街头霸王2X",
            "captcomm" to "名将",
            "punisher" to "惩罚者",
            "knights" to "圆桌骑士",
            "wof" to "吞食天地2·赤壁之战",
            "dino" to "恐龙快打",
            "1941" to "1941 反击战",
            "1942" to "1942 空战",
            "1943" to "1943 中途岛海战",
            "1944" to "1944 征服者",
            "xmvsf" to "X战警对街头霸王",
            "mvc" to "漫画英雄对卡普空",
            "mvc2" to "漫画英雄对卡普空2",
            // 其他经典
            "pacman" to "吃豆人",
            "galaga" to "大蜜蜂",
            "ddragon" to "双截龙",
            "tmnt" to "忍者神龟",
            "tmnt2" to "忍者神龟2",
            "simpsons" to "辛普森一家",
            "xmen" to "X战警",
            "sunsetriders" to "落日骑士",
            "mk" to "真人快打",
            "mk2" to "真人快打2",
            "umk3" to "终极真人快打3",
            // 街霸 / 卡普空补遗
            "sf2hf" to "街头霸王2·高分版",
            "sfa" to "街头霸王ZERO",
            "sfa2" to "街头霸王ZERO2",
            "sfa3" to "街头霸王ZERO3",
            "sfiii3" to "街头霸王3·三度冲击",
            "ddtod" to "龙与地下城·毁灭之塔",
            "ddsom" to "龙与地下城·暗黑秘影",
            "avsp" to "异形对铁血战士",
            "batcir" to "战斗回路",
            "pang" to "打砖块·潘",
            "bublbobl" to "泡泡龙",
            "rainbowe" to "彩虹岛",
            "rastan" to "拉斯坦传奇",
            "arkanoid" to "打砖块",
            "qbert" to "Q伯特",
            "frogger" to "青蛙过河",
            "digdug" to "打空气",
            "mspacman" to "吃豆人小姐",
            "dkong" to "大金刚",
            "dkongjr" to "大金刚Jr",
            "mario" to "马里奥兄弟",
            "1943kai" to "1943 改",
            "19xx" to "19XX 命运之战",
            "ghouls" to "恶魔战士·大魔界村",
            "ghoulsu" to "大魔界村",
            "gng" to "魔界村",
            "strider" to "出击飞龙",
            "fcrash" to "快打旋风·复仇",
            "ffight" to "快打旋风",
            "kof10th" to "拳皇10周年",
            "kof2k2" to "拳皇2002",
            "kof2k3" to "拳皇2003",
            "svc" to "SNK对卡普空",
            "sengoku3" to "战国传承3",
            "spinmaster" to "顶尖猎人",
            "maglord" to "魔鬼领主",
            "nemo" to "小尼摩梦境大冒险",
            "tpgolf" to "顶尖高尔夫",
            "mslug6" to "合金弹头6",
        )

    fun displayName(
        fileName: String,
        systemId: String,
    ): String {
        if (systemId != "fbneo" && systemId != "mame2003plus") return fileName
        val raw = fileName.substringBeforeLast('.').lowercase()
        val key = raw
            .replace(Regex("[()\\[\\]\\s_.-]"), "")
            .removeSuffix("zip")
            .removeSuffix("world")
            .removeSuffix("usa")
            .removeSuffix("japan")
            .removeSuffix("europe")
            .removeSuffix("u")
            .removeSuffix("j")
        return names[key] ?: names[raw] ?: fileName
    }
}
