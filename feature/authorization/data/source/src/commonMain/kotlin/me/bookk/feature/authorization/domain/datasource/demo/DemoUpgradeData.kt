package me.bookk.feature.authorization.domain.datasource.demo

import kotlin.uuid.Uuid

data class DemoUpgradeData(
    val requestId: String,
    val publicKeyCredentialJson: String,
    val verificationId: Uuid,
    val emailCode: String,
    val name: String,
    val refreshToken: String?,
)
