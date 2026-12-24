package me.bookk.feature.appointments.presentation.screen.details

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.details.AppointmentDetailsDestination.Back
import me.bookk.feature.appointments.presentation.screen.details.AppointmentDetailsDestination.ClientDetails
import me.bookk.feature.appointments.presentation.screen.details.AppointmentDetailsDestination.Edit
import me.bookk.feature.appointments.presentation.screen.details.AppointmentDetailsDestination.EmployeeDetails
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.appointmentDetailsScreen(navigation: AppointmentNavigation) {
    entry<AppointmentsDestination.Details> { route ->
        val viewModel: AppointmentDetailsViewModel =
            koinViewModel {
                parametersOf(
                    AppointmentDetailsArgs(route.appointmentId, route.reference, route.canEdit),
                )
            }

        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        AppointmentDetailsScreen(viewModel.uiState, navigation.servicesPicker)
        ObserveNavigation(viewModel.uiState.navigation) { dest ->
            when (dest) {
                is Back -> navigation.onBack()
                is ClientDetails -> navigation.clientDetails(dest.clientId, dest.clientName)
                is EmployeeDetails -> navigation.employeeDetails(dest.employeeId, dest.employeeName)
                is Edit -> navigation.editAppointment(dest.appointmentId)
            }
        }
    }
}
