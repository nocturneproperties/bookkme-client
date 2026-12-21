package me.bookk.feature.appointments.presentation.screen.history

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.history.AppointmentHistoryDestinations.AppointmentDetails
import me.bookk.feature.appointments.presentation.screen.history.AppointmentHistoryDestinations.Back
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.appointmentHistoryScreen(navigation: AppointmentNavigation) {
    entry<AppointmentsDestination.History> { route ->
        val viewModel: AppointmentHistoryViewModel = koinViewModel {
            parametersOf(
                AppointmentHistoryArgs(
                    route.businessId,
                    route.clientId,
                    route.unresolvedOnly,
                    route.from,
                    route.to,
                ),
            )
        }

        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        AppointmentHistoryScreen(viewModel.uiState, navigation.clientPicker)
        ObserveNavigation(viewModel.uiState.navigation) { dest ->
            when (dest) {
                is Back -> navigation.onBack()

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
