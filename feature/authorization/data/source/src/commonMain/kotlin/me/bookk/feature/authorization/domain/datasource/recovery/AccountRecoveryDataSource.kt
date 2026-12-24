package me.bookk.feature.authorization.domain.datasource.recovery

import me.bookk.feature.authorization.domain.entity.EmailVerification
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.uuid.Uuid

interface AccountRecoveryDataSource {
    suspend fun startRecovery(email: String): EmailVerification
    suspend fun getPasskeyChallenge(verificationId: Uuid, code: String): AccountRecoveryChallenge
    suspend fun finishRecovery(data: AccountRecoveryData): TokenInfo
}
