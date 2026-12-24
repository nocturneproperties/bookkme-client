package me.bookk.feature.appointments.presentation.screen.request

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestDestinations.AppointmentDetails
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestDestinations.Back
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestDestinations.Request
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.appointmentRequestsScreen(navigation: AppointmentNavigation) {
    entry<AppointmentsDestination.Requests> {
        val viewModel: AppointmentRequestViewModel = koinViewModel()

        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        AppointmentRequestScreen(viewModel.uiState)
        ObserveNavigation(viewModel.uiState.navigation) { dest ->
            when (dest) {
                Back -> navigation.onBack()

                is Request -> navigation.editRequest(dest.requestId)

                is AppointmentDetails -> navigation.details(
                    AppointmentsDestination.Details(
                        dest.appointmentId,
                        dest.reference,
                        dest.canEdit,
                    ),
                )
            }
        }
    }
}
