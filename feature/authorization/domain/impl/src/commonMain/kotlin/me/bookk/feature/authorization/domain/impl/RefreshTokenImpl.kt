package me.bookk.feature.authorization.domain.impl

import library.device.api.BackgroundWork
import me.bookk.core.domain.entity.Error
import me.bookk.feature.authorization.domain.api.RefreshToken
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.TokenInfo

internal class RefreshTokenImpl(
    private val authorizationDataSource: AuthorizationDataSource,
    private val backgroundWork: BackgroundWork,
) : RefreshToken {
    override suspend fun invoke(refreshToken: String): TokenInfo? {
        return backgroundWork.finishEvenInBackground(TASK_NAME) { refreshAndSave(refreshToken) }
    }

    private suspend fun refreshAndSave(refreshToken: String): TokenInfo? {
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

    private companion object {
        const val TASK_NAME = "bookkme-token-refresh"
    }
}
