package me.bookk.feature.authorization.presentation.screen.restoreaccess

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import library.validation.api.ValidateEmail
import library.validation.api.ValidateEmail.Result.Invalid.Format.isValid
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.domain.entity.Error
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.authorization.domain.api.StartAccountRecovery
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.presentation.AuthStateFactory

class RestoreAccessViewModel(
    private val startAccountRecovery: StartAccountRecovery,
    private val validateEmail: ValidateEmail,
    stateFactory: AuthStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: RestoreAccessState = stateFactory.createRestoreAccessState().setup()
    private val sendCode: AppBarActionState = uiState.appBar.addAction(
        contentDescription = AuthRes.strings.change_email_continue_button.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.submit() },
    )

    private fun RestoreAccessState.setup() = apply {
        appBar.title = AuthRes.strings.restore_access_title.desc()
        appBar.size = TopBarSize.LARGE
        appBar.onBackClick =
            weakVMClosure { it.uiState.navigation.push(RestoreAccessDestinations.Back) }
        explanation = AuthRes.strings.restore_access_explanation.desc()
        email.label = AuthRes.strings.sign_up_email.desc()
        email.inputType = InputType.EMAIL
        email.onTextChanged = weakVMClosure { vm, text -> vm.onEmailChanged(text) }
    }

    private fun onEmailChanged(text: String) {
        uiState.email.text = text
        uiState.email.clearError()
        sendCode.isEnabled = text.isNotBlank()
    }

    private fun submit() {
        val email = uiState.email.text
        if (!validateEmail(email.trim()).isValid) {
            showEmailError(AuthRes.strings.sign_up_email_error)
            return
        }

        launch(
            key = START_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { sendCode.startLoading() },
            call = { startAccountRecovery(email) },
            onComplete = { uiState.navigation.push(RestoreAccessDestinations.EnterCode(it)) },
            onError = ::onStartError,
            onTerminate = { sendCode.stopLoading() },
        )
    }

    private fun onStartError(error: Throwable) {
        when (error) {
            is StartAccountRecovery.Error.InvalidEmailFormat -> {
                showEmailError(AuthRes.strings.sign_up_email_error)
            }

            is StartAccountRecovery.Error.EmailDomainUnsupported -> {
                showEmailError(AuthRes.strings.sign_up_email_undeliverable)
            }

            is EmailVerificationError.ResendTooSoon -> {
                showEmailError(AuthRes.strings.verify_email_resend_too_soon)
            }

            is Error.TooManyRequests -> {
                showEmailError(DesignSystem.strings.error_too_many_requests)
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun showEmailError(message: StringResource) {
        uiState.email.showError(message.desc())
    }

    private companion object {
        const val START_KEY = "start_account_recovery"
    }
}
