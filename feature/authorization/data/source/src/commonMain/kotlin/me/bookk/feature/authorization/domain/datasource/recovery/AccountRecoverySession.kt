package me.bookk.feature.authorization.domain.datasource.recovery

import me.bookk.feature.authorization.domain.datasource.registration.PasskeyVerificationPayload
import me.bookk.feature.authorization.domain.entity.EmailVerification

data class AccountRecoverySession(
    val verification: EmailVerification,
    val challenge: AccountRecoveryChallenge? = null,
    val attestation: PasskeyVerificationPayload? = null,
)
