package me.bookk.feature.authorization.domain.impl

import me.bookk.core.domain.entity.Error
import me.bookk.feature.authorization.domain.api.RefreshToken
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.TokenInfo

internal class RefreshTokenImpl(
    private val authorizationDataSource: AuthorizationDataSource,
) : RefreshToken {
    override suspend fun invoke(refreshToken: String): TokenInfo? {
        val info = requestNewTokens(refreshToken) ?: return null
        authorizationDataSource.saveAuthorizationTokens(info)
        return info
    }

    private suspend fun requestNewTokens(refreshToken: String): TokenInfo? {
        return try {
            authorizationDataSource.refreshToken(refreshToken)
        } catch (rejected: Error.Unauthorized) {
            null
        }
    }
}
