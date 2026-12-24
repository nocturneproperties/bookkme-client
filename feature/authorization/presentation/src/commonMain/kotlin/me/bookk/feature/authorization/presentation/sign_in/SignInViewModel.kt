package me.bookk.feature.authorization.presentation.sign_in

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.resources.icon.play
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.authorization.domain.api.SignIn
import me.bookk.feature.authorization.presentation.AuthStateFactory
import me.bookk.feature.authorization.presentation.sign_in.state.SignInEventListener
import me.bookk.feature.authorization.presentation.sign_in.state.SignInState

class SignInViewModel(
    private val signIn: SignIn,
    stateFactory: AuthStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs),
    SignInEventListener {

    val uiState: SignInState = stateFactory.createSignInState().setup()

    private fun SignInState.setup() = apply {
        setupDemoOffer()
        signInButton.text = AuthRes.strings.sign_in_passkey_button.desc()
        troubleshootButton.text = AuthRes.strings.sign_in_troubleshoot_button.desc()
        signUpButton.text = AuthRes.strings.sign_in_sign_up_button.desc()
    }

    private fun SignInState.setupDemoOffer() {
        demoHeadline = AuthRes.strings.sign_in_demo_headline.desc()
        demoButton.icon = ImageDesc.play
        demoButton.text = AuthRes.strings.sign_in_demo_button.desc()
        demoButton.onClick = weakVMClosure {
            it.uiState.navigation.push(SignInNavigationDestination.Demo)
        }
        demoLength = AuthRes.strings.sign_in_demo_length.desc()
        demoDescription = AuthRes.strings.sign_in_demo_description.desc()
    }

    override fun onBackClick() {
        uiState.navigation.push(SignInNavigationDestination.Main)
    }

    override fun onSignInClick() {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.signInButton.startLoading() },
            call = { signIn() },
            onError = {
                val message = if (it is SignIn.Error) {
                    val message = when (it) {
                        is SignIn.Error.NoAccountForThisPasskey -> {
                            AuthRes.strings.sign_in_error_no_account
                        }

                        is SignIn.Error.PasskeyVerificationFailed -> {
                            AuthRes.strings.sign_in_error_passkey_verification
                        }

                        is SignIn.Error.NoCredentialsAvailable -> {
                            AuthRes.strings.sign_in_error_no_passkeys_on_device
                        }
                    }.desc()
                    PresentationNotification.Message(
                        message = message,
                        buttons = listOf(
                            ButtonDescriptor(text = DesignSystem.strings.action_ok.desc()),
                        ),
                    )
                } else {
                    errorMapper.mapToNotification(it)
                }
                uiState.notification.add(message)
            },
            onTerminate = { uiState.signInButton.stopLoading() },
        )
    }
}
