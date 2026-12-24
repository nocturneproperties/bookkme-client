package me.bookk.feature.authorization.presentation

import me.bookk.feature.authorization.presentation.bootstrap.state.BootstrapState
import me.bookk.feature.authorization.presentation.screen.demo.DemoState
import me.bookk.feature.authorization.presentation.screen.demoended.DemoEndedState
import me.bookk.feature.authorization.presentation.screen.keepdemo.KeepDemoState
import me.bookk.feature.authorization.presentation.screen.restoreaccess.RestoreAccessState
import me.bookk.feature.authorization.presentation.screen.restoreaccesscode.RestoreAccessCodeState
import me.bookk.feature.authorization.presentation.sign_in.state.SignInState
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpLegalDocumentState
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpState
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootState

interface AuthStateFactory : EmailVerificationStateFactory {
    fun createSignUpState(): SignUpState
    fun createSignUpLegalDocumentState(): SignUpLegalDocumentState
    fun createSignInState(): SignInState
    fun createDemoState(): DemoState
    fun createKeepDemoState(): KeepDemoState
    fun createDemoEndedState(): DemoEndedState
    fun createTroubleshootState(): TroubleshootState
    fun createRestoreAccessState(): RestoreAccessState
    fun createRestoreAccessCodeState(): RestoreAccessCodeState
    fun createBootstrapState(): BootstrapState
}
