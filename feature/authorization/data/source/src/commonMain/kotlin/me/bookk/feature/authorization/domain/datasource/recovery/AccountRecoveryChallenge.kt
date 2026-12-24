package me.bookk.feature.authorization.domain.datasource.recovery

data class AccountRecoveryChallenge(
    val requestId: String,
    val displayName: String,
    val jsonChallengeData: String,
    val challenge: String,
    val userHandle: String,
)
