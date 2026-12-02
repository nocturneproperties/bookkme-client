package me.bookk.feature.clients.presentation.details

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.clients.presentation.ClientsDestinations
import me.bookk.feature.clients.presentation.ClientsNavigation
import me.bookk.feature.clients.presentation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.clientDetailsScreen(navigation: ClientsNavigation) {
    entry<ClientsDestinations.ClientDetails> { route ->
        val viewModel: ClientDetailsViewModel = koinViewModel {
            parametersOf(route.id, route.name)
        }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ClientDetailsScreen(viewModel.uiState)
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) {
                when (it) {
                    ClientDetailsDestination.Back -> {
                        navigation.onBack()
                    }

                    is ClientDetailsDestination.Edit -> {
                        navigation.toEditClient(it.id)
                    }

                    is ClientDetailsDestination.AppointmentHistory -> {
                        navigation.toAppointmentHistory(it.businessId, it.clientId)
                    }
                }
            }
        }
    }
}
