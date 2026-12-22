package me.bookk.feature.authorization.domain.datasource.demo

import me.bookk.feature.authorization.domain.datasource.registration.ServerSignUpChallenge
import me.bookk.feature.authorization.domain.entity.TokenInfo

interface DemoUpgradeDataSource {
    suspend fun startUpgrade(
        name: String,
        email: String,
        refreshToken: String?,
    ): ServerSignUpChallenge

    suspend fun finishUpgrade(data: DemoUpgradeData): TokenInfo
}
