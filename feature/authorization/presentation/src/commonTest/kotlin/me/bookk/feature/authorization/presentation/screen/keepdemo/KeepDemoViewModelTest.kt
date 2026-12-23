package me.bookk.feature.authorization.presentation.screen.keepdemo

import dev.icerock.moko.resources.desc.desc
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import me.bookk.android.designsystem.resources.DesignSystem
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
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.StartDemoUpgrade
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import me.bookk.feature.authorization.presentation.FakeValidateEmail
import me.bookk.feature.authorization.presentation.FakeValidateName
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import me.bookk.core.domain.entity.Error as DomainError

class KeepDemoViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture {
        val pendingUpgrade = StartDemoUpgrade.PendingDemoUpgrade(
            name = "Anna Smith",
            email = "anna@example.com",
            expiresAt = Instant.fromEpochSeconds(1_000),
            resendAvailableAt = Instant.fromEpochSeconds(100),
        )
        val startDemoUpgrade = mock<StartDemoUpgrade> {
            everySuspend { invoke(any(), any()) } returns pendingUpgrade
        }
        val logOut = mock<LogOut> { everySuspend { invoke() } returns Unit }
        val errorMapper = FakeErrorMapper()
        val sut = KeepDemoViewModel(
            startDemoUpgrade = startDemoUpgrade,
            validateName = FakeValidateName(),
            validateEmail = FakeValidateEmail(),
            logOut = logOut,
            stateFactory = FakeAuthStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )

        fun refuseWith(error: Throwable) {
            everySuspend { startDemoUpgrade(any(), any()) } throws error
        }

        fun submit(name: String = "Anna Smith", email: String = "anna@example.com") {
            type(name, email)
            sut.uiState.confirmButton.onClick?.invoke()
        }

        fun type(name: String, email: String) {
            (sut.uiState.name as FakeTextFieldState).type(name)
            (sut.uiState.email as FakeTextFieldState).type(email)
        }
    }

    @Test
    fun `can continue once the name and the email are filled in`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.type("Anna Smith", "")
        val withoutEmail = fixture.sut.uiState.confirmButton.isEnabled

        whenn()
        fixture.type("Anna Smith", "anna@example.com")

        then()
        assertFalse(withoutEmail)
        assertTrue(fixture.sut.uiState.confirmButton.isEnabled)
    }

    @Test
    fun `asks for the emailed code next`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.submit(name = " Anna Smith ", email = " anna@example.com ")

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.startDemoUpgrade("Anna Smith", "anna@example.com")
        }
        assertEquals(
            KeepDemoDestinations.VerifyEmail(fixture.pendingUpgrade),
            fixture.sut.uiState.navigation.navigationDestination.last(),
        )
    }

    @Test
    fun `sends nothing when the email is malformed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.submit(email = "anna")

        then()
        verifySuspend(VerifyMode.exactly(0)) { fixture.startDemoUpgrade(any(), any()) }
        assertEquals(
            AuthRes.strings.sign_up_email_error.desc(),
            fixture.sut.uiState.email.supportingTextRes,
        )
    }

    @Test
    fun `shows a refused email under its field`() = runUnitTest {
        given()
        val expected = mapOf(
            StartDemoUpgrade.Error.EmailAlreadyExist() to AuthRes.strings.sign_up_email_exist,
            StartDemoUpgrade.Error.InvalidEmailFormat() to AuthRes.strings.sign_up_email_error,
            StartDemoUpgrade.Error.EmailDomainUnsupported() to
                AuthRes.strings.sign_up_email_undeliverable,
            EmailVerificationError.Undeliverable() to AuthRes.strings.sign_up_email_undeliverable,
            EmailVerificationError.ResendTooSoon() to AuthRes.strings.verify_email_resend_too_soon,
            DomainError.TooManyRequests(
                Exception(),
            ) to DesignSystem.strings.error_too_many_requests,
        )

        whenn()
        val shown = expected.keys.map { error ->
            Fixture().apply {
                refuseWith(error)
                submit()
            }.sut.uiState.email.supportingTextRes
        }

        then()
        assertEquals(expected.values.map { it.desc() }, shown)
    }

    @Test
    fun `goes back when the account is a full one already`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.refuseWith(StartDemoUpgrade.Error.NotADemoAccount())

        whenn()
        fixture.submit()

        then()
        assertEquals(
            AuthRes.strings.keep_demo_already_kept.desc(),
            fixture.sut.uiState.notifications
                .assertSingle<PresentationNotification.GlobalMessage>().text,
        )
        assertEquals(
            KeepDemoDestinations.Back,
            fixture.sut.uiState.navigation.navigationDestination.last(),
        )
    }

    @Test
    fun `explains that the demo is over before it logs out`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.refuseWith(StartDemoUpgrade.Error.DemoOver())
        fixture.submit()
        verifySuspend(VerifyMode.exactly(0)) { fixture.logOut() }

        whenn()
        fixture.sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            .tap(ActionType.POSITIVE)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOut() }
    }

    @Test
    fun `reports any other failure and lets the user try again`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.refuseWith(TestException())

        whenn()
        fixture.submit()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertTrue(fixture.sut.uiState.confirmButton.isEnabled)
    }
}
