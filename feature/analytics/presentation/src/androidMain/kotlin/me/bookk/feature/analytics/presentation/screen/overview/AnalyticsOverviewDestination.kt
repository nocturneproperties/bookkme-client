package me.bookk.feature.analytics.presentation.screen.overview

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

internal fun EntryProviderScope<Any>.analyticsOverviewScreen(navigation: AnalyticsNavigation) {
    entry<AnalyticsDestinations.Overview> { route ->
        val viewModel: AnalyticsOverviewViewModel = koinViewModel {
            parametersOf(route.businessId)
        }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            AnalyticsOverviewScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                AnalyticsOverviewDestinations.Back -> {
                    navigation.onBack()
                }

                is AnalyticsOverviewDestinations.Team -> {
                    navigation.toTeam(it.businessId)
                }

                is AnalyticsOverviewDestinations.Clients -> {
                    navigation.toClients(it.destination)
                }

                is AnalyticsOverviewDestinations.UnresolvedAppointments -> {
                    navigation.toUnresolvedAppointments(it)
                }
            }
        }
    }
}
