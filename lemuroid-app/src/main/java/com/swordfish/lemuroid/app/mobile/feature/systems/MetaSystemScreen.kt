package com.swordfish.lemuroid.app.mobile.feature.systems

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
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
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.ConsoleArt
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.ConsoleShelf
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidEmptyView
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidScaffold
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LocalConsoleArt
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.UiSounds
import com.swordfish.lemuroid.app.shared.systems.MetaSystemInfo

@Composable
fun MetaSystemsScreen(
    modifier: Modifier = Modifier,
    commonActions: @Composable RowScope.() -> Unit,
    navController: NavController,
    viewModel: MetaSystemsViewModel,
) {
    val metaSystems = viewModel.availableMetaSystems.collectAsState(emptyList())
    val consoleArt = LocalConsoleArt.current
    LemuroidScaffold(
        modifier = modifier,
        navController = navController,
        title = { Text(stringResource(R.string.title_systems)) },
        actions = commonActions,
        content = { padding ->
            MetaSystemsScreenContent(
                modifier = Modifier.padding(padding),
                metaSystems = metaSystems.value,
                onSystemClicked = {
                    consoleArt.value = ConsoleArt.from(it.metaSystem.name)
                    UiSounds.tap()
                    navController.navigate("systems/${it.metaSystem.name}")
                },
            )
        },
    )
}

@Composable
private fun MetaSystemsScreenContent(
    modifier: Modifier = Modifier,
    metaSystems: List<MetaSystemInfo>,
    onSystemClicked: (MetaSystemInfo) -> Unit,
) {
    if (metaSystems.isEmpty()) {
        LemuroidEmptyView(modifier = modifier)
        return
    }

    // 系统页只保留可交互主机产品架，不再重复渲染旧的分类卡片网格
    Column(modifier = modifier.fillMaxSize()) {
        ConsoleShelf(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            systems = metaSystems,
            onOpenSystem = onSystemClicked,
        )
    }
}
