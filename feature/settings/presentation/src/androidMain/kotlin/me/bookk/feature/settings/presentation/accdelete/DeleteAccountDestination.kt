package me.bookk.feature.settings.presentation.accdelete

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.LocalKeepDemoHandler
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.feature.settings.presentation.navigation.LocalNavigation
import me.bookk.feature.settings.presentation.navigation.SettingsDestination
import me.bookk.feature.settings.presentation.navigation.SettingsNavigation
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.deleteAccountScreen(navigation: SettingsNavigation) {
    entry<SettingsDestination.DeleteAccount> {
        val viewModel: DeleteAccountViewModel = koinViewModel()
        val keepDemo = LocalKeepDemoHandler.current
        CompositionLocalProvider(LocalNavigation provides navigation) {
            SendLifecycleEventsTo(viewModel)
            DeleteAccountScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                DeleteAccountNavigationDestination.Back -> navigation.navigateBack()
                DeleteAccountNavigationDestination.KeepDemo -> keepDemo.openKeepDemo()
            }
        }
    }
}
