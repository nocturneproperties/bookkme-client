package me.bookk.feature.authorization.presentation.screen.demoended

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.LocalKeepDemoHandler
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.authorization.presentation.navigation.AuthNavigation
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.demoEndedScreen(navigation: AuthNavigation) {
    entry<AuthDestination.DemoEnded> {
        val viewModel: DemoEndedViewModel = koinViewModel()
        val keepDemo = LocalKeepDemoHandler.current
        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        DemoEndedScreen(viewModel.uiState)
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                DemoEndedDestinations.KeepDemo -> keepDemo.openKeepDemo()
            }
        }
    }
}
