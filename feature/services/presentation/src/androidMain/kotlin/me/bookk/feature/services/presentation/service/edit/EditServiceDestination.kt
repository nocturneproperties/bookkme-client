package me.bookk.feature.services.presentation.service.edit

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.services.presentation.LocalNavigation
import me.bookk.feature.services.presentation.ServicesDestination
import me.bookk.feature.services.presentation.ServicesNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.editServiceScreen(navigation: ServicesNavigation) {
    entry<ServicesDestination.EditService> { route ->
        val viewModel: EditServiceViewModel = koinViewModel { parametersOf(route.serviceId) }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            EditServiceScreen(viewModel.uiState)
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) {
                when (it) {
                    EditServiceDestination.Back -> navigation.onBack()
                }
            }
        }
    }
}
