package me.bookk.feature.services.presentation.group.select

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.TextField
import me.bookk.feature.services.presentation.group.ServiceGroupList
import me.bookk.feature.services.presentation.group.list.ServiceGroupListState

@Composable
internal fun SelectServiceGroupScreen(state: ServiceGroupListState) {
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            Column {
                AppTopBar(state = state.appBar)
                TextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp),
                    state = state.search,
                )
            }
        },
        content = { paddings ->
            Column(
                modifier = Modifier
                    .padding(paddings)
                    .fillMaxSize(),
            ) {
                ServiceGroupList(
                    groups = state.groups,
                    refreshState = state.refreshState,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        },
    )
}
