package me.bookk.feature.analytics.presentation.screen.team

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

internal fun EntryProviderScope<Any>.analyticsTeamScreen(navigation: AnalyticsNavigation) {
    entry<AnalyticsDestinations.Team> { route ->
        val viewModel: AnalyticsTeamViewModel = koinViewModel {
            parametersOf(route.businessId)
        }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            AnalyticsTeamScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                AnalyticsTeamDestinations.Back -> navigation.onBack()
                is AnalyticsTeamDestinations.Employee -> navigation.toEmployee(it.destination)
            }
        }
    }
}
