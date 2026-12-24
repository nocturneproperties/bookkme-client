package me.bookk.feature.appointments.presentation.screen.request.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import library.picker.standardScreenPicker
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.InfoNote
import me.bookk.designsystem.components.QuantitySelectPicker
import me.bookk.designsystem.components.SingleSelectField
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.components.TextField
import me.bookk.designsystem.components.singleClickInteractionSource
import me.bookk.designsystem.components.stateButtonColors
import me.bookk.designsystem.modifier.topShadow
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.appointments.presentation.navigation.ServicesPicker
import me.bookk.feature.appointments.presentation.screen.create.DateTimeRow
import me.bookk.feature.appointments.presentation.screen.create.ServiceItem
import me.bookk.feature.appointments.presentation.screen.create.SubtotalRow
import me.bookk.feature.appointments.presentation.screen.create.pickedServiceIds

@Composable
internal fun AppointmentRequestEditScreen(
    state: AppointmentRequestEditState,
    servicesPicker: ServicesPicker,
) {
    Scaffold(
        topBar = { AppTopBar(state = state.appBar) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .topShadow(24.dp, colorFrom = LocalColors.current.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ClientField(state, Modifier.padding(top = 16.dp))
            state.clientNote?.let { note ->
                InfoNote(
                    text = note.localized(),
                    title = AppointmentsRes.strings.appointments_details_client_note
                        .desc().localized(),
                )
            }
            QuantitySelectPicker(
                state.servicePicker,
                showDividers = true,
                screenPicker = { picker, onDismiss, _ ->
                    servicesPicker(
                        picker.pickedServiceIds(),
                        {
                            state.onServicesPicked(it)
                            onDismiss()
                        },
                        onDismiss,
                    )
                },
            ) { item, onItemRemove ->
                ServiceItem(item, onItemRemove)
            }
            if (state.totalPrice.isNotEmpty()) {
                SubtotalRow(state.totalLabel, state.totalPrice)
            }
            if (state.employeePicker.isVisible) {
                SingleSelectField(state.employeePicker, screenPicker = standardScreenPicker())
            }
            DateTimeRow(state.datePicker, state.timePicker)
            state.blockedTime?.let { BlockedTimeNotice(it) }
            ActionButton(
                state.approveButton,
                Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth(),
            )
            StateTextButton(
                state.declineButton,
                Modifier.fillMaxWidth(),
                colors = ButtonDefaults.stateButtonColors(
                    contentColor = LocalColors.current.error,
                ),
            )
        }
    }
}

@Composable
private fun ClientField(state: AppointmentRequestEditState, modifier: Modifier) {
    TextField(
        modifier = modifier,
        interactionSource = singleClickInteractionSource { state.onClientClick() },
        trailingIcon = {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                tint = LocalColors.current.secondaryText,
                contentDescription = null,
            )
        },
        state = state.clientField,
    )
}
