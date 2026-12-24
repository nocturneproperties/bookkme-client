package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentially
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import library.device.api.DeviceFacade
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.FinishAccountRecovery
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryData
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryDataSource
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySession
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import me.bookk.feature.authorization.domain.datasource.registration.PasskeyVerificationPayload
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class FinishAccountRecoveryImplTest {

    private class Fixture {
        val recoveryDataSource = mock<AccountRecoveryDataSource>()
        val sessionDataSource = InMemoryAccountRecoverySessionDataSource()
        val authorizationDataSource = mock<AuthorizationDataSource>()
        val deviceDataSource = mock<DeviceDataSource>()
        val deviceFacade = mock<DeviceFacade>()
        val passKeyManager = mock<PassKeyManager>()
        val initialAppDataFetch = mock<InitialAppDataFetch>()
        val tokenInfo = TokenInfo("access", "refresh")
        val payload = PasskeyVerificationPayload("{attestation}")
        val sut = FinishAccountRecoveryImpl(
            recoveryDataSource,
            sessionDataSource,
            authorizationDataSource,
            deviceDataSource,
            deviceFacade,
            passKeyManager,
            initialAppDataFetch,
        )

        fun stubRecovered() {
            sessionDataSource.session = AccountRecoverySession(stubEmailVerification())
            everySuspend { recoveryDataSource.getPasskeyChallenge(any(), any()) } returns
                stubRecoveryChallenge()
            everySuspend { recoveryDataSource.finishRecovery(any()) } returns tokenInfo
            everySuspend { passKeyManager.create(any()) } returns payload
            everySuspend { deviceDataSource.getOrCreateDeviceUUID() } returns "device-uuid"
            everySuspend { deviceFacade.getDeviceName() } returns "Device Name"
            everySuspend { authorizationDataSource.saveAuthorizationTokens(any()) } returns Unit
            everySuspend { authorizationDataSource.invalidateClientTokens() } returns Unit
            everySuspend { authorizationDataSource.setAuthorizationStatus(any()) } returns Unit
            everySuspend { initialAppDataFetch.rawFetch() } returns Unit
        }

        fun stubCodeRefused(code: Int) {
            stubRecovered()
            everySuspend { recoveryDataSource.getPasskeyChallenge(any(), any()) } throws
                Error.BusinessError(code, "rejected")
        }

        fun stubFinishRefused(error: Throwable) {
            stubRecovered()
            everySuspend { recoveryDataSource.finishRecovery(any()) } throws error
        }
    }

    @Test
    fun `sends the new passkey and this device for the redeemed code`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRecovered()

        whenn()
        fixture.sut("123456")

        then()
        verifySuspend {
            fixture.recoveryDataSource.getPasskeyChallenge(stubVerificationId, "123456")
        }
        verifySuspend {
            fixture.recoveryDataSource.finishRecovery(
                AccountRecoveryData(
                    requestId = "recovery-id",
                    publicKeyCredentialJson = "{attestation}",
                    deviceUuid = "device-uuid",
                    deviceName = "Device Name",
                ),
            )
        }
    }

    @Test
    fun `authorizes only after the tokens are saved and the data is fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRecovered()

        whenn()
        fixture.sut("123456")

        then()
        verifySuspend(VerifyMode.order) {
            fixture.authorizationDataSource.saveAuthorizationTokens(fixture.tokenInfo)
            fixture.authorizationDataSource.invalidateClientTokens()
            fixture.initialAppDataFetch.rawFetch()
            fixture.authorizationDataSource.setAuthorizationStatus(true)
        }
        assertNull(fixture.sessionDataSource.session)
    }

    @Test
    fun `throws RecoveryNotStarted without a session`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertFailsWith<FinishAccountRecovery.Error.RecoveryNotStarted> { result.getOrThrow() }
    }

    @Test
    fun `throws CodeInvalid without asking for a passkey`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubCodeRefused(AuthErrorCodes.EMAIL_CODE_INVALID)

        whenn()
        val result = runCatching { fixture.sut("000000") }

        then()
        assertFailsWith<EmailVerificationError.CodeInvalid> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.passKeyManager.create(any()) }
        assertEquals(
            AccountRecoverySession(stubEmailVerification()),
            fixture.sessionDataSource.session,
        )
    }

    @Test
    fun `throws CodeExpired for an expired code`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubCodeRefused(AuthErrorCodes.EMAIL_CODE_EXPIRED)

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertFailsWith<EmailVerificationError.CodeExpired> { result.getOrThrow() }
    }

    @Test
    fun `throws AttemptsExceeded after too many wrong codes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubCodeRefused(AuthErrorCodes.EMAIL_CODE_ATTEMPTS_EXCEEDED)

        whenn()
        val result = runCatching { fixture.sut("000000") }

        then()
        assertFailsWith<EmailVerificationError.AttemptsExceeded> { result.getOrThrow() }
    }

    @Test
    fun `redeems the code once when the passkey prompt is cancelled and tried again`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.stubRecovered()
            everySuspend { fixture.passKeyManager.create(any()) } sequentially {
                throws(PassKeyManager.Error.UserCancelled())
                returns(fixture.payload)
            }

            whenn()
            val cancelled = runCatching { fixture.sut("123456") }
            fixture.sut("123456")

            then()
            assertFailsWith<Error.Ignore> { cancelled.getOrThrow() }
            verifySuspend(VerifyMode.exactly(1)) {
                fixture.recoveryDataSource.getPasskeyChallenge(any(), any())
            }
            verifySuspend { fixture.authorizationDataSource.setAuthorizationStatus(true) }
        }

    @Test
    fun `throws PasskeyCreationFailed and keeps the redeemed code`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRecovered()
        everySuspend { fixture.passKeyManager.create(any()) } throws
            PassKeyManager.Error.Infrastructure()

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertFailsWith<FinishAccountRecovery.Error.PasskeyCreationFailed> { result.getOrThrow() }
        assertEquals(
            AccountRecoverySession(stubEmailVerification(), stubRecoveryChallenge()),
            fixture.sessionDataSource.session,
        )
    }

    @Test
    fun `creates the passkey once when the connection fails and it is tried again`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRecovered()
        everySuspend { fixture.recoveryDataSource.finishRecovery(any()) } sequentially {
            throws(IllegalStateException("offline"))
            returns(fixture.tokenInfo)
        }

        whenn()
        val offline = runCatching { fixture.sut("123456") }
        fixture.sut("123456")

        then()
        assertFailsWith<IllegalStateException> { offline.getOrThrow() }
        verifySuspend(VerifyMode.exactly(1)) { fixture.passKeyManager.create(any()) }
    }

    @Test
    fun `throws RecoveryClosed and forgets the session when recovery was closed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubFinishRefused(
            Error.BusinessError(AuthErrorCodes.ACCOUNT_RECOVERY_CLOSED, "closed"),
        )

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertFailsWith<FinishAccountRecovery.Error.RecoveryClosed> { result.getOrThrow() }
        assertNull(fixture.sessionDataSource.session)
        verifySuspend(VerifyMode.not) {
            fixture.authorizationDataSource.saveAuthorizationTokens(any())
        }
    }

    @Test
    fun `throws RecoveryClosed when recovery closed before the code was redeemed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubCodeRefused(AuthErrorCodes.ACCOUNT_RECOVERY_CLOSED)

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertFailsWith<FinishAccountRecovery.Error.RecoveryClosed> { result.getOrThrow() }
        assertNull(fixture.sessionDataSource.session)
    }

    @Test
    fun `throws PasskeyVerificationFailed and needs a new code`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubFinishRefused(
            Error.BusinessError(AuthErrorCodes.VERIFICATION_FAILED, "rejected"),
        )

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertFailsWith<FinishAccountRecovery.Error.PasskeyVerificationFailed> {
            result.getOrThrow()
        }
        assertNull(fixture.sessionDataSource.session)
    }

    @Test
    fun `throws ChallengeWindowExpired and needs a new code`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubFinishRefused(
            Error.BusinessError(AuthErrorCodes.CHALLENGE_WINDOW_EXPIRED, "expired"),
        )

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertFailsWith<FinishAccountRecovery.Error.ChallengeWindowExpired> {
            result.getOrThrow()
        }
        assertNull(fixture.sessionDataSource.session)
    }

    @Test
    fun `throws RecoveryUnconfirmed when a passkey sent before is no longer awaited`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.stubFinishRefused(Error.NoConnectionError(Exception()))
            runCatching { fixture.sut("123456") }
            everySuspend { fixture.recoveryDataSource.finishRecovery(any()) } throws
                Error.BusinessError(AuthErrorCodes.CHALLENGE_WINDOW_EXPIRED, "expired")

            whenn()
            val result = runCatching { fixture.sut("123456") }

            then()
            assertFailsWith<FinishAccountRecovery.Error.RecoveryUnconfirmed> {
                result.getOrThrow()
            }
            assertNull(fixture.sessionDataSource.session)
        }

    @Test
    fun `throws SignInFailed without authorizing when the first fetch fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRecovered()
        everySuspend { fixture.initialAppDataFetch.rawFetch() } throws
            IllegalStateException("offline")

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertFailsWith<FinishAccountRecovery.Error.SignInFailed> { result.getOrThrow() }
        assertNull(fixture.sessionDataSource.session)
        verifySuspend(VerifyMode.not) {
            fixture.authorizationDataSource.setAuthorizationStatus(any())
        }
    }

    @Test
    fun `rethrows an unknown error`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubFinishRefused(Error.BusinessError(999, "unknown"))

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertEquals(999, assertFailsWith<Error.BusinessError> { result.getOrThrow() }.errorCode)
    }
}
