package me.bookk.feature.authorization.presentation.screen.verifyemail

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.TestCoroutineScheduler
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
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.tap
import me.bookk.feature.authorization.domain.api.FinishDemoUpgrade
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.StartDemoUpgrade
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class VerifyKeepDemoViewModelTest {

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
        val now = Instant.parse("2026-12-22T12:00:00Z")
        val clock = object : Clock {
            override fun now(): Instant {
                return now + scheduler.currentTime.milliseconds
            }
        }
        val startDemoUpgrade = mock<StartDemoUpgrade> {
            everySuspend { invoke(any(), any()) } returns pendingUpgrade(now + 60.seconds)
        }
        val finishDemoUpgrade = mock<FinishDemoUpgrade> {
            everySuspend { invoke(any()) } returns Unit
        }
        val logOut = mock<LogOut> { everySuspend { invoke() } returns Unit }

        val sut = VerifyEmailViewModel(
            initialRequest = VerifyEmailRequest.DemoUpgrade(pendingUpgrade(now)),
            finishSignUp = mock(),
            resendSignUpCode = mock(),
            startEmailChange = mock(),
            confirmEmailChange = mock(),
            startDemoUpgrade = startDemoUpgrade,
            finishDemoUpgrade = finishDemoUpgrade,
            logOut = logOut,
            clock = clock,
            stateFactory = FakeAuthStateFactory(),
            vmArgs = VmArgs(FakeErrorMapper()),
        )

        fun pendingUpgrade(resendAvailableAt: Instant): StartDemoUpgrade.PendingDemoUpgrade {
            return StartDemoUpgrade.PendingDemoUpgrade(
                name = "Anna Smith",
                email = "anna@example.com",
                expiresAt = now + 10.minutes,
                resendAvailableAt = resendAvailableAt,
            )
        }

        fun refuseCodeWith(error: Throwable) {
            everySuspend { finishDemoUpgrade(any()) } throws error
        }

        fun typeCode() {
            (sut.uiState.code as FakeTextFieldState).type("123456")
        }
    }

    @Test
    fun `describes where the code went and what comes next`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)

        whenn()
        val message = fixture.sut.uiState.codeSentMessage

        then()
        assertEquals(
            AuthRes.strings.keep_demo_verify_description.format("anna@example.com"),
            message,
        )
    }

    @Test
    fun `leaves the flow once the account is kept`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)

        whenn()
        fixture.typeCode()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.finishDemoUpgrade("123456") }
        assertEquals(
            VerifyEmailDestinations.DemoKept,
            fixture.sut.uiState.navigation.navigationDestination.last(),
        )
    }

    @Test
    fun `plays success haptic when the account is kept`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)

        whenn()
        fixture.typeCode()

        then()
        assertTrue(fixture.hasSuccessHaptic())
    }

    @Test
    fun `does not play success haptic when keeping the account fails`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.refuseCodeWith(EmailVerificationError.CodeInvalid())

        whenn()
        fixture.typeCode()

        then()
        assertEquals(false, fixture.hasSuccessHaptic())
    }

    private fun Fixture.hasSuccessHaptic(): Boolean {
        return PresentationNotification.SuccessHaptic in
            sut.uiState.notifications.presentationNotification
    }

    @Test
    fun `shows a refused code under its field`() = runUnitTest {
        given()
        val expected = mapOf(
            EmailVerificationError.CodeInvalid() to AuthRes.strings.verify_email_code_invalid,
            EmailVerificationError.CodeExpired() to AuthRes.strings.verify_email_code_expired,
            FinishDemoUpgrade.Error.ChallengeWindowExpired() to
                AuthRes.strings.verify_email_code_expired,
            FinishDemoUpgrade.Error.UpgradeNotStarted() to
                AuthRes.strings.verify_email_code_expired,
            FinishDemoUpgrade.Error.EmailAlreadyExist() to
                AuthRes.strings.verify_email_change_email_taken,
        )

        whenn()
        val shown = expected.keys.map { error ->
            Fixture(testScheduler).apply {
                refuseCodeWith(error)
                typeCode()
            }.sut.uiState.code.supportingTextRes
        }

        then()
        assertEquals(expected.values.map { it.desc() }, shown)
    }

    @Test
    fun `reports a passkey that could not be created or checked`() = runUnitTest {
        given()
        val errors = listOf(
            FinishDemoUpgrade.Error.PasskeyCreationFailed(),
            FinishDemoUpgrade.Error.PasskeyVerificationFailed(),
        )

        whenn()
        val messages = errors.map { error ->
            Fixture(testScheduler).apply {
                refuseCodeWith(error)
                typeCode()
            }.sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message
        }

        then()
        assertEquals(List(2) { AuthRes.strings.sign_up_passkey_failed.desc() }, messages)
    }

    @Test
    fun `leaves the flow when the account is a full one already`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.refuseCodeWith(FinishDemoUpgrade.Error.NotADemoAccount())

        whenn()
        fixture.typeCode()

        then()
        assertEquals(
            AuthRes.strings.keep_demo_already_kept.desc(),
            fixture.sut.uiState.notifications
                .assertSingle<PresentationNotification.GlobalMessage>().text,
        )
        assertEquals(
            VerifyEmailDestinations.DemoKept,
            fixture.sut.uiState.navigation.navigationDestination.last(),
        )
    }

    @Test
    fun `explains that the demo is over before it logs out`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)
        fixture.refuseCodeWith(FinishDemoUpgrade.Error.DemoOver())
        fixture.typeCode()
        verifySuspend(VerifyMode.exactly(0)) { fixture.logOut() }

        whenn()
        fixture.sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            .tap(ActionType.POSITIVE)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOut() }
    }

    @Test
    fun `sends a new code to the same address`() = runUnitTest {
        given()
        val fixture = Fixture(testScheduler)

        whenn()
        fixture.sut.uiState.resendButton.onClick?.invoke()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.startDemoUpgrade("Anna Smith", "anna@example.com")
        }
    }
}
