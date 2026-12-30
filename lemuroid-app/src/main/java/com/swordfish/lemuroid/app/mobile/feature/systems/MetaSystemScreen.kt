package com.swordfish.lemuroid.app.mobile.feature.systems

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.layout.LazyWeightedVerticalGrid
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.ConsoleArt
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.ConsoleShelf
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidEmptyView
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidScaffold
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidSystemCard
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

    Column(modifier = modifier.fillMaxSize()) {
        // 内容层：每台产品图都是一个真实平台，可切换、可点开
        ConsoleShelf(
            modifier = Modifier.fillMaxWidth(),
            systems = metaSystems,
            onOpenSystem = onSystemClicked,
        )

        Box(modifier = Modifier.weight(1f)) {
            LazyWeightedVerticalGrid(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                targetItemWidth = 144.dp,
                spacing = 16.dp,
            ) {
                items(metaSystems.size, key = { metaSystems[it].metaSystem }) { index ->
                    val system = metaSystems[index]
                    LemuroidSystemCard(
                        modifier = Modifier.animateItem(),
                        system = system,
                        onClick = { onSystemClicked(system) },
                    )
                }
            }
        }
    }
}
