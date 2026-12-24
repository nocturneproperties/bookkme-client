package me.bookk.feature.business.presentation.screen.settings

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.business.presentation.navigation.BusinessNavigation
import me.bookk.feature.business.presentation.navigation.LocalNavigation
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsDestination
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.settingsScreen(navigation: BusinessNavigation) {
    entry<BusinessDestination.Settings> {
        val viewModel: BusinessSettingsViewModel = koinViewModel()
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) { destination ->
                when (destination) {
                    BusinessSettingsDestination.Back -> navigation.goBack()
                }
            }
            BackHandler { viewModel.uiState.appBar.onBackClick?.invoke() }
            SendLifecycleEventsTo(viewModel)
            BusinessSettingsScreen(viewModel.uiState)
        }
    }
}
