package me.bookk.feature.analytics.presentation.screen.employee

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.AnalyticsNavigation
import me.bookk.feature.analytics.presentation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.analyticsEmployeeScreen(navigation: AnalyticsNavigation) {
    entry<AnalyticsDestinations.Employee> { route ->
        val viewModel: AnalyticsEmployeeViewModel = koinViewModel {
            parametersOf(
                AnalyticsEmployeeArgs(route.businessId, route.employeeId, route.name, route.label),
            )
        }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            AnalyticsEmployeeScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                AnalyticsEmployeeDestinations.Back -> navigation.onBack()
                is AnalyticsEmployeeDestinations.Clients -> navigation.toClients(it.destination)
            }
        }
    }
}
