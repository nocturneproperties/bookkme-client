package me.bookk.feature.authorization.presentation.sign_in.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.authorization.presentation.navigation.AuthNavigation
import me.bookk.feature.authorization.presentation.navigation.LocalNavigation
import me.bookk.feature.authorization.presentation.sign_in.SignInNavigationDestination
import me.bookk.feature.authorization.presentation.sign_in.SignInScreen
import me.bookk.feature.authorization.presentation.sign_in.SignInViewModel
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.signInScreen(navigation: AuthNavigation) {
    entry<AuthDestination.SignIn> {
        val viewModel: SignInViewModel = koinViewModel()

        ObserveNotifications(state = viewModel.uiState.notification)

        CompositionLocalProvider(LocalNavigation provides navigation) {
            HandleNavigation(viewModel = viewModel)

            SignInScreen(
                state = viewModel.uiState,
                listener = viewModel,
            )
        }
    }
}

@Composable
private fun HandleNavigation(viewModel: SignInViewModel) {
    ObserveNavigation(viewModel.uiState.navigation) {
        when (it) {
            SignInNavigationDestination.Main -> LocalNavigation.current.navigateToMainScreen()
            SignInNavigationDestination.Demo -> LocalNavigation.current.navigateToDemo()
        }
    }
}
