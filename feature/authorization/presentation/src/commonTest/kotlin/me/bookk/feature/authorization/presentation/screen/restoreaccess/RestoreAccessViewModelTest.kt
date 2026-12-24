package me.bookk.feature.authorization.presentation.screen.restoreaccess

import dev.icerock.moko.resources.desc.StringDesc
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
import me.bookk.core.domain.entity.Error
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.feature.authorization.domain.api.StartAccountRecovery
import me.bookk.feature.authorization.domain.entity.EmailVerification
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import me.bookk.feature.authorization.presentation.FakeValidateEmail
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RestoreAccessViewModelTest {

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
        val startAccountRecovery = mock<StartAccountRecovery>()
        val errorMapper = FakeErrorMapper()
        val pendingRecovery = StartAccountRecovery.PendingRecovery(
            email = "john@example.com",
            maskedEmail = "j***@example.com",
            verification = EmailVerification(
                id = Uuid.parse("00000000-0000-0000-0000-0000000000d4"),
                expiresAt = Instant.fromEpochSeconds(1_000),
                resendAvailableAt = Instant.fromEpochSeconds(100),
            ),
        )

        fun sut(): RestoreAccessViewModel {
            return RestoreAccessViewModel(
                startAccountRecovery = startAccountRecovery,
                validateEmail = FakeValidateEmail(),
                stateFactory = FakeAuthStateFactory(),
                vmArgs = VmArgs(errorMapper),
            )
        }

        fun stubStarted() {
            everySuspend { startAccountRecovery(any()) } returns pendingRecovery
        }

        fun stubRefused(error: Throwable) {
            everySuspend { startAccountRecovery(any()) } throws error
        }
    }

    private val RestoreAccessViewModel.email: FakeTextFieldState
        get() = uiState.email as FakeTextFieldState

    private val RestoreAccessViewModel.sendCodeAction: AppBarActionState
        get() = uiState.appBar.actions.items.single {
            it.contentDescription == AuthRes.strings.change_email_continue_button.desc()
        }

    private fun RestoreAccessViewModel.submit(address: String = "john@example.com") {
        email.type(address)
        sendCodeAction.onClick()
    }

    private fun RestoreAccessViewModel.assertEmailError(expected: StringDesc) {
        assertEquals(expected, uiState.email.supportingTextRes)
        assertEquals(ValidationState.ERROR, uiState.email.validationState)
    }

    @Test
    fun `explains that support opens recovery first`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AuthRes.strings.restore_access_title.desc(), sut.uiState.appBar.title)
        assertEquals(AuthRes.strings.restore_access_explanation.desc(), sut.uiState.explanation)
        assertFalse(sut.sendCodeAction.isEnabled)
    }

    @Test
    fun `shows a large title`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(TopBarSize.LARGE, sut.uiState.appBar.size)
    }

    @Test
    fun `labels the email field without a hint`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AuthRes.strings.sign_up_email.desc(), sut.uiState.email.label)
        assertEquals("".desc(), sut.uiState.email.placeholder)
    }

    @Test
    fun `enables sending a code once an address is typed`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.email.type("j")

        then()
        assertTrue(sut.sendCodeAction.isEnabled)
    }

    @Test
    fun `shows a format error without requesting a code`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.submit("not-an-email")

        then()
        sut.assertEmailError(AuthRes.strings.sign_up_email_error.desc())
        verifySuspend(VerifyMode.not) { fixture.startAccountRecovery(any()) }
    }

    @Test
    fun `opens the code screen for the typed address`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStarted()
        val sut = fixture.sut()

        whenn()
        sut.submit()

        then()
        verifySuspend { fixture.startAccountRecovery("john@example.com") }
        val destination = assertIs<RestoreAccessDestinations.EnterCode>(
            sut.uiState.navigation.navigationDestination.single(),
        )
        assertSame(fixture.pendingRecovery, destination.pendingRecovery)
    }

    @Test
    fun `shows an address refused by the server inline`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(StartAccountRecovery.Error.InvalidEmailFormat())
        val sut = fixture.sut()

        whenn()
        sut.submit()

        then()
        sut.assertEmailError(AuthRes.strings.sign_up_email_error.desc())
    }

    @Test
    fun `shows an address on an unsupported domain inline`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(StartAccountRecovery.Error.EmailDomainUnsupported())
        val sut = fixture.sut()

        whenn()
        sut.submit()

        then()
        sut.assertEmailError(AuthRes.strings.sign_up_email_undeliverable.desc())
    }

    @Test
    fun `explains a code requested too soon inline`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(EmailVerificationError.ResendTooSoon())
        val sut = fixture.sut()

        whenn()
        sut.submit()

        then()
        sut.assertEmailError(AuthRes.strings.verify_email_resend_too_soon.desc())
    }

    @Test
    fun `explains rate limiting inline`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(Error.TooManyRequests(Exception()))
        val sut = fixture.sut()

        whenn()
        sut.submit()

        then()
        sut.assertEmailError(DesignSystem.strings.error_too_many_requests.desc())
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows a mapped error and allows another try when the request fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(TestException())
        val sut = fixture.sut()

        whenn()
        sut.submit()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertTrue(sut.sendCodeAction.isEnabled)
        assertFalse(sut.sendCodeAction.isLoading)
    }

    @Test
    fun `goes back to the troubleshooting screen`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            RestoreAccessDestinations.Back,
            sut.uiState.navigation.navigationDestination.single(),
        )
    }
}
