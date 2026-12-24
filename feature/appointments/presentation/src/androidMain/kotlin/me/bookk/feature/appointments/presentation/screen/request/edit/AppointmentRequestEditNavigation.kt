package me.bookk.feature.appointments.presentation.screen.request.edit

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.request.edit.AppointmentRequestEditDestination.AppointmentDetails
import me.bookk.feature.appointments.presentation.screen.request.edit.AppointmentRequestEditDestination.Back
import me.bookk.feature.appointments.presentation.screen.request.edit.AppointmentRequestEditDestination.ClientDetails
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.appointmentRequestEditScreen(
    navigation: AppointmentNavigation,
) {
    entry<AppointmentsDestination.EditRequest> { route ->
        val viewModel: AppointmentRequestEditViewModel =
            koinViewModel { parametersOf(route.requestId) }

        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        AppointmentRequestEditScreen(viewModel.uiState, navigation.servicesPicker)
        ObserveNavigation(viewModel.uiState.navigation) { dest ->
            when (dest) {
                is Back -> navigation.onBack()

                is ClientDetails -> navigation.clientDetails(dest.clientId, dest.clientName)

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
