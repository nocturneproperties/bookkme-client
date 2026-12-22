package me.bookk.feature.authorization.presentation.screen.demo

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.authorization.presentation.navigation.AuthNavigation
import me.bookk.feature.authorization.presentation.navigation.LocalNavigation
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.demoScreen(navigation: AuthNavigation) {
    entry<AuthDestination.Demo> {
        val viewModel: DemoViewModel = koinViewModel()
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            DemoScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                DemoDestinations.Back -> navigation.navigateBack()
            }
        }
    }
}
