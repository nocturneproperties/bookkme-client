package me.bookk.feature.authorization.presentation.screen.verifyemail

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.authorization.domain.api.StartDemoUpgrade
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination
import me.bookk.feature.authorization.presentation.navigation.KeepDemoNavigation
import me.bookk.feature.authorization.presentation.screen.keepdemo.KeepDemoSurface
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Instant

internal fun EntryProviderScope<Any>.verifyKeepDemoScreen(navigation: KeepDemoNavigation) {
    entry<KeepDemoDestination.VerifyEmail> { entry ->
        val viewModel: VerifyEmailViewModel = koinViewModel {
            parametersOf(VerifyEmailRequest.DemoUpgrade(entry.toPendingDemoUpgrade()))
        }
        ObserveNotifications(viewModel.uiState.notifications)
        SendLifecycleEventsTo(viewModel)
        KeepDemoSurface { VerifyEmailScreen(viewModel.uiState) }
        ObserveNavigation(viewModel.uiState.navigation) { destination ->
            when (destination) {
                VerifyEmailDestinations.Back -> navigation.navigateBack()
                VerifyEmailDestinations.DemoKept -> navigation.finish()
                VerifyEmailDestinations.EmailChanged -> Unit
            }
        }
    }
}

internal fun StartDemoUpgrade.PendingDemoUpgrade.toVerifyEmailDestination():
    KeepDemoDestination.VerifyEmail {
    return KeepDemoDestination.VerifyEmail(
        name = name,
        email = email,
        expiresAtMillis = expiresAt.toEpochMilliseconds(),
        resendAvailableAtMillis = resendAvailableAt.toEpochMilliseconds(),
    )
}

private fun KeepDemoDestination.VerifyEmail.toPendingDemoUpgrade():
    StartDemoUpgrade.PendingDemoUpgrade {
    return StartDemoUpgrade.PendingDemoUpgrade(
        name = name,
        email = email,
        expiresAt = Instant.fromEpochMilliseconds(expiresAtMillis),
        resendAvailableAt = Instant.fromEpochMilliseconds(resendAvailableAtMillis),
    )
}
