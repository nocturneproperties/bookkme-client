package me.bookk.feature.authorization.presentation.troubleshoot.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.authorization.presentation.navigation.AuthNavigation
import me.bookk.feature.authorization.presentation.navigation.LocalNavigation
import me.bookk.feature.authorization.presentation.troubleshoot.TroubleshootNavigationDestination
import me.bookk.feature.authorization.presentation.troubleshoot.TroubleshootScreen
import me.bookk.feature.authorization.presentation.troubleshoot.TroubleshootViewModel
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.troubleshootScreen(navigation: AuthNavigation) {
    entry<AuthDestination.Troubleshoot> {
        val viewModel: TroubleshootViewModel = koinViewModel()

        CompositionLocalProvider(LocalNavigation provides navigation) {
            TroubleshootScreen(state = viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) { destination ->
            when (destination) {
                TroubleshootNavigationDestination.Back -> {
                    navigation.navigateBack()
                }

                TroubleshootNavigationDestination.RestoreAccess -> {
                    navigation.navigateToRestoreAccess()
                }
            }
        }
    }
}
