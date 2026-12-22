package me.bookk.feature.authorization.domain.impl

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.authorization.domain.api.FinishDemoUpgrade
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeData
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeDataSource
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import me.bookk.feature.authorization.domain.datasource.registration.SignUpSessionDataSource
import me.bookk.feature.authorization.domain.entity.EmailVerificationError
import me.bookk.feature.authorization.domain.entity.TokenInfo
import me.bookk.feature.business.domain.api.business.AwaitDemoEnd
import me.bookk.feature.business.domain.api.business.ForgetDemo

internal class FinishDemoUpgradeImpl(
    private val demoUpgradeDataSource: DemoUpgradeDataSource,
    private val authorizationDataSource: AuthorizationDataSource,
    private val forgetDemo: ForgetDemo,
    passKeyManager: PassKeyManager,
    private val signUpSessionDataSource: SignUpSessionDataSource,
    private val awaitDemoEnd: AwaitDemoEnd,
    private val initialAppDataFetch: InitialAppDataFetch,
) : FinishDemoUpgrade {
    private val caller = DemoUpgradeCaller(authorizationDataSource)
    private val passkey = SignUpPasskey(passKeyManager, signUpSessionDataSource)

    override suspend fun invoke(code: String) {
        val data = createUpgradeData(code)
        val tokenInfo = finishUpgrade(data)
        withContext(NonCancellable) { switchToKeptAccount(tokenInfo) }
    }

    private suspend fun createUpgradeData(code: String): DemoUpgradeData {
        val session = signUpSessionDataSource.get()
        val challenge = session?.challenge ?: throw FinishDemoUpgrade.Error.UpgradeNotStarted()
        val attestation = passkey.obtain(session, challenge) {
            FinishDemoUpgrade.Error.PasskeyCreationFailed()
        }
        return DemoUpgradeData(
            requestId = challenge.requestId,
            publicKeyCredentialJson = attestation.jsonPayload,
            verificationId = challenge.emailVerification.id,
            emailCode = code,
            name = session.userData.name,
            refreshToken = null,
        )
    }

    private suspend fun finishUpgrade(data: DemoUpgradeData): TokenInfo {
        return runSuspendCatching {
            caller.request { refreshToken ->
                demoUpgradeDataSource.finishUpgrade(data.copy(refreshToken = refreshToken))
            }
        }
            .onBusinessError { rejectUpgrade(it) }
            .getOrThrow()
    }

    private suspend fun rejectUpgrade(rejection: Error.BusinessError) {
        val error = rejection.toFinishError() ?: throw rejection
        if (error is FinishDemoUpgrade.Error.NotADemoAccount) {
            forgetDemo()
            authorizationDataSource.clearDemoEnded()
        }
        if (error !is EmailVerificationError.CodeInvalid) {
            dropChallenge(error)
        }
        throw error
    }

    private fun Error.BusinessError.toFinishError(): Throwable? {
        return toEmailVerificationError() ?: when (errorCode) {
            AuthErrorCodes.EMAIL_EXIST -> {
                FinishDemoUpgrade.Error.EmailAlreadyExist()
            }

            AuthErrorCodes.VERIFICATION_FAILED -> {
                FinishDemoUpgrade.Error.PasskeyVerificationFailed()
            }

            AuthErrorCodes.CHALLENGE_WINDOW_EXPIRED -> {
                FinishDemoUpgrade.Error.ChallengeWindowExpired()
            }

            AuthErrorCodes.NOT_A_DEMO_ACCOUNT -> {
                FinishDemoUpgrade.Error.NotADemoAccount()
            }

            AuthErrorCodes.DEMO_EXPIRED -> {
                FinishDemoUpgrade.Error.DemoOver()
            }

            else -> {
                null
            }
        }
    }

    private fun dropChallenge(error: Throwable) {
        val session = signUpSessionDataSource.get() ?: return
        signUpSessionDataSource.save(session.dropped(error.toSignUpRejection()))
    }

    private suspend fun switchToKeptAccount(tokenInfo: TokenInfo) {
        authorizationDataSource.saveAuthorizationTokens(tokenInfo)
        forgetDemo()
        signUpSessionDataSource.clear()
        authorizationDataSource.invalidateClientTokens()
        awaitDemoEnd()
        runSuspendCatching { initialAppDataFetch.rawFetch() }
    }
}
