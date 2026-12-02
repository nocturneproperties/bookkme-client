package me.bookk.feature.business.presentation.screen.analytics

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.business.presentation.navigation.BusinessNavigation
import me.bookk.feature.business.presentation.navigation.LocalNavigation
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.analyticsScreen(navigation: BusinessNavigation) {
    entry<BusinessDestination.Analytics> {
        val viewModel: BusinessAnalyticsViewModel = koinViewModel()

        CompositionLocalProvider(
            LocalNavigation provides navigation,
        ) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            BusinessAnalyticsScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                BusinessAnalyticsDestinations.Back -> {
                    navigation.goBack()
                }
            }
        }
    }
}
