package me.bookk.feature.authorization.presentation.screen.keepdemo

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import library.validation.api.ValidateEmail
import library.validation.api.ValidateEmail.Result.Invalid.Format.isValid
import library.validation.api.ValidateName
import library.validation.api.ValidateName.Result.Invalid.Length.isValid
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.domain.entity.Error
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.validate
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.StartDemoUpgrade
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.presentation.AuthStateFactory

class KeepDemoViewModel(
    private val startDemoUpgrade: StartDemoUpgrade,
    private val validateName: ValidateName,
    private val validateEmail: ValidateEmail,
    private val logOut: LogOut,
    stateFactory: AuthStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: KeepDemoState = stateFactory.createKeepDemoState().setup()

    private fun KeepDemoState.setup() = apply {
        appBar.title = DesignSystem.strings.demo_keep_account.desc()
        appBar.size = TopBarSize.LARGE
        appBar.onBackClick = weakVMClosure { it.goBack() }
        explanation = AuthRes.strings.keep_demo_explanation.desc()
        setupName()
        setupEmail()
        confirmButton.text = AuthRes.strings.sign_up_continue_button.desc()
        confirmButton.isEnabled = false
        confirmButton.onClick = weakVMClosure { it.submit() }
    }

    private fun KeepDemoState.setupName() {
        name.label = AuthRes.strings.sign_up_full_name.desc()
        name.placeholder = name.label
        name.onTextChanged = weakVMClosure { vm, text -> vm.onNameChanged(text) }
    }

    private fun KeepDemoState.setupEmail() {
        email.label = AuthRes.strings.sign_up_email.desc()
        email.placeholder = email.label
        email.inputType = InputType.EMAIL
        email.onTextChanged = weakVMClosure { vm, text -> vm.onEmailChanged(text) }
    }

    private fun goBack() {
        uiState.navigation.push(KeepDemoDestinations.Back)
    }

    private fun onNameChanged(text: String) {
        uiState.name.text = text
        uiState.name.clearError()
        renderConfirmAvailability()
    }

    private fun onEmailChanged(text: String) {
        uiState.email.text = text
        uiState.email.clearError()
        renderConfirmAvailability()
    }

    private fun renderConfirmAvailability() {
        uiState.confirmButton.isEnabled = !uiState.confirmButton.isLoading &&
            uiState.name.text.isNotBlank() && uiState.email.text.isNotBlank()
    }

    private fun submit() {
        val name = uiState.name.text.trim()
        val email = uiState.email.text.trim()
        if (!isFormValid(name, email)) return

        launch(
            key = START_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { uiState.confirmButton.startLoading() },
            call = { startDemoUpgrade(name, email) },
            onComplete = { uiState.navigation.push(KeepDemoDestinations.VerifyEmail(it)) },
            onError = ::onStartError,
            onTerminate = {
                uiState.confirmButton.isLoading = false
                renderConfirmAvailability()
            },
        )
    }

    private fun isFormValid(name: String, email: String): Boolean {
        val isNameValid = uiState.name.validate(
            AuthRes.strings.sign_up_name_error.desc().takeIf { !validateName(name).isValid },
        )
        val isEmailValid = uiState.email.validate(
            AuthRes.strings.sign_up_email_error.desc().takeIf { !validateEmail(email).isValid },
        )
        return isNameValid && isEmailValid
    }

    private fun onStartError(error: Throwable) {
        when (error) {
            is StartDemoUpgrade.Error.EmailAlreadyExist -> {
                showEmailError(AuthRes.strings.sign_up_email_exist)
            }

            is StartDemoUpgrade.Error.InvalidEmailFormat -> {
                showEmailError(AuthRes.strings.sign_up_email_error)
            }

            is StartDemoUpgrade.Error.EmailDomainUnsupported,
            is EmailVerificationError.Undeliverable,
            -> {
                showEmailError(AuthRes.strings.sign_up_email_undeliverable)
            }

            is EmailVerificationError.ResendTooSoon -> {
                showEmailError(AuthRes.strings.verify_email_resend_too_soon)
            }

            is Error.TooManyRequests -> {
                showEmailError(DesignSystem.strings.error_too_many_requests)
            }

            is StartDemoUpgrade.Error.NotADemoAccount -> {
                onAlreadyKept()
            }

            is StartDemoUpgrade.Error.DemoOver -> {
                uiState.notifications.add(demoOverMessage(weakVMClosure { it.leaveDemo() }))
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun showEmailError(message: StringResource) {
        uiState.email.showError(message.desc())
    }

    private fun onAlreadyKept() {
        uiState.notifications.add(
            PresentationNotification.GlobalMessage(
                text = AuthRes.strings.keep_demo_already_kept.desc(),
                state = PresentationNotification.GlobalMessage.State.INFO,
            ),
        )
        goBack()
    }

    private fun leaveDemo() {
        launch(
            key = LEAVE_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { logOut() },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private companion object {
        const val START_KEY = "start_demo_upgrade"
        const val LEAVE_KEY = "leave_demo"
    }
}
