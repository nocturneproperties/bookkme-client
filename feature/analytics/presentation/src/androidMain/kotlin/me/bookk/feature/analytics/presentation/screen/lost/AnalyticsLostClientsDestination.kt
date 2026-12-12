package me.bookk.feature.analytics.presentation.screen.lost

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.AnalyticsNavigation
import me.bookk.feature.analytics.presentation.LocalNavigation
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsArgs
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.analyticsLostClientsScreen(navigation: AnalyticsNavigation) {
    entry<AnalyticsDestinations.LostClients> { route ->
        val viewModel: AnalyticsLostClientsViewModel = koinViewModel {
            parametersOf(
                AnalyticsClientsArgs(route.businessId, route.employeeId, route.employeeName),
            )
        }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            AnalyticsLostClientsScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                AnalyticsLostClientsDestinations.Back -> navigation.onBack()

                is AnalyticsLostClientsDestinations.Client -> navigation.toClientDetails(
                    it.id,
                    it.name,
                )
            }
        }
    }
}
