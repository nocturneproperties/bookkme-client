package me.bookk.feature.authorization.presentation.screen.restoreaccesscode

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import library.device.api.DeviceFacade
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.tap
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.feature.authorization.domain.api.FinishAccountRecovery
import me.bookk.feature.authorization.domain.api.StartAccountRecovery
import me.bookk.feature.authorization.domain.entity.EmailVerification
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RestoreAccessCodeViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture(
        private val scheduler: TestCoroutineScheduler,
    ) {
        val start = Instant.parse("2026-12-24T12:00:00Z")
        val startAccountRecovery = mock<StartAccountRecovery>()
        val finishAccountRecovery = mock<FinishAccountRecovery>()
        val deviceFacade = mock<DeviceFacade> {
            every { openUrlPreview(any()) } returns Unit
        }
        val errorMapper = FakeErrorMapper()
        val clock = object : Clock {
            override fun now(): Instant {
                return start + scheduler.currentTime.milliseconds
            }
        }

        fun pendingRecovery(): StartAccountRecovery.PendingRecovery {
            return StartAccountRecovery.PendingRecovery(
                email = "john@example.com",
                maskedEmail = "j***@example.com",
                verification = EmailVerification(
                    id = Uuid.parse("00000000-0000-0000-0000-0000000000e1"),
                    expiresAt = clock.now() + 10.minutes,
                    resendAvailableAt = clock.now() + 60.seconds,
                ),
            )
        }

        fun sut(): RestoreAccessCodeViewModel {
            return RestoreAccessCodeViewModel(
                pendingRecovery = pendingRecovery(),
                startAccountRecovery = startAccountRecovery,
                finishAccountRecovery = finishAccountRecovery,
                deviceFacade = deviceFacade,
                clock = clock,
                stateFactory = FakeAuthStateFactory(),
                vmArgs = VmArgs(errorMapper),
            )
        }

        fun stubRestored() {
            everySuspend { finishAccountRecovery(any()) } returns Unit
        }

        fun stubRefused(error: Throwable) {
            everySuspend { finishAccountRecovery(any()) } throws error
        }
    }

    private val RestoreAccessCodeViewModel.code: FakeTextFieldState
        get() = uiState.code as FakeTextFieldState

    private val RestoreAccessCodeViewModel.confirmAction: AppBarActionState
        get() = uiState.appBar.actions.items.single {
            it.contentDescription == AuthRes.strings.verify_email_confirm_button.desc()
        }

    private fun RestoreAccessCodeViewModel.hasSuccessHaptic(): Boolean {
        return PresentationNotification.SuccessHaptic in
            uiState.notifications.presentationNotification
    }

    private fun RestoreAccessCodeViewModel.assertCodeRejected(expected: StringDesc) {
        assertEquals("", uiState.code.text)
        assertEquals(expected, uiState.code.supportingTextRes)
        assertEquals(ValidationState.ERROR, uiState.code.validationState)
    }

    private fun TestScope.resendAfterCountdown(sut: RestoreAccessCodeViewModel) {
        advanceTimeBy(60.seconds)
        runCurrent()
        sut.uiState.resendButton.onClick?.invoke()
    }

    @Test
    fun `says a code was sent to the masked address only if recovery is open`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AuthRes.strings.restore_access_code_explanation.format("j***@example.com"),
            sut.uiState.explanation,
        )
        assertFalse(sut.confirmAction.isEnabled)
    }

    @Test
    fun `shows a large title`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(TopBarSize.LARGE, sut.uiState.appBar.size)
    }

    @Test
    fun `labels the code field without a hint`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AuthRes.strings.verify_email_code_label.desc(), sut.uiState.code.label)
        assertEquals("".desc(), sut.uiState.code.placeholder)
    }

    @Test
    fun `finishes recovery once six digits are typed`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRestored()
        val sut = fixture.sut()

        whenn()
        sut.code.type("123 456")

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.finishAccountRecovery("123456") }
    }

    @Test
    fun `waits for the whole code`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        val sut = fixture.sut()

        whenn()
        sut.code.type("12345")

        then()
        assertFalse(sut.confirmAction.isEnabled)
        verifySuspend(VerifyMode.not) { fixture.finishAccountRecovery(any()) }
    }

    @Test
    fun `plays success haptic when access is restored`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRestored()
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")

        then()
        assertTrue(sut.hasSuccessHaptic())
    }

    @Test
    fun `does not play success haptic when restoring access fails`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(TestException())
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")

        then()
        assertFalse(sut.hasSuccessHaptic())
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `clears a wrong code and explains it`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(EmailVerificationError.CodeInvalid())
        val sut = fixture.sut()

        whenn()
        sut.code.type("000000")

        then()
        sut.assertCodeRejected(AuthRes.strings.verify_email_code_invalid.desc())
    }

    @Test
    fun `asks for a new code when the code expired`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(EmailVerificationError.CodeExpired())
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")

        then()
        sut.assertCodeRejected(AuthRes.strings.verify_email_code_expired.desc())
    }

    @Test
    fun `asks for a new code when the passkey challenge expired`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(FinishAccountRecovery.Error.ChallengeWindowExpired())
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")

        then()
        sut.assertCodeRejected(AuthRes.strings.verify_email_code_expired.desc())
    }

    @Test
    fun `suggests signing in when the new passkey may already work`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(FinishAccountRecovery.Error.RecoveryUnconfirmed())
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")

        then()
        sut.assertCodeRejected(AuthRes.strings.restore_access_unconfirmed.desc())
    }

    @Test
    fun `asks for a new code when the recovery was lost`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(FinishAccountRecovery.Error.RecoveryNotStarted())
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")

        then()
        sut.assertCodeRejected(AuthRes.strings.verify_email_code_expired.desc())
    }

    @Test
    fun `explains too many wrong codes`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(EmailVerificationError.AttemptsExceeded())
        val sut = fixture.sut()

        whenn()
        sut.code.type("000000")

        then()
        sut.assertCodeRejected(AuthRes.strings.verify_email_attempts_exceeded.desc())
    }

    @Test
    fun `asks for a new code when the new passkey is refused`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(FinishAccountRecovery.Error.PasskeyVerificationFailed())
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")

        then()
        sut.assertCodeRejected(AuthRes.strings.restore_access_passkey_rejected.desc())
    }

    @Test
    fun `keeps the code for another try when the passkey could not be created`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(FinishAccountRecovery.Error.PasskeyCreationFailed())
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(AuthRes.strings.restore_access_passkey_failed.desc(), message.message)
        assertEquals("123456", sut.uiState.code.text)
        assertTrue(sut.confirmAction.isEnabled)
    }

    @Test
    fun `leads to support when recovery is closed`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.stubRefused(FinishAccountRecovery.Error.RecoveryClosed())
        val sut = fixture.sut()

        whenn()
        sut.code.type("123456")
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        message.tap(ActionType.POSITIVE)

        then()
        assertEquals(AuthRes.strings.restore_access_closed.desc(), message.message)
        verify { fixture.deviceFacade.openUrlPreview("https://bookkme.com/contact") }
    }

    @Test
    fun `sends the person to sign in when access is restored but signing in failed`() =
        runUnitTest {
            given()
            val fixture = Fixture(testScheduler)
            fixture.stubRefused(FinishAccountRecovery.Error.SignInFailed())
            val sut = fixture.sut()

            whenn()
            sut.code.type("123456")

            then()
            val message =
                sut.uiState.notifications.assertSingle<PresentationNotification.GlobalMessage>()
            assertEquals(AuthRes.strings.restore_access_sign_in.desc(), message.text)
            assertEquals(
                RestoreAccessCodeDestinations.SignIn,
                sut.uiState.navigation.navigationDestination.single(),
            )
        }

    @Test
    fun `counts down until a new code can be requested`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        val sut = fixture.sut()

        whenn()
        advanceTimeBy(15.seconds)
        runCurrent()

        then()
        assertFalse(sut.uiState.resendButton.isEnabled)
        assertEquals(
            AuthRes.strings.verify_email_resend_countdown.format("0:45"),
            sut.uiState.resendButton.text,
        )
    }

    @Test
    fun `requests a new code for the same address`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        val sut = fixture.sut()
        everySuspend { fixture.startAccountRecovery(any()) } returns
            fixture.pendingRecovery()

        whenn()
        resendAfterCountdown(sut)

        then()
        verifySuspend { fixture.startAccountRecovery("john@example.com") }
    }

    @Test
    fun `explains a new code requested too soon`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        everySuspend { fixture.startAccountRecovery(any()) } throws
            EmailVerificationError.ResendTooSoon()
        val sut = fixture.sut()

        whenn()
        resendAfterCountdown(sut)

        then()
        assertEquals(
            AuthRes.strings.verify_email_resend_too_soon.desc(),
            sut.uiState.code.supportingTextRes,
        )
    }
}
