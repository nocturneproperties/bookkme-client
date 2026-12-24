package me.bookk.feature.authorization.domain.datasource.recovery

data class AccountRecoveryData(
    val requestId: String,
    val publicKeyCredentialJson: String,
    val deviceUuid: String,
    val deviceName: String,
)
