package me.bookk.feature.authorization.domain.api

import kotlin.time.Instant

interface StartDemoUpgrade {
    class PendingDemoUpgrade(
        val name: String,
        val email: String,
        val expiresAt: Instant,
        val resendAvailableAt: Instant,
    )

    suspend operator fun invoke(name: String, email: String): PendingDemoUpgrade

    sealed class Error : Throwable() {
        class EmailAlreadyExist : Error()
        class InvalidEmailFormat : Error()
        class EmailDomainUnsupported : Error()
        class NotADemoAccount : Error()
        class DemoOver : Error()
    }
}
