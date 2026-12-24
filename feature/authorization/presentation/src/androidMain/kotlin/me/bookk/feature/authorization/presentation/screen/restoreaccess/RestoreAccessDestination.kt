package me.bookk.feature.authorization.presentation.screen.restoreaccess

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.authorization.presentation.navigation.AuthNavigation
import me.bookk.feature.authorization.presentation.navigation.LocalNavigation
import me.bookk.feature.authorization.presentation.screen.restoreaccesscode.toRestoreAccessCodeDestination
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.restoreAccessScreen(navigation: AuthNavigation) {
    entry<AuthDestination.RestoreAccess> {
        val viewModel: RestoreAccessViewModel = koinViewModel()
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            RestoreAccessScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) { destination ->
            when (destination) {
                RestoreAccessDestinations.Back -> {
                    navigation.navigateBack()
                }

                is RestoreAccessDestinations.EnterCode -> {
                    navigation.navigateToRestoreAccessCode(
                        destination.pendingRecovery.toRestoreAccessCodeDestination(),
                    )
                }
            }
        }
    }
}
