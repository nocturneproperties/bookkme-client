package me.bookk.feature.authorization.domain.api

import me.bookk.feature.authorization.domain.entity.EmailVerification

interface StartAccountRecovery {
    class PendingRecovery(
        val email: String,
        val maskedEmail: String,
        val verification: EmailVerification,
    )

    suspend operator fun invoke(email: String): PendingRecovery

    sealed class Error : Throwable() {
        class InvalidEmailFormat : Error()
        class EmailDomainUnsupported : Error()
    }
}
