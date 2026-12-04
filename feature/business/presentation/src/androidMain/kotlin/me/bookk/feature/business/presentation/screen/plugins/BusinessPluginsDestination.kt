package me.bookk.feature.business.presentation.screen.plugins

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.business.presentation.navigation.BusinessNavigation
import me.bookk.feature.business.presentation.navigation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.pluginsScreen(navigation: BusinessNavigation) {
    entry<BusinessDestination.Plugins> { entry ->
        val viewModel: BusinessPluginsViewModel = koinViewModel {
            parametersOf(entry.id, entry.closesWhenEnabled)
        }

        CompositionLocalProvider(
            LocalNavigation provides navigation,
        ) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            BusinessPluginsScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                BusinessPluginsDestinations.Back -> {
                    navigation.goBack()
                }
            }
        }
    }
}
