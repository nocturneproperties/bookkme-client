package me.bookk.feature.authorization.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.resources.delete
import io.ktor.client.plugins.resources.get
import io.ktor.client.plugins.resources.post
import io.ktor.client.plugins.retry
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import library.cache.api.get
import library.cache.api.getFlow
import library.cache.api.set
import library.cache.api.withValue
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.database.DatabaseStorage
import me.bookk.feature.authorization.data.mapping.toDomain
import me.bookk.feature.authorization.data.mapping.toRemote
import me.bookk.feature.authorization.data.remote.api.AuthRouting.Api.Auth
import me.bookk.feature.authorization.data.remote.model.AccountDeletionRemote
import me.bookk.feature.authorization.data.remote.model.ActionConfirmationRequestRemote
import me.bookk.feature.authorization.data.remote.model.ActionConfirmationTokenRemote
import me.bookk.feature.authorization.data.remote.model.AuthChallengeResponse
import me.bookk.feature.authorization.data.remote.model.SensitiveActionRemote
import me.bookk.feature.authorization.data.remote.model.TelegramActionConfirmationRequestRemote
import me.bookk.feature.authorization.data.remote.model.TelegramActionConfirmationStartRemote
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.data.session.keepsRefreshTokenInCookie
import me.bookk.feature.authorization.domain.datasource.authorization.ActionConfirmationRequest
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.authorization.DeleteAccountRequest
import me.bookk.feature.authorization.domain.datasource.authorization.DemoStartData
import me.bookk.feature.authorization.domain.datasource.authorization.ServerAuthenticationChallenge
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.datasource.authorization.TelegramActionConfirmationStart
import me.bookk.feature.authorization.domain.datasource.authorization.TelegramSignInData
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.time.Clock
import kotlin.time.Instant

class CommonAuthorizationDataSource(
    private val httpClient: HttpClient,
    private val noAuthHttpClient: HttpClient,
    preferenceProvider: PreferenceProvider,
    private val databaseStorage: DatabaseStorage,
) : DataSource(),
    AuthorizationDataSource,
    LogOutAction {

    private val preferences = preferenceProvider.getEncrypted("authorization_prefs")

    override suspend fun confirmAction(confirmation: ActionConfirmationRequest): String =
        mapExceptions {
            httpClient.post(Auth.ConfirmAction()) {
                setBody(
                    ActionConfirmationRequestRemote(
                        requestId = confirmation.requestId,
                        publicKeyCredentialJson = confirmation.publicKeyCredentialJson,
                        action = SensitiveActionRemote.fromDomain(confirmation.action),
                        businessId = confirmation.businessId,
                        targetId = confirmation.targetId,
                    ),
                )
            }.body<ActionConfirmationTokenRemote>().token
        }

    override suspend fun saveAuthorizationTokens(tokenInfo: TokenInfo?) {
        preferences.setAll(
            listOf(
                Key.accessToken.withValue(tokenInfo?.accessToken),
                Key.refreshToken.withValue(tokenInfo?.refreshToken),
                Key.demoEnded.withValue(null),
            ),
        )
    }

    override suspend fun saveDemoEnded() {
        preferences.set(Key.demoEnded, true)
    }

    override fun isDemoEndedFlow(): Flow<Boolean> {
        return preferences.getFlow(Key.demoEnded).map { it ?: false }
    }

    override suspend fun clearDemoEnded() {
        preferences.set(Key.demoEnded, null)
    }

    override suspend fun getAccessToken(): String? {
        return preferences.get(Key.accessToken)
    }

    override fun getIsAuthorizedFlow(): Flow<Boolean> {
        return preferences.getFlow(Key.authorized).map { it ?: false }
    }

    override suspend fun getRefreshToken(): String? {
        return preferences.get(Key.refreshToken)
    }

    override suspend fun refreshToken(refreshToken: String?): TokenInfo = mapExceptions {
        reportingDemoExpiry {
            val response = noAuthHttpClient.post(Auth.Refresh()) {
                refreshToken?.let { bearerAuth(it) }
                retry { noRetry() }
            }
            response.body<TokenInfoResponse>().toDomain()
        }
    }

    override suspend fun getAuthorizationChallenge(): ServerAuthenticationChallenge =
        mapExceptions {
            val response = httpClient.get(Auth.PassKey.SignInChallenge())
            response.body<AuthChallengeResponse>().toDomain()
        }

    override suspend fun verifyAuthorization(signInData: SignInData): TokenInfo {
        return mapExceptions {
            val response = httpClient.post(Auth.SignIn()) {
                setBody(signInData.toRemote(cookieSession = keepsRefreshTokenInCookie))
            }
            response.body<TokenInfoResponse>().toDomain()
        }
    }

    override suspend fun signInWithTelegram(data: TelegramSignInData): TokenInfo {
        return mapExceptions {
            val response = httpClient.post(Auth.Telegram.SignIn()) {
                setBody(data.toRemote())
            }
            response.body<TokenInfoResponse>().toDomain()
        }
    }

    override suspend fun startDemo(data: DemoStartData): TokenInfo {
        return mapExceptions {
            val response = httpClient.post(Auth.Demo()) {
                setBody(data.toRemote())
            }
            response.body<TokenInfoResponse>().toDomain()
        }
    }

    override suspend fun startTelegramActionConfirmation(request: TelegramActionConfirmationStart) {
        mapExceptions {
            httpClient.post(Auth.Telegram.ConfirmAction.Start()) {
                setBody(
                    TelegramActionConfirmationStartRemote(
                        action = SensitiveActionRemote.fromDomain(request.action),
                        businessId = request.businessId,
                        targetId = request.targetId,
                    ),
                )
            }
        }
    }

    override suspend fun confirmActionWithTelegram(initData: String): String = mapExceptions {
        httpClient.post(Auth.Telegram.ConfirmAction()) {
            setBody(TelegramActionConfirmationRequestRemote(initData))
        }.body<ActionConfirmationTokenRemote>().token
    }

    override suspend fun requestAccountDeletion(request: DeleteAccountRequest): Instant =
        mapExceptions {
            httpClient.delete(Auth.Account()) {
                setBody(request.toRemote())
            }.body<AccountDeletionRemote>().deletesAt
        }

    override suspend fun doOnLogOut() {
        preferences.clear()
    }

    override suspend fun signOutDevice() = mapExceptions {
        httpClient.delete(Auth.SignOut())
        Unit
    }

    override suspend fun setAuthorizationStatus(isAuthorized: Boolean) {
        preferences.set(Key.authorized, isAuthorized)
    }

    override suspend fun invalidateClientTokens() {
        httpClient.authProvider<BearerAuthProvider>()?.clearToken()
    }

    override suspend fun getLastInitialDataFetchAt(): Instant? {
        return preferences.get(Key.lastInitialDataFetchAt)?.let {
            Instant.fromEpochMilliseconds(it)
        }
    }

    override suspend fun saveLastInitialDataFetchAt() {
        preferences.set(Key.lastInitialDataFetchAt, Clock.System.now().toEpochMilliseconds())
    }

    override suspend fun isDatabasePersistent() = mapExceptions {
        databaseStorage.isPersistent()
    }

    private object Key {
        val accessToken = Preferences.Key<String>("access_token")
        val refreshToken = Preferences.Key<String>("refresh_token")
        val demoEnded = Preferences.Key<Boolean>("demo_ended")
        val authorized = Preferences.Key<Boolean>("authorized")
        val lastInitialDataFetchAt = Preferences.Key<Long>("last_initial_data_fetch_at")
    }
}
