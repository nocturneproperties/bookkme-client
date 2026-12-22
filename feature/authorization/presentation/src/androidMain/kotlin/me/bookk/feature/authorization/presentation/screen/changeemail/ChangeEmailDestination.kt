package me.bookk.feature.authorization.presentation.screen.changeemail

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.LocalKeepDemoHandler
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.authorization.presentation.navigation.EmailChangeDestination
import me.bookk.feature.authorization.presentation.navigation.EmailChangeNavigation
import me.bookk.feature.authorization.presentation.screen.verifyemail.toVerifyEmailDestination
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.changeEmailScreen(navigation: EmailChangeNavigation) {
    entry<EmailChangeDestination.ChangeEmail> {
        val viewModel: ChangeEmailViewModel = koinViewModel()
        val keepDemo = LocalKeepDemoHandler.current
        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        ChangeEmailScreen(viewModel.uiState)
        ObserveNavigation(viewModel.uiState.navigation) { destination ->
            when (destination) {
                ChangeEmailDestinations.Back -> {
                    navigation.navigateBack()
                }

                ChangeEmailDestinations.KeepDemo -> {
                    keepDemo.openKeepDemo()
                }

                is ChangeEmailDestinations.VerifyEmail -> {
                    navigation.navigateToVerifyEmail(
                        destination.pendingEmailChange.toVerifyEmailDestination(),
                    )
                }
            }
        }
    }
}
