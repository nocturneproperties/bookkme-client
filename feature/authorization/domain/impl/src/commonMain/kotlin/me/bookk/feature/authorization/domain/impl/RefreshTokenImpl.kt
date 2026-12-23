package me.bookk.feature.authorization.domain.impl

import library.device.api.BackgroundWork
import library.device.api.ExclusiveWork
import me.bookk.core.domain.entity.Error
import me.bookk.feature.authorization.domain.api.GetTokenInfo
import me.bookk.feature.authorization.domain.api.RefreshToken
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.TokenInfo

internal class RefreshTokenImpl(
    private val getTokenInfo: GetTokenInfo,
    private val authorizationDataSource: AuthorizationDataSource,
    private val backgroundWork: BackgroundWork,
    private val exclusiveWork: ExclusiveWork,
) : RefreshToken {
    override suspend fun invoke(): TokenInfo? {
        val rejectedTokens = getTokenInfo() ?: return null

        return exclusiveWork.runExclusively(TASK_NAME) { refreshUnlessRefreshed(rejectedTokens) }
    }

    private suspend fun refreshUnlessRefreshed(rejectedTokens: TokenInfo): TokenInfo? {
        val storedTokens = getTokenInfo() ?: return null
        if (storedTokens != rejectedTokens) return storedTokens

        return backgroundWork.finishEvenInBackground(TASK_NAME) {
            refreshAndSave(rejectedTokens.refreshToken)
        }
    }

    private suspend fun refreshAndSave(refreshToken: String?): TokenInfo? {
        val info = requestNewTokens(refreshToken) ?: return null
        authorizationDataSource.saveAuthorizationTokens(info)
        return info
    }

    private suspend fun requestNewTokens(refreshToken: String?): TokenInfo? {
        return try {
            authorizationDataSource.refreshToken(refreshToken)
        } catch (rejected: Error.Unauthorized) {
            null
        } catch (refused: Error.BusinessError) {
            keepEndedDemo(refused)
            null
        }
    }

    private suspend fun keepEndedDemo(refused: Error.BusinessError) {
        if (refused.errorCode != AuthErrorCodes.DEMO_EXPIRED) throw refused

        authorizationDataSource.saveDemoEnded()
    }

    private companion object {
        const val TASK_NAME = "bookkme-token-refresh"
    }
}
