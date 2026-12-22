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
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.FinishDemoUpgrade
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeData
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeDataSource
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import me.bookk.feature.authorization.domain.datasource.registration.PasskeyVerificationPayload
import me.bookk.feature.authorization.domain.datasource.registration.SignUpSession
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.domain.entity.SignUpRejection
import me.bookk.feature.authorization.domain.entity.TokenInfo
import me.bookk.feature.business.domain.api.business.AwaitDemoEnd
import me.bookk.feature.business.domain.api.business.ForgetDemo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FinishDemoUpgradeImplTest {

    private class Fixture(
        isDemoEnded: Boolean = false,
    ) {
        val demoEnded = MutableStateFlow(isDemoEnded)
        val demoUpgradeDataSource = mock<DemoUpgradeDataSource> {
            everySuspend { finishUpgrade(any()) } returns keptTokens
        }
        val authorizationDataSource = mock<AuthorizationDataSource> {
            every { isDemoEndedFlow() } returns demoEnded
            everySuspend { getRefreshToken() } returns "refresh"
            everySuspend { saveAuthorizationTokens(any()) } returns Unit
            everySuspend { clearDemoEnded() } returns Unit
            everySuspend { invalidateClientTokens() } returns Unit
        }
        val passKeyManager = mock<PassKeyManager> {
            everySuspend { create(any()) } returns PasskeyVerificationPayload("{attestation}")
        }
        val forgetDemo = mock<ForgetDemo> { everySuspend { invoke() } returns Unit }
        val awaitDemoEnd = mock<AwaitDemoEnd> { everySuspend { invoke() } returns Unit }
        val initialAppDataFetch = mock<InitialAppDataFetch> {
            everySuspend { rawFetch() } returns Unit
        }
        val sessionDataSource = InMemorySignUpSessionDataSource().apply {
            save(SignUpSession(stubSignUpUserData(), stubSignUpChallenge()))
        }
        val sut = FinishDemoUpgradeImpl(
            demoUpgradeDataSource,
            authorizationDataSource,
            forgetDemo,
            passKeyManager,
            sessionDataSource,
            awaitDemoEnd,
            initialAppDataFetch,
        )

        fun rejectWith(code: Int) {
            everySuspend { demoUpgradeDataSource.finishUpgrade(any()) } throws
                Error.BusinessError(code, "rejected")
        }
    }

    private fun upgradeData(refreshToken: String? = null): DemoUpgradeData {
        return DemoUpgradeData(
            requestId = "req-id",
            publicKeyCredentialJson = "{attestation}",
            verificationId = stubVerificationId,
            emailCode = "123456",
            name = "John Doe",
            refreshToken = refreshToken,
        )
    }

    @Test
    fun `sends the new passkey with the code and the name`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut("123456")

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.demoUpgradeDataSource.finishUpgrade(upgradeData())
        }
    }

    @Test
    fun `replaces the tokens before it refreshes the account`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut("123456")

        then()
        verifySuspend(VerifyMode.order) {
            fixture.authorizationDataSource.saveAuthorizationTokens(keptTokens)
            fixture.forgetDemo()
            fixture.authorizationDataSource.invalidateClientTokens()
            fixture.awaitDemoEnd()
            fixture.initialAppDataFetch.rawFetch()
        }
        assertNull(fixture.sessionDataSource.session)
    }

    @Test
    fun `finishes the switch to the new tokens when its screen closes meanwhile`() = runUnitTest {
        given()
        val fixture = Fixture()
        lateinit var screen: Job
        everySuspend { fixture.authorizationDataSource.saveAuthorizationTokens(any()) } calls {
            screen.cancel()
        }

        whenn()
        screen = launch { fixture.sut("123456") }
        screen.join()

        then()
        verifySuspend(VerifyMode.order) {
            fixture.authorizationDataSource.invalidateClientTokens()
            fixture.initialAppDataFetch.rawFetch()
        }
    }

    @Test
    fun `keeps the account when its screen closes while the code is checked`() = runUnitTest {
        given()
        val fixture = Fixture()
        lateinit var screen: Job
        everySuspend { fixture.demoUpgradeDataSource.finishUpgrade(any()) } calls {
            screen.cancel()
            currentCoroutineContext().ensureActive()
            keptTokens
        }

        whenn()
        screen = launch { fixture.sut("123456") }
        screen.join()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.authorizationDataSource.saveAuthorizationTokens(keptTokens)
        }
    }

    @Test
    fun `succeeds when the refresh after the upgrade fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.initialAppDataFetch.rawFetch() } throws
            Error.NoConnectionError(Exception())

        whenn()
        val result = runCatching { fixture.sut("123456") }

        then()
        assertTrue(result.isSuccess)
    }

    @Test
    fun `identifies the device by its refresh token once the demo ended`() = runUnitTest {
        given()
        val fixture = Fixture(isDemoEnded = true)

        whenn()
        fixture.sut("123456")

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.demoUpgradeDataSource.finishUpgrade(upgradeData(refreshToken = "refresh"))
        }
    }

    @Test
    fun `sends the same passkey with the refresh token when the demo ends during the request`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.demoUpgradeDataSource.finishUpgrade(upgradeData()) } calls {
                fixture.demoEnded.value = true
                throw Error.Unauthorized(Exception())
            }

            whenn()
            fixture.sut("123456")

            then()
            verifySuspend(VerifyMode.order) {
                fixture.demoUpgradeDataSource.finishUpgrade(upgradeData())
                fixture.demoUpgradeDataSource.finishUpgrade(upgradeData(refreshToken = "refresh"))
            }
            verifySuspend(VerifyMode.exactly(1)) { fixture.passKeyManager.create(any()) }
        }

    @Test
    fun `fails without a started upgrade`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sessionDataSource.clear()

        whenn()
        val failure = runCatching { fixture.sut("123456") }.exceptionOrNull()

        then()
        assertTrue(failure is FinishDemoUpgrade.Error.UpgradeNotStarted)
    }

    @Test
    fun `reuses the passkey after a wrong code`() = runUnitTest {
        given()
        val fixture = Fixture().apply { rejectWith(AuthErrorCodes.EMAIL_CODE_INVALID) }

        whenn()
        val failures = List(2) { runCatching { fixture.sut("000000") }.exceptionOrNull() }

        then()
        assertTrue(failures.all { it is EmailVerificationError.CodeInvalid })
        verifySuspend(VerifyMode.exactly(1)) { fixture.passKeyManager.create(any()) }
    }

    @Test
    fun `ignores a passkey prompt the user closed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.passKeyManager.create(any()) } throws
            PassKeyManager.Error.UserCancelled()

        whenn()
        val failure = runCatching { fixture.sut("123456") }.exceptionOrNull()

        then()
        assertTrue(failure is Error.Ignore)
        assertNotNull(fixture.sessionDataSource.session?.challenge)
    }

    @Test
    fun `reports a passkey that could not be created`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.passKeyManager.create(any()) } throws
            PassKeyManager.Error.Unknown(null)

        whenn()
        val failure = runCatching { fixture.sut("123456") }.exceptionOrNull()

        then()
        assertTrue(failure is FinishDemoUpgrade.Error.PasskeyCreationFailed)
    }

    @Test
    fun `maps every refusal to its own error and saves no tokens`() = runUnitTest {
        given()
        val expected = mapOf(
            AuthErrorCodes.EMAIL_EXIST to FinishDemoUpgrade.Error.EmailAlreadyExist::class,
            AuthErrorCodes.VERIFICATION_FAILED to
                FinishDemoUpgrade.Error.PasskeyVerificationFailed::class,
            AuthErrorCodes.CHALLENGE_WINDOW_EXPIRED to
                FinishDemoUpgrade.Error.ChallengeWindowExpired::class,
            AuthErrorCodes.NOT_A_DEMO_ACCOUNT to FinishDemoUpgrade.Error.NotADemoAccount::class,
            AuthErrorCodes.DEMO_EXPIRED to FinishDemoUpgrade.Error.DemoOver::class,
            AuthErrorCodes.EMAIL_CODE_EXPIRED to EmailVerificationError.CodeExpired::class,
            AuthErrorCodes.EMAIL_CODE_ATTEMPTS_EXCEEDED to
                EmailVerificationError.AttemptsExceeded::class,
            UNKNOWN_CODE to Error.BusinessError::class,
        )
        val fixtures = expected.keys.associateWith { Fixture().apply { rejectWith(it) } }

        whenn()
        val actual = fixtures.mapValues { (_, fixture) ->
            runCatching { fixture.sut("123456") }.exceptionOrNull()!!::class
        }

        then()
        assertEquals(expected, actual)
        fixtures.values.forEach {
            verifySuspend(VerifyMode.not) {
                it.authorizationDataSource.saveAuthorizationTokens(any())
            }
        }
    }

    @Test
    fun `forgets the demo when the account is a full one already`() = runUnitTest {
        given()
        val fixture = Fixture().apply { rejectWith(AuthErrorCodes.NOT_A_DEMO_ACCOUNT) }

        whenn()
        runCatching { fixture.sut("123456") }

        then()
        verifySuspend(VerifyMode.order) {
            fixture.forgetDemo()
            fixture.authorizationDataSource.clearDemoEnded()
        }
    }

    @Test
    fun `sends the user back to the email when it was taken meanwhile`() = runUnitTest {
        given()
        val fixture = Fixture().apply { rejectWith(AuthErrorCodes.EMAIL_EXIST) }

        whenn()
        runCatching { fixture.sut("123456") }

        then()
        val session = assertNotNull(fixture.sessionDataSource.session)
        assertNull(session.challenge)
        assertNull(session.attestation)
        assertEquals(SignUpRejection.EMAIL_TAKEN, session.rejection)
    }

    private companion object {
        const val UNKNOWN_CODE = 999
        val keptTokens = TokenInfo("kept-access", "kept-refresh")
    }
}
