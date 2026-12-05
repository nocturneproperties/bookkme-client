package me.bookk.feature.clients.presentation.create

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.clients.presentation.ClientsDestinations
import me.bookk.feature.clients.presentation.ClientsNavigation
import me.bookk.feature.clients.presentation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.createClientScreen(navigation: ClientsNavigation) {
    entry<ClientsDestinations.CreateClient> { route ->
        val viewModel: CreateClientViewModel = koinViewModel { parametersOf(route.businessId, "") }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            CreateClientScreen(viewModel.uiState)
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) {
                when (it) {
                    CreateClientDestination.Back -> {
                        navigation.onBack()
                    }

                    is CreateClientDestination.Details -> {
                        navigation.onBack()
                        navigation.toClientDetails(it.id, it.name)
                    }
                }
            }
        }
    }
}
