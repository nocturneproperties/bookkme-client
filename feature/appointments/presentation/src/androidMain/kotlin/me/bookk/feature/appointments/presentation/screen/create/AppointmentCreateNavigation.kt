package me.bookk.feature.appointments.presentation.screen.create

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.create.AppointmentCreateDestination.Back
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.appointmentCreateScreen(navigation: AppointmentNavigation) {
    entry<AppointmentsDestination.Create> { route ->
        val viewModel: AppointmentCreateViewModel = koinViewModel { parametersOf(route.businessId) }

        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        AppointmentCreateScreen(
            state = viewModel.uiState,
            clientPicker = navigation.clientPicker,
            servicesPicker = navigation.servicesPicker,
        )
        ObserveNavigation(viewModel.uiState.navigation) { dest ->
            when (dest) {
                is Back -> navigation.onBack()
            }
        }
    }
}
