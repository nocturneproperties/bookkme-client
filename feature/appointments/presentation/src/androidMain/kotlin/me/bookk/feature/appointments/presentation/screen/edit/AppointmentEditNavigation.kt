package me.bookk.feature.appointments.presentation.screen.edit

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.edit.AppointmentEditDestination.Back
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.appointmentEditScreen(navigation: AppointmentNavigation) {
    entry<AppointmentsDestination.Edit> { route ->
        val viewModel: AppointmentEditViewModel =
            koinViewModel { parametersOf(route.appointmentId) }

        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        AppointmentEditScreen(viewModel.uiState, navigation.servicesPicker)
        ObserveNavigation(viewModel.uiState.navigation) { dest ->
            when (dest) {
                is Back -> navigation.onBack()
            }
        }
    }
}
