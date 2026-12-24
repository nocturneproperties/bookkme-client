package me.bookk.feature.authorization.domain.impl

import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.authorization.domain.api.StartDemoUpgrade
import me.bookk.feature.authorization.domain.api.StartSignUp
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeDataSource
import me.bookk.feature.authorization.domain.datasource.registration.ServerSignUpChallenge
import me.bookk.feature.authorization.domain.datasource.registration.SignUpSession
import me.bookk.feature.authorization.domain.datasource.registration.SignUpSessionDataSource
import me.bookk.feature.business.domain.api.business.ForgetDemo

internal class StartDemoUpgradeImpl(
    private val demoUpgradeDataSource: DemoUpgradeDataSource,
    private val authorizationDataSource: AuthorizationDataSource,
    private val forgetDemo: ForgetDemo,
    private val signUpSessionDataSource: SignUpSessionDataSource,
) : StartDemoUpgrade {
    private val caller = DemoUpgradeCaller(authorizationDataSource)

    override suspend fun invoke(name: String, email: String): StartDemoUpgrade.PendingDemoUpgrade {
        val userData = StartSignUp.UserData(name.trim(), email.trim())
        val challenge = requestChallenge(userData)
        signUpSessionDataSource.save(SignUpSession(userData, challenge))
        return createPendingUpgrade(userData, challenge)
    }

    private suspend fun requestChallenge(userData: StartSignUp.UserData): ServerSignUpChallenge {
        return runSuspendCatching {
            caller.request { refreshToken ->
                demoUpgradeDataSource.startUpgrade(userData.name, userData.email, refreshToken)
            }
        }
            .onBusinessError { onRefused(it) }
            .getOrThrow()
    }

    private suspend fun onRefused(error: Error.BusinessError): Nothing {
        if (error.errorCode == AuthErrorCodes.NOT_A_DEMO_ACCOUNT) {
            forgetDemo()
            authorizationDataSource.clearDemoEnded()
        }
        throw error.toStartError()
    }

    private fun Error.BusinessError.toStartError(): Throwable {
        return toEmailVerificationError() ?: when (errorCode) {
            AuthErrorCodes.EMAIL_EXIST -> {
                StartDemoUpgrade.Error.EmailAlreadyExist()
            }

            AuthErrorCodes.INVALID_EMAIL_FORMAT -> {
                StartDemoUpgrade.Error.InvalidEmailFormat()
            }

            AuthErrorCodes.EMAIL_DOMAIN_UNSUPPORTED -> {
                StartDemoUpgrade.Error.EmailDomainUnsupported()
            }

            AuthErrorCodes.NOT_A_DEMO_ACCOUNT -> {
                StartDemoUpgrade.Error.NotADemoAccount()
            }

            AuthErrorCodes.DEMO_EXPIRED -> {
                StartDemoUpgrade.Error.DemoOver()
            }

            else -> {
                this
            }
        }
    }

    private fun createPendingUpgrade(
        userData: StartSignUp.UserData,
        challenge: ServerSignUpChallenge,
    ): StartDemoUpgrade.PendingDemoUpgrade {
        return StartDemoUpgrade.PendingDemoUpgrade(
            name = userData.name,
            email = userData.email,
            expiresAt = challenge.emailVerification.expiresAt,
            resendAvailableAt = challenge.emailVerification.resendAvailableAt,
        )
    }
}
