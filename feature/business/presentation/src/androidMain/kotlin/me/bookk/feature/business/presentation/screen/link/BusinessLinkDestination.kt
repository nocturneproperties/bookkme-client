package me.bookk.feature.business.presentation.screen.link

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.LocalKeepDemoHandler
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.business.presentation.navigation.BusinessNavigation
import me.bookk.feature.business.presentation.navigation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.businessLinkScreen(navigation: BusinessNavigation) {
    entry<BusinessDestination.BusinessLink> { entry ->
        val viewModel: BusinessLinkViewModel = koinViewModel {
            parametersOf(entry.id, entry.closesWhenSaved)
        }
        val keepDemo = LocalKeepDemoHandler.current
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            BusinessLinkScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                BusinessLinkDestinations.Back -> {
                    navigation.goBack()
                }

                BusinessLinkDestinations.KeepDemo -> {
                    keepDemo.openKeepDemo()
                }
            }
        }
    }
}
