package me.bookk.feature.clients.presentation.edit

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.clients.presentation.ClientsDestinations
import me.bookk.feature.clients.presentation.ClientsNavigation
import me.bookk.feature.clients.presentation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.editClientScreen(navigation: ClientsNavigation) {
    entry<ClientsDestinations.EditClient> { route ->
        val viewModel: EditClientViewModel = koinViewModel { parametersOf(route.id) }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            EditClientScreen(viewModel.uiState)
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) {
                when (it) {
                    EditClientDestination.Back -> {
                        navigation.onBack()
                    }

                    EditClientDestination.Deleted -> {
                        navigation.onBack()
                        navigation.onBack()
                    }
                }
            }
        }
    }
}
