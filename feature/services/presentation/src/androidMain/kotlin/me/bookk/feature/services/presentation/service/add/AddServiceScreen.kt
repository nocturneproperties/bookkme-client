package me.bookk.feature.services.presentation.service.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.SingleSelectField
import me.bookk.designsystem.components.StateSwitch
import me.bookk.designsystem.components.TextField
import me.bookk.feature.services.presentation.group.select.SelectServiceGroupSheet
import me.bookk.feature.services.presentation.service.ServiceEmployeesPicker
import me.bookk.feature.services.presentation.service.ServiceGroupOption

@Composable
internal fun AddServiceScreen(state: AddServiceState) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding(),
        topBar = {
            AppTopBar(state = state.appBar)
        },
        content = { pv ->
            Column(
                modifier = Modifier
                    .padding(pv)
                    .padding(all = 16.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TextField(state.name)
                SingleSelectField(
                    state = state.group,
                    screenPicker = { _, onDismiss, onItemPicked ->
                        SelectServiceGroupSheet(
                            onGroupSelected = { onItemPicked(ServiceGroupOption(it)) },
                            onDismiss = onDismiss,
                        )
                    },
                )
                TextField(state.duration)
                TextField(state.price)
                StateSwitch(state.enabled)
                ServiceEmployeesPicker(state.employees)
            }
        },
        bottomBar = {
            ActionButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                state = state.create,
            )
        },
    )
}
