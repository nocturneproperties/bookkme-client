package me.bookk.feature.authorization.presentation.screen.restoreaccesscode

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.authorization.domain.api.StartAccountRecovery
import me.bookk.feature.authorization.domain.entity.EmailVerification
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.authorization.presentation.navigation.AuthNavigation
import me.bookk.feature.authorization.presentation.navigation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal fun EntryProviderScope<Any>.restoreAccessCodeScreen(navigation: AuthNavigation) {
    entry<AuthDestination.RestoreAccessCode> { entry ->
        val viewModel: RestoreAccessCodeViewModel = koinViewModel {
            parametersOf(entry.toPendingRecovery())
        }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            RestoreAccessCodeScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) { destination ->
            when (destination) {
                RestoreAccessCodeDestinations.Back -> navigation.navigateBack()
                RestoreAccessCodeDestinations.SignIn -> navigation.navigateToSignIn()
            }
        }
    }
}

internal fun StartAccountRecovery.PendingRecovery.toRestoreAccessCodeDestination():
    AuthDestination.RestoreAccessCode {
    return AuthDestination.RestoreAccessCode(
        email = email,
        maskedEmail = maskedEmail,
        verificationId = verification.id.toString(),
        expiresAtMillis = verification.expiresAt.toEpochMilliseconds(),
        resendAvailableAtMillis = verification.resendAvailableAt.toEpochMilliseconds(),
    )
}

private fun AuthDestination.RestoreAccessCode.toPendingRecovery():
    StartAccountRecovery.PendingRecovery {
    return StartAccountRecovery.PendingRecovery(
        email = email,
        maskedEmail = maskedEmail,
        verification = EmailVerification(
            id = Uuid.parse(verificationId),
            expiresAt = Instant.fromEpochMilliseconds(expiresAtMillis),
            resendAvailableAt = Instant.fromEpochMilliseconds(resendAvailableAtMillis),
        ),
    )
}
