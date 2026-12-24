package me.bookk.feature.authorization.presentation.screen.restoreaccesscode

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.transformLatest
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.domain.entity.Error
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.authorization.domain.api.FinishAccountRecovery
import me.bookk.feature.authorization.domain.api.StartAccountRecovery
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.presentation.AuthConstants
import me.bookk.feature.authorization.presentation.AuthStateFactory
import org.koin.core.annotation.InjectedParam
import kotlin.math.ceil
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.Instant

class RestoreAccessCodeViewModel(
    @InjectedParam private val pendingRecovery: StartAccountRecovery.PendingRecovery,
    private val startAccountRecovery: StartAccountRecovery,
    private val finishAccountRecovery: FinishAccountRecovery,
    private val deviceFacade: DeviceFacade,
    private val clock: Clock,
    stateFactory: AuthStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: RestoreAccessCodeState = stateFactory.createRestoreAccessCodeState().setup()
    private val resendAvailableAt = MutableStateFlow(pendingRecovery.verification.resendAvailableAt)
    private val confirm: AppBarActionState = uiState.appBar.addAction(
        contentDescription = AuthRes.strings.verify_email_confirm_button.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.submitCode() },
    )

    init {
        observeResendAvailability()
    }

    private fun RestoreAccessCodeState.setup() = apply {
        appBar.title = AuthRes.strings.restore_access_code_title.desc()
        appBar.size = TopBarSize.LARGE
        appBar.onBackClick =
            weakVMClosure { it.uiState.navigation.push(RestoreAccessCodeDestinations.Back) }
        explanation =
            AuthRes.strings.restore_access_code_explanation.format(pendingRecovery.maskedEmail)
        setupCode()
        resendButton.onClick = weakVMClosure { it.resendCode() }
    }

    private fun RestoreAccessCodeState.setupCode() {
        code.label = AuthRes.strings.verify_email_code_label.desc()
        code.inputType = InputType.DIGIT
        code.maxLength = CODE_LENGTH
        code.onTextChanged = weakVMClosure { vm, text -> vm.onCodeChanged(text) }
    }

    private fun onCodeChanged(text: String) {
        val code = text.filter(Char::isDigit).take(CODE_LENGTH)
        uiState.code.text = code
        uiState.code.clearError()
        confirm.isEnabled = isCodeComplete()
        if (isCodeComplete()) {
            submitCode()
        }
    }

    private fun isCodeComplete(): Boolean {
        return uiState.code.text.length == CODE_LENGTH
    }

    private fun submitCode() {
        val code = uiState.code.text
        launch(
            key = RECOVERY_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { confirm.startLoading() },
            call = { finishAccountRecovery(code) },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = ::onFinishError,
            onTerminate = { confirm.stopLoading(enable = isCodeComplete()) },
        )
    }

    private fun onFinishError(error: Throwable) {
        when (error) {
            is EmailVerificationError.CodeInvalid -> {
                rejectCode(AuthRes.strings.verify_email_code_invalid)
            }

            is EmailVerificationError.CodeExpired,
            is FinishAccountRecovery.Error.ChallengeWindowExpired,
            is FinishAccountRecovery.Error.RecoveryNotStarted,
            -> {
                rejectCode(AuthRes.strings.verify_email_code_expired)
            }

            is FinishAccountRecovery.Error.RecoveryUnconfirmed -> {
                rejectCode(AuthRes.strings.restore_access_unconfirmed)
            }

            is EmailVerificationError.AttemptsExceeded -> {
                rejectCode(AuthRes.strings.verify_email_attempts_exceeded)
            }

            is FinishAccountRecovery.Error.PasskeyVerificationFailed -> {
                rejectCode(AuthRes.strings.restore_access_passkey_rejected)
            }

            is FinishAccountRecovery.Error.PasskeyCreationFailed -> {
                showMessage(AuthRes.strings.restore_access_passkey_failed)
            }

            is FinishAccountRecovery.Error.RecoveryClosed -> {
                onRecoveryClosed()
            }

            is FinishAccountRecovery.Error.SignInFailed -> {
                onRestoredWithoutSignIn()
            }

            is Error.TooManyRequests -> {
                showCodeError(DesignSystem.strings.error_too_many_requests)
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun rejectCode(reason: StringResource) {
        uiState.code.text = ""
        showCodeError(reason)
    }

    private fun showCodeError(reason: StringResource) {
        uiState.code.showError(reason.desc())
    }

    private fun showMessage(message: StringResource) {
        uiState.notifications.add(
            PresentationNotification.Message(
                message = message.desc(),
                buttons = listOf(ButtonDescriptor(text = DesignSystem.strings.action_ok.desc())),
            ),
        )
    }

    private fun onRecoveryClosed() {
        uiState.code.text = ""
        uiState.notifications.add(
            PresentationNotification.Message(
                message = AuthRes.strings.restore_access_closed.desc(),
                buttons = listOf(
                    ButtonDescriptor(
                        text = DesignSystem.strings.action_ok.desc(),
                        actionType = ActionType.CANCEL,
                    ),
                    ButtonDescriptor(
                        text = AuthRes.strings.troubleshoot_contact_support_button.desc(),
                        onClick = weakVMClosure { it.contactSupport() },
                    ),
                ),
            ),
        )
    }

    private fun onRestoredWithoutSignIn() {
        uiState.notifications.add(
            PresentationNotification.GlobalMessage(AuthRes.strings.restore_access_sign_in.desc()),
        )
        uiState.navigation.push(RestoreAccessCodeDestinations.SignIn)
    }

    private fun contactSupport() {
        deviceFacade.openUrlPreview(AuthConstants.CONTACT_SUPPORT_URL)
    }

    private fun resendCode() {
        launch(
            key = RECOVERY_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { uiState.resendButton.startLoading() },
            call = { startAccountRecovery(pendingRecovery.email) },
            onComplete = ::onCodeResent,
            onError = ::onResendError,
            onTerminate = { uiState.resendButton.stopLoading(enable = !isResendWaiting()) },
        )
    }

    private fun onCodeResent(resent: StartAccountRecovery.PendingRecovery) {
        uiState.code.text = ""
        uiState.code.clearError()
        confirm.isEnabled = false
        resendAvailableAt.value = resent.verification.resendAvailableAt
    }

    private fun onResendError(error: Throwable) {
        when (error) {
            is EmailVerificationError.ResendTooSoon -> {
                showCodeError(AuthRes.strings.verify_email_resend_too_soon)
            }

            is Error.TooManyRequests -> {
                showCodeError(DesignSystem.strings.error_too_many_requests)
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun isResendWaiting(): Boolean {
        return resendAvailableAt.value > clock.now()
    }

    private fun observeResendAvailability() {
        resendAvailableAt
            .transformLatest { emitCountdown(it) }
            .safeOnEach { renderResend(it) }
            .observe()
    }

    private suspend fun FlowCollector<Duration>.emitCountdown(availableAt: Instant) {
        var remaining = availableAt - clock.now()
        while (remaining.isPositive()) {
            emit(remaining)
            delay(remaining.untilNextWholeSecond())
            remaining = availableAt - clock.now()
        }
        emit(Duration.ZERO)
    }

    private fun Duration.untilNextWholeSecond(): Duration {
        val fraction = this - inWholeSeconds.seconds
        return if (fraction.isPositive()) fraction else 1.seconds
    }

    private fun renderResend(remaining: Duration) {
        val isWaiting = remaining.isPositive()
        uiState.resendButton.isEnabled = !isWaiting && !uiState.resendButton.isLoading
        uiState.resendButton.text = if (isWaiting) {
            AuthRes.strings.verify_email_resend_countdown.format(remaining.toCountdown())
        } else {
            AuthRes.strings.verify_email_resend_button.desc()
        }
    }

    private fun Duration.toCountdown(): String {
        val totalSeconds = ceil(toDouble(DurationUnit.SECONDS)).toLong()
        val seconds = (totalSeconds % SECONDS_IN_MINUTE).toString().padStart(2, '0')
        return "${totalSeconds / SECONDS_IN_MINUTE}:$seconds"
    }

    private companion object {
        const val CODE_LENGTH = 6
        const val SECONDS_IN_MINUTE = 60
        const val RECOVERY_KEY = "account_recovery"
    }
}
