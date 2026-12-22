package me.bookk.feature.authorization.presentation.screen.keepdemo

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination
import me.bookk.feature.authorization.presentation.navigation.KeepDemoNavigation
import me.bookk.feature.authorization.presentation.screen.verifyemail.toVerifyEmailDestination
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.keepDemoScreen(navigation: KeepDemoNavigation) {
    entry<KeepDemoDestination.Form> {
        val viewModel: KeepDemoViewModel = koinViewModel()
        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        KeepDemoSurface { KeepDemoScreen(viewModel.uiState) }
        ObserveNavigation(viewModel.uiState.navigation) { destination ->
            when (destination) {
                KeepDemoDestinations.Back -> {
                    navigation.navigateBack()
                }

                is KeepDemoDestinations.VerifyEmail -> {
                    navigation.navigateToVerifyEmail(
                        destination.pendingDemoUpgrade.toVerifyEmailDestination(),
                    )
                }
            }
        }
    }
}
