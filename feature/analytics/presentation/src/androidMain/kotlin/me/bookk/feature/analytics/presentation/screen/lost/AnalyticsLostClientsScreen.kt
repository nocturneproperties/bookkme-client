package me.bookk.feature.analytics.presentation.screen.lost

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.HidingAppBarScaffold
import me.bookk.designsystem.components.List
import me.bookk.designsystem.components.PullToRefresh
import me.bookk.feature.analytics.presentation.screen.figures.ClientRow

@Composable
internal fun AnalyticsLostClientsScreen(state: AnalyticsLostClientsState) {
    HidingAppBarScaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        topBar = { AppTopBar(state = state.appBar) },
    ) { paddingValues ->
        PullToRefresh(
            state = state.refresh,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
        ) {
            List(
                state = state.clients,
                modifier = Modifier.fillMaxSize(),
                idProvider = { it.id },
            ) { client ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ClientRow(client, isFirst = client == state.clients.items.firstOrNull())
                }
            }
        }
    }
}
