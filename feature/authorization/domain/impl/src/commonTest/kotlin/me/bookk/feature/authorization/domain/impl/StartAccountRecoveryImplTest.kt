package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.StartAccountRecovery
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryDataSource
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySession
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StartAccountRecoveryImplTest {

    private class Fixture {
        val recoveryDataSource = mock<AccountRecoveryDataSource>()
        val sessionDataSource = InMemoryAccountRecoverySessionDataSource()
        val sut = StartAccountRecoveryImpl(recoveryDataSource, sessionDataSource)

        fun stubStarted() {
            everySuspend { recoveryDataSource.startRecovery(any()) } returns stubEmailVerification()
        }

        fun stubRefused(error: Throwable) {
            everySuspend { recoveryDataSource.startRecovery(any()) } throws error
        }
    }

    @Test
    fun `starts recovery for the trimmed address`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStarted()

        whenn()
        val result = fixture.sut("  john@example.com\n")

        then()
        verifySuspend { fixture.recoveryDataSource.startRecovery("john@example.com") }
        assertEquals("john@example.com", result.email)
        assertEquals(stubEmailVerification(), result.verification)
    }

    @Test
    fun `masks the trimmed address`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStarted()

        whenn()
        val result = fixture.sut("  john@example.com\n")

        then()
        assertEquals("j***@example.com", result.maskedEmail)
    }

    @Test
    fun `replaces the session of an earlier code`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStarted()
        fixture.sessionDataSource.session = AccountRecoverySession(
            verification = stubEmailVerification(),
            challenge = stubRecoveryChallenge(),
        )

        whenn()
        fixture.sut("john@example.com")

        then()
        assertEquals(
            AccountRecoverySession(stubEmailVerification()),
            fixture.sessionDataSource.session,
        )
    }

    @Test
    fun `throws EmailDomainUnsupported for a domain the server refuses`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(
            Error.BusinessError(AuthErrorCodes.EMAIL_DOMAIN_UNSUPPORTED, "rejected"),
        )

        whenn()
        val result = runCatching { fixture.sut("john@example.com") }

        then()
        assertFailsWith<StartAccountRecovery.Error.EmailDomainUnsupported> { result.getOrThrow() }
    }

    @Test
    fun `throws InvalidEmailFormat for a malformed address`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(Error.BusinessError(AuthErrorCodes.INVALID_EMAIL_FORMAT, "rejected"))

        whenn()
        val result = runCatching { fixture.sut("john") }

        then()
        assertFailsWith<StartAccountRecovery.Error.InvalidEmailFormat> { result.getOrThrow() }
    }

    @Test
    fun `throws ResendTooSoon when a code was requested recently`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(
            Error.BusinessError(AuthErrorCodes.EMAIL_CODE_RESEND_TOO_SOON, "rejected"),
        )

        whenn()
        val result = runCatching { fixture.sut("john@example.com") }

        then()
        assertFailsWith<EmailVerificationError.ResendTooSoon> { result.getOrThrow() }
    }

    @Test
    fun `keeps the earlier session when a new code is refused`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(
            Error.BusinessError(AuthErrorCodes.EMAIL_CODE_RESEND_TOO_SOON, "rejected"),
        )
        val session = AccountRecoverySession(stubEmailVerification(), stubRecoveryChallenge())
        fixture.sessionDataSource.session = session

        whenn()
        runCatching { fixture.sut("john@example.com") }

        then()
        assertEquals(session, fixture.sessionDataSource.session)
    }

    @Test
    fun `rethrows an unknown error`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefused(Error.BusinessError(999, "unknown"))

        whenn()
        val result = runCatching { fixture.sut("john@example.com") }

        then()
        assertEquals(999, assertFailsWith<Error.BusinessError> { result.getOrThrow() }.errorCode)
    }
}
