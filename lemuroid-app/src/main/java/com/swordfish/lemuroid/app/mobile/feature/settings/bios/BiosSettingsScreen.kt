package com.swordfish.lemuroid.app.mobile.feature.settings.bios

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidScaffold
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsMenuLink
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsPage
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.skinPanel
import com.swordfish.lemuroid.lib.bios.Bios
import androidx.compose.ui.unit.dp

@Composable
fun BiosScreen(
    modifier: Modifier = Modifier,
    viewModel: BiosSettingsViewModel,
    navController: NavController,
) {
    LemuroidScaffold(
        modifier = modifier,
        navController = navController,
        title = { Text(stringResource(R.string.settings_title_display_bios_info)) },
        content = { padding ->
            BiosScreenContent(
                modifier = Modifier.padding(padding),
                viewModel = viewModel,
            )
        },
    )
}

@Composable
private fun BiosScreenContent(
    modifier: Modifier = Modifier,
    viewModel: BiosSettingsViewModel,
) {
    val uiState =
        viewModel.uiState
            .collectAsState()
            .value

    LemuroidSettingsPage(modifier = modifier.fillMaxSize()) {
        ArcadeBiosHint(uiState.notDetected)
        if (uiState.detected.isNotEmpty()) {
            DetectedEntries(uiState.detected)
        }
        if (uiState.notDetected.isNotEmpty()) {
            SupportedEntries(uiState.notDetected)
        }
    }
}

@Composable
private fun DetectedEntries(detected: List<Bios>) {
    LemuroidSettingsGroup(
        title = { Text(text = stringResource(id = R.string.settings_bios_category_detected)) },
    ) {
        detected.forEach {
            BiosEntry(it, true)
        }
    }
}

@Composable
private fun SupportedEntries(supported: List<Bios>) {
    LemuroidSettingsGroup(
        title = { Text(text = stringResource(id = R.string.settings_bios_category_not_detected)) },
    ) {
        supported.forEach {
            BiosEntry(it, false)
        }
    }
}

@Composable
fun BiosEntry(
    bios: Bios,
    detected: Boolean,
) {
    LemuroidSettingsMenuLink(
        title = { Text(text = bios.description) },
        subtitle = { Text(text = bios.displayName()) },
        enabled = detected,
        onClick = { },
    )
}

/** 街机 BIOS 中文指引：独立街机模拟器常见「开箱能跑」差的就是这一层。 */
@Composable
private fun ArcadeBiosHint(notDetected: List<Bios>) {
    val missingNeogeo = notDetected.any {
        it.libretroFileName.contains("neogeo", ignoreCase = true) ||
            it.displayName().contains("neogeo", ignoreCase = true)
    }
    if (!missingNeogeo) return

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .skinPanel(18f)
                .padding(16.dp),
    ) {
        Text(
            text = "街机启动前必看",
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "当前没检测到 neogeo.zip。请把同版 BIOS 与游戏 zip 放进同一个文件夹" +
                "（目录名含 fbneo 或 mame2003plus），不要解压、不要改名，然后重新扫描。" +
                "FBNeo 用现行 ROM 集，MAME2003Plus 用 0.78 集，两套不要混用。",
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
