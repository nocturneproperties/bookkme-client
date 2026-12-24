package me.bookk.feature.authorization.domain.impl

import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.authorization.domain.api.StartAccountRecovery
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryDataSource
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySession
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySessionDataSource
import me.bookk.feature.authorization.domain.entity.EmailVerification

internal class StartAccountRecoveryImpl(
    private val recoveryDataSource: AccountRecoveryDataSource,
    private val sessionDataSource: AccountRecoverySessionDataSource,
) : StartAccountRecovery {

    override suspend fun invoke(email: String): StartAccountRecovery.PendingRecovery {
        val trimmedEmail = email.trim()
        val verification = requestCode(trimmedEmail)
        sessionDataSource.save(AccountRecoverySession(verification))
        return StartAccountRecovery.PendingRecovery(
            email = trimmedEmail,
            maskedEmail = trimmedEmail.maskedEmail(),
            verification = verification,
        )
    }

    private suspend fun requestCode(email: String): EmailVerification {
        return runSuspendCatching { recoveryDataSource.startRecovery(email) }
            .onBusinessError { throw it.toStartError() }
            .getOrThrow()
    }

    private fun Error.BusinessError.toStartError(): Throwable {
        return toEmailVerificationError() ?: when (errorCode) {
            AuthErrorCodes.INVALID_EMAIL_FORMAT -> {
                StartAccountRecovery.Error.InvalidEmailFormat()
            }

            AuthErrorCodes.EMAIL_DOMAIN_UNSUPPORTED -> {
                StartAccountRecovery.Error.EmailDomainUnsupported()
            }

            else -> {
                this
            }
        }
    }
}
