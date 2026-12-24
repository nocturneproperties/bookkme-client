package me.bookk.feature.authorization.domain.datasource.authorization

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.time.Instant

interface AuthorizationDataSource {
    suspend fun confirmAction(confirmation: ActionConfirmationRequest): String
    suspend fun startTelegramActionConfirmation(request: TelegramActionConfirmationStart)
    suspend fun confirmActionWithTelegram(initData: String): String
    suspend fun saveAuthorizationTokens(tokenInfo: TokenInfo?)
    suspend fun saveDemoEnded()
    fun isDemoEndedFlow(): Flow<Boolean>
    suspend fun clearDemoEnded()
    suspend fun getAccessToken(): String?
    fun getIsAuthorizedFlow(): Flow<Boolean>
    suspend fun getRefreshToken(): String?
    suspend fun refreshToken(refreshToken: String?): TokenInfo
    suspend fun getAuthorizationChallenge(): ServerAuthenticationChallenge
    suspend fun verifyAuthorization(signInData: SignInData): TokenInfo
    suspend fun signInWithTelegram(data: TelegramSignInData): TokenInfo
    suspend fun startDemo(data: DemoStartData): TokenInfo
    suspend fun requestAccountDeletion(request: DeleteAccountRequest): Instant
    suspend fun setAuthorizationStatus(isAuthorized: Boolean)
    suspend fun invalidateClientTokens()
    suspend fun signOutDevice()
    suspend fun getLastInitialDataFetchAt(): Instant?
    suspend fun saveLastInitialDataFetchAt()
    suspend fun isDatabasePersistent(): Boolean
}
