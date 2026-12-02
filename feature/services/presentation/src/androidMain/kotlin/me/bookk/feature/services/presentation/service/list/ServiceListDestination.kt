package me.bookk.feature.services.presentation.service.list

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.services.presentation.LocalNavigation
import me.bookk.feature.services.presentation.ServicesDestination
import me.bookk.feature.services.presentation.ServicesNavigation
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.serviceListScreen(navigation: ServicesNavigation) {
    entry<ServicesDestination.Services> {
        val viewModel: ServiceListViewModel = koinViewModel()
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ServiceListScreen(viewModel.uiState)
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) {
                when (it) {
                    ServiceListDestination.Back -> navigation.onBack()

                    is ServiceListDestination.EditService -> navigation.toEditService(it.id)

                    is ServiceListDestination.AddService -> navigation.toCreateService(
                        it.businessId,
                    )

                    ServiceListDestination.ServiceGroups -> navigation.toServiceGroupList()
                }
            }
        }
    }
}
