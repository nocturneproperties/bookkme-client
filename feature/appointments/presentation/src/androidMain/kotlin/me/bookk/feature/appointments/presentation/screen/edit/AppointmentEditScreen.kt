package me.bookk.feature.appointments.presentation.screen.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import library.picker.standardScreenPicker
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.DatePickerField
import me.bookk.designsystem.components.QuantitySelectPicker
import me.bookk.designsystem.components.SingleSelectField
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.components.TextField
import me.bookk.designsystem.components.TimePickerField
import me.bookk.designsystem.components.stateButtonColors
import me.bookk.designsystem.modifier.topShadow
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.appointments.presentation.navigation.ServicesPicker
import me.bookk.feature.appointments.presentation.screen.create.ServiceItem
import me.bookk.feature.appointments.presentation.screen.create.SubtotalRow
import me.bookk.feature.appointments.presentation.screen.create.pickedServiceIds

@Composable
internal fun AppointmentEditScreen(state: AppointmentEditState, servicesPicker: ServicesPicker) {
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
            TextField(state.clientField, Modifier.padding(top = 16.dp))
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
            DatePickerField(state.datePicker)
            TimePickerField(state.timePicker)
            TextField(state.note, minLines = 3)
            ActionButton(
                state.save,
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )
            if (state.cancelButton.isVisible) {
                StateTextButton(
                    state.cancelButton,
                    Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.stateButtonColors(
                        contentColor = LocalColors.current.error,
                    ),
                )
            }
        }
    }
}
