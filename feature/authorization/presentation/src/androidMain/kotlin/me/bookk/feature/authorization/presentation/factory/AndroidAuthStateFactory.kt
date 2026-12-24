package me.bookk.feature.authorization.presentation.factory

import me.bookk.feature.authorization.presentation.AuthStateFactory
import me.bookk.feature.authorization.presentation.bootstrap.AndroidBootstrapState
import me.bookk.feature.authorization.presentation.bootstrap.state.BootstrapState
import me.bookk.feature.authorization.presentation.screen.changeemail.AndroidChangeEmailState
import me.bookk.feature.authorization.presentation.screen.changeemail.ChangeEmailState
import me.bookk.feature.authorization.presentation.screen.demo.AndroidDemoState
import me.bookk.feature.authorization.presentation.screen.demo.DemoState
import me.bookk.feature.authorization.presentation.screen.demoended.AndroidDemoEndedState
import me.bookk.feature.authorization.presentation.screen.demoended.DemoEndedState
import me.bookk.feature.authorization.presentation.screen.keepdemo.AndroidKeepDemoState
import me.bookk.feature.authorization.presentation.screen.keepdemo.KeepDemoState
import me.bookk.feature.authorization.presentation.screen.restoreaccess.AndroidRestoreAccessState
import me.bookk.feature.authorization.presentation.screen.restoreaccess.RestoreAccessState
import me.bookk.feature.authorization.presentation.screen.restoreaccesscode.AndroidRestoreAccessCodeState
import me.bookk.feature.authorization.presentation.screen.restoreaccesscode.RestoreAccessCodeState
import me.bookk.feature.authorization.presentation.screen.verifyemail.AndroidVerifyEmailState
import me.bookk.feature.authorization.presentation.screen.verifyemail.VerifyEmailState
import me.bookk.feature.authorization.presentation.sign_in.AndroidSignInState
import me.bookk.feature.authorization.presentation.sign_in.state.SignInState
import me.bookk.feature.authorization.presentation.sign_up.AndroidSignUpLegalDocumentState
import me.bookk.feature.authorization.presentation.sign_up.AndroidSignUpState
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpLegalDocumentState
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpState
import me.bookk.feature.authorization.presentation.troubleshoot.AndroidTroubleshootState
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootState

class AndroidAuthStateFactory : AuthStateFactory {
    override fun createSignUpState(): SignUpState {
        return AndroidSignUpState()
    }

    override fun createSignUpLegalDocumentState(): SignUpLegalDocumentState {
        return AndroidSignUpLegalDocumentState()
    }

    override fun createSignInState(): SignInState {
        return AndroidSignInState()
    }

    override fun createDemoState(): DemoState {
        return AndroidDemoState()
    }

    override fun createKeepDemoState(): KeepDemoState {
        return AndroidKeepDemoState()
    }

    override fun createDemoEndedState(): DemoEndedState {
        return AndroidDemoEndedState()
    }

    override fun createBootstrapState(): BootstrapState {
        return AndroidBootstrapState()
    }

    override fun createTroubleshootState(): TroubleshootState {
        return AndroidTroubleshootState()
    }

    override fun createRestoreAccessState(): RestoreAccessState {
        return AndroidRestoreAccessState()
    }

    override fun createRestoreAccessCodeState(): RestoreAccessCodeState {
        return AndroidRestoreAccessCodeState()
    }

    override fun createVerifyEmailState(): VerifyEmailState {
        return AndroidVerifyEmailState()
    }

    override fun createChangeEmailState(): ChangeEmailState {
        return AndroidChangeEmailState()
    }
}
