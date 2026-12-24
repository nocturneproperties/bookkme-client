package me.bookk.feature.authorization.debug.domain

import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.entity.TokenInfo

interface DebugSignInDataSource {
    suspend fun signIn(email: String, deviceInfo: SignInData.DeviceInfo): TokenInfo
}
