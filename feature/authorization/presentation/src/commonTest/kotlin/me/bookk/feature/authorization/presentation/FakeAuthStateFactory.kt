package me.bookk.feature.authorization.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.test.FakeAppBarState
import me.bookk.designsystem.test.FakeBooleanState
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.designsystem.test.FakeSingleSelectFieldState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocument
import me.bookk.feature.authorization.presentation.bootstrap.BootstrapNavigationDestination
import me.bookk.feature.authorization.presentation.bootstrap.state.BootstrapState
import me.bookk.feature.authorization.presentation.screen.changeemail.ChangeEmailDestinations
import me.bookk.feature.authorization.presentation.screen.changeemail.ChangeEmailState
import me.bookk.feature.authorization.presentation.screen.demo.DemoBusinessKindOption
import me.bookk.feature.authorization.presentation.screen.demo.DemoDestinations
import me.bookk.feature.authorization.presentation.screen.demo.DemoState
import me.bookk.feature.authorization.presentation.screen.demoended.DemoEndedDestinations
import me.bookk.feature.authorization.presentation.screen.demoended.DemoEndedState
import me.bookk.feature.authorization.presentation.screen.keepdemo.KeepDemoDestinations
import me.bookk.feature.authorization.presentation.screen.keepdemo.KeepDemoState
import me.bookk.feature.authorization.presentation.screen.restoreaccess.RestoreAccessDestinations
import me.bookk.feature.authorization.presentation.screen.restoreaccess.RestoreAccessState
import me.bookk.feature.authorization.presentation.screen.restoreaccesscode.RestoreAccessCodeDestinations
import me.bookk.feature.authorization.presentation.screen.restoreaccesscode.RestoreAccessCodeState
import me.bookk.feature.authorization.presentation.screen.verifyemail.VerifyEmailDestinations
import me.bookk.feature.authorization.presentation.screen.verifyemail.VerifyEmailState
import me.bookk.feature.authorization.presentation.sign_in.SignInNavigationDestination
import me.bookk.feature.authorization.presentation.sign_in.state.SignInState
import me.bookk.feature.authorization.presentation.sign_up.SignUpNavigationDestination
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpLegalDocumentState
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpLegalDocumentsState
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpState
import me.bookk.feature.authorization.presentation.troubleshoot.TroubleshootNavigationDestination
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootReason
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootState

internal class FakeAuthStateFactory : AuthStateFactory {
    override fun createSignUpState(): SignUpState {
        return FakeSignUpState()
    }

    override fun createSignUpLegalDocumentState(): SignUpLegalDocumentState {
        return FakeSignUpLegalDocumentState()
    }
    override fun createSignInState(): SignInState = FakeSignInState()

    override fun createDemoState(): DemoState {
        return FakeDemoState()
    }

    override fun createKeepDemoState(): KeepDemoState {
        return FakeKeepDemoState()
    }

    override fun createDemoEndedState(): DemoEndedState {
        return FakeDemoEndedState()
    }

    override fun createTroubleshootState(): TroubleshootState {
        return FakeTroubleshootState()
    }

    override fun createRestoreAccessState(): RestoreAccessState {
        return FakeRestoreAccessState()
    }

    override fun createRestoreAccessCodeState(): RestoreAccessCodeState {
        return FakeRestoreAccessCodeState()
    }

    override fun createBootstrapState(): BootstrapState = FakeBootstrapState()

    override fun createVerifyEmailState(): VerifyEmailState {
        return FakeVerifyEmailState()
    }

    override fun createChangeEmailState(): ChangeEmailState {
        return FakeChangeEmailState()
    }
}

internal class FakeRestoreAccessState : RestoreAccessState {
    override val appBar = FakeAppBarState()
    override var explanation: StringDesc = "".desc()
    override val email = FakeTextFieldState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<RestoreAccessDestinations>()
}

internal class FakeRestoreAccessCodeState : RestoreAccessCodeState {
    override val appBar = FakeAppBarState()
    override var explanation: StringDesc = "".desc()
    override val code = FakeTextFieldState()
    override val resendButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<RestoreAccessCodeDestinations>()
}

internal class FakeChangeEmailState : ChangeEmailState {
    override val appBar = FakeAppBarState()
    override var explanation: StringDesc = "".desc()
    override val email = FakeTextFieldState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<ChangeEmailDestinations>()
}

internal class FakeVerifyEmailState : VerifyEmailState {
    override val appBar = FakeAppBarState()
    override var codeSentMessage: StringDesc = "".desc()
    override val code = FakeTextFieldState()
    override val resendButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<VerifyEmailDestinations>()
}

internal class FakeBootstrapState : BootstrapState {
    override var colorScheme: BootstrapState.UIColorScheme = BootstrapState.UIColorScheme.SYSTEM
    override var startDestination: BootstrapNavigationDestination? = null
    override val notifications = FakeNotificationState()
}

internal class FakeSignInState : SignInState {
    override var demoHeadline: StringDesc = "".desc()
    override val demoButton = FakeButtonState()
    override var demoLength: StringDesc = "".desc()
    override var demoDescription: StringDesc = "".desc()
    override val signInButton = FakeButtonState()
    override val signUpButton = FakeButtonState()
    override val troubleshootButton = FakeButtonState()
    override val notification = FakeNotificationState()
    override val navigation = FakeNavigationState<SignInNavigationDestination>()
}

internal class FakeDemoState : DemoState {
    override val appBar = FakeAppBarState()
    override val businessKind = FakeSingleSelectFieldState<DemoBusinessKindOption>()
    override val legalAcceptance = FakeBooleanState()
    override var legalDocuments: SignUpLegalDocumentsState? = null
    override val reloadLegalDocuments = FakeButtonState()
    override val startButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<DemoDestinations>()
}

internal class FakeKeepDemoState : KeepDemoState {
    override val appBar = FakeAppBarState()
    override var explanation: StringDesc = "".desc()
    override val name = FakeTextFieldState()
    override val email = FakeTextFieldState()
    override val confirmButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<KeepDemoDestinations>()
}

internal class FakeDemoEndedState : DemoEndedState {
    override var headline: StringDesc = "".desc()
    override var message: StringDesc = "".desc()
    override val keepButton = FakeButtonState()
    override val logOutButton = FakeButtonState()
    override val signInButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<DemoEndedDestinations>()
}

internal class FakeSignUpState : SignUpState {
    override val legalAcceptance = FakeBooleanState()
    override var legalDocuments: SignUpLegalDocumentsState? = null
    override val reloadLegalDocuments = FakeButtonState()
    override val appBar = FakeAppBarState()
    override val name = FakeTextFieldState()
    override val email = FakeTextFieldState()
    override val whyNoPasswordButton = FakeButtonState()
    override val confirmButton = FakeButtonState()
    override val notification = FakeNotificationState()
    override val navigation = FakeNavigationState<SignUpNavigationDestination>()
}

internal class FakeTroubleshootState : TroubleshootState {
    override val appBar = FakeAppBarState()
    override var subtitle: StringDesc = "".desc()
    override var reasons: List<TroubleshootReason> = emptyList()
    override val contactSupportButton = FakeButtonState()
    override val restoreAccessButton = FakeButtonState()
    override val navigation = FakeNavigationState<TroubleshootNavigationDestination>()
}

internal class FakeSignUpLegalDocumentState : SignUpLegalDocumentState {
    override var document: SignUpLegalDocument? = null
    override var linkText: StringDesc = "".desc()
    override var linkUrl = ""
    override var onLinkClick: (() -> Unit)? = null
}
