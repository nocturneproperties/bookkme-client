package me.bookk.feature.appointments.presentation.screen.list

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.list.AppointmentListDestinations.AppointmentDetails
import me.bookk.feature.appointments.presentation.screen.list.AppointmentListDestinations.CreateAppointment
import me.bookk.feature.appointments.presentation.screen.list.AppointmentListDestinations.Requests
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.appointmentRequestListScreen(
    navigation: AppointmentNavigation,
) {
    entry<AppointmentsDestination.List> {
        val viewModel: AppointmentListViewModel = koinViewModel()

        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        AppointmentListScreen(viewModel.uiState)
        ObserveNavigation(viewModel.uiState.navigation) { dest ->
            when (dest) {
                is CreateAppointment -> navigation.createAppointment(dest.businessId)

                is AppointmentDetails -> navigation.details(
                    AppointmentsDestination.Details(
                        dest.appointmentId,
                        dest.reference,
                        dest.canEdit,
                    ),
                )

                Requests -> navigation.requests()
            }
        }
    }
}
