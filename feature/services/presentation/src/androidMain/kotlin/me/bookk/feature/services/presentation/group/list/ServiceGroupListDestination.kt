package me.bookk.feature.services.presentation.group.list

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.services.presentation.LocalNavigation
import me.bookk.feature.services.presentation.ServicesDestination
import me.bookk.feature.services.presentation.ServicesNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.serviceGroupListScreen(navigation: ServicesNavigation) {
    entry<ServicesDestination.ServiceGroupList> {
        val viewModel: ServiceGroupListViewModel = koinViewModel { parametersOf(false) }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ServiceGroupListScreen(viewModel.uiState)
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) {
                when (it) {
                    ServiceGroupListDestination.Back -> navigation.onBack()
                    is ServiceGroupListDestination.Selected -> Unit
                }
            }
        }
    }
}
