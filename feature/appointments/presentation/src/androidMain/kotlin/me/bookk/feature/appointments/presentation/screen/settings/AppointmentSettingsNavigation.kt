package me.bookk.feature.appointments.presentation.screen.settings

import androidx.activity.compose.BackHandler
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.settings.AppointmentSettingsDestination.Back
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.appointmentSettingsScreen(navigation: AppointmentNavigation) {
    entry<AppointmentsDestination.Settings> { route ->
        val viewModel: AppointmentSettingsViewModel =
            koinViewModel { parametersOf(route.businessId) }

        ObserveNotifications(viewModel.uiState.notifications)
        BackHandler { viewModel.uiState.appBar.onBackClick?.invoke() }
        SendLifecycleEventsTo(viewModel)
        AppointmentSettingsScreen(viewModel.uiState)
        ObserveNavigation(viewModel.uiState.navigation) { dest ->
            when (dest) {
                is Back -> navigation.onBack()
            }
        }
    }
}
