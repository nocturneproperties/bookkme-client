package me.bookk.feature.analytics.presentation.screen.clients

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

internal fun EntryProviderScope<Any>.analyticsClientsScreen(navigation: AnalyticsNavigation) {
    entry<AnalyticsDestinations.Clients> { route ->
        val viewModel: AnalyticsClientsViewModel = koinViewModel {
            parametersOf(
                AnalyticsClientsArgs(route.businessId, route.employeeId, route.employeeName),
            )
        }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            AnalyticsClientsScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                AnalyticsClientsDestinations.Back -> navigation.onBack()

                is AnalyticsClientsDestinations.Client -> navigation.toClientDetails(it.id, it.name)

                is AnalyticsClientsDestinations.LostClients -> navigation.toLostClients(
                    it.destination,
                )
            }
        }
    }
}
