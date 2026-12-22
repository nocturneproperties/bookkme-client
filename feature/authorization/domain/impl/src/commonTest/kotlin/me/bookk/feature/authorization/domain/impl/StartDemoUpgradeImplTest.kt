package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.StartDemoUpgrade
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeDataSource
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.business.domain.api.business.ForgetDemo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StartDemoUpgradeImplTest {

    private class Fixture(
        isDemoEnded: Boolean = false,
    ) {
        val demoEnded = MutableStateFlow(isDemoEnded)
        val demoUpgradeDataSource = mock<DemoUpgradeDataSource> {
            everySuspend { startUpgrade(any(), any(), any()) } returns stubSignUpChallenge()
        }
        val authorizationDataSource = mock<AuthorizationDataSource> {
            every { isDemoEndedFlow() } returns demoEnded
            everySuspend { getRefreshToken() } returns "refresh"
            everySuspend { clearDemoEnded() } returns Unit
        }
        val forgetDemo = mock<ForgetDemo> { everySuspend { invoke() } returns Unit }
        val sessionDataSource = InMemorySignUpSessionDataSource()
        val sut = StartDemoUpgradeImpl(
            demoUpgradeDataSource,
            authorizationDataSource,
            forgetDemo,
            sessionDataSource,
        )

        fun rejectWith(code: Int) {
            everySuspend { demoUpgradeDataSource.startUpgrade(any(), any(), any()) } throws
                Error.BusinessError(code, "rejected")
        }
    }

    @Test
    fun `asks for a code for the trimmed name and email`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val pending = fixture.sut(" John Doe ", " john@example.com ")

        then()
        verifySuspend {
            fixture.demoUpgradeDataSource.startUpgrade("John Doe", "john@example.com", null)
        }
        assertEquals("John Doe" to "john@example.com", pending.name to pending.email)
        assertEquals(stubEmailVerification().expiresAt, pending.expiresAt)
        assertEquals(stubEmailVerification().resendAvailableAt, pending.resendAvailableAt)
    }

    @Test
    fun `keeps the challenge for the finish step and drops an earlier passkey`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut("John Doe", "john@example.com")

        then()
        val session = fixture.sessionDataSource.session
        assertEquals("req-id", session?.challenge?.requestId)
        assertEquals("John Doe", session?.userData?.name)
        assertNull(session?.attestation)
    }

    @Test
    fun `identifies the device by its refresh token once the demo ended`() = runUnitTest {
        given()
        val fixture = Fixture(isDemoEnded = true)

        whenn()
        fixture.sut("John Doe", "john@example.com")

        then()
        verifySuspend(VerifyMode.exhaustiveOrder) {
            fixture.demoUpgradeDataSource.startUpgrade("John Doe", "john@example.com", "refresh")
        }
    }

    @Test
    fun `asks again with the refresh token when the demo ends during the request`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.demoUpgradeDataSource.startUpgrade(any(), any(), null)
        } calls {
            fixture.demoEnded.value = true
            throw Error.Unauthorized(Exception())
        }

        whenn()
        val pending = fixture.sut("John Doe", "john@example.com")

        then()
        verifySuspend(VerifyMode.order) {
            fixture.demoUpgradeDataSource.startUpgrade("John Doe", "john@example.com", null)
            fixture.demoUpgradeDataSource.startUpgrade("John Doe", "john@example.com", "refresh")
        }
        assertEquals("john@example.com", pending.email)
    }

    @Test
    fun `passes on a rejected session while the demo runs`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.demoUpgradeDataSource.startUpgrade(any(), any(), any()) } throws
            Error.Unauthorized(Exception())

        whenn()
        val failure = runCatching { fixture.sut("John Doe", "john@example.com") }.exceptionOrNull()

        then()
        assertTrue(failure is Error.Unauthorized)
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.demoUpgradeDataSource.startUpgrade(any(), any(), any())
        }
    }

    @Test
    fun `an ended demo that the server no longer knows is over`() = runUnitTest {
        given()
        val fixture = Fixture().apply { demoEnded.value = true }
        everySuspend { fixture.demoUpgradeDataSource.startUpgrade(any(), any(), any()) } throws
            Error.Unauthorized(Exception())

        whenn()
        val failure = runCatching { fixture.sut("John Doe", "john@example.com") }.exceptionOrNull()

        then()
        assertTrue(failure is StartDemoUpgrade.Error.DemoOver)
    }

    @Test
    fun `maps every refusal to its own error`() = runUnitTest {
        given()
        val expected = mapOf(
            AuthErrorCodes.EMAIL_EXIST to StartDemoUpgrade.Error.EmailAlreadyExist::class,
            AuthErrorCodes.INVALID_EMAIL_FORMAT to StartDemoUpgrade.Error.InvalidEmailFormat::class,
            AuthErrorCodes.EMAIL_DOMAIN_UNSUPPORTED to
                StartDemoUpgrade.Error.EmailDomainUnsupported::class,
            AuthErrorCodes.NOT_A_DEMO_ACCOUNT to StartDemoUpgrade.Error.NotADemoAccount::class,
            AuthErrorCodes.DEMO_EXPIRED to StartDemoUpgrade.Error.DemoOver::class,
            AuthErrorCodes.EMAIL_UNDELIVERABLE to EmailVerificationError.Undeliverable::class,
            AuthErrorCodes.EMAIL_CODE_RESEND_TOO_SOON to
                EmailVerificationError.ResendTooSoon::class,
            UNKNOWN_CODE to Error.BusinessError::class,
        )

        whenn()
        val actual = expected.mapValues { (code, _) ->
            val fixture = Fixture().apply { rejectWith(code) }
            runCatching { fixture.sut("John Doe", "john@example.com") }.exceptionOrNull()!!::class
        }

        then()
        assertEquals(expected, actual)
    }

    @Test
    fun `forgets the demo when the account is a full one already`() = runUnitTest {
        given()
        val fixture = Fixture().apply { rejectWith(AuthErrorCodes.NOT_A_DEMO_ACCOUNT) }

        whenn()
        runCatching { fixture.sut("John Doe", "john@example.com") }

        then()
        verifySuspend(VerifyMode.order) {
            fixture.forgetDemo()
            fixture.authorizationDataSource.clearDemoEnded()
        }
    }

    @Test
    fun `keeps no session when the request is refused`() = runUnitTest {
        given()
        val fixture = Fixture().apply { rejectWith(AuthErrorCodes.EMAIL_EXIST) }

        whenn()
        runCatching { fixture.sut("John Doe", "john@example.com") }

        then()
        assertNull(fixture.sessionDataSource.session)
    }

    private companion object {
        const val UNKNOWN_CODE = 999
    }
}
