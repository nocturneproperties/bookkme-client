package me.bookk.feature.authorization.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.post
import io.ktor.client.plugins.retry
import io.ktor.client.request.setBody
import me.bookk.core.data.DataSource
import me.bookk.feature.authorization.data.mapping.toDomain
import me.bookk.feature.authorization.data.mapping.toRemote
import me.bookk.feature.authorization.data.remote.api.AuthRouting.Api.Auth
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryChallengeRemote
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryChallengeRequestRemote
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryStartRequestRemote
import me.bookk.feature.authorization.data.remote.model.EmailVerificationStartedRemote
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryChallenge
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryData
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryDataSource
import me.bookk.feature.authorization.domain.entity.EmailVerification
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.uuid.Uuid

internal class CommonAccountRecoveryDataSource(
    private val noAuthHttpClient: HttpClient,
) : DataSource(),
    AccountRecoveryDataSource {

    override suspend fun startRecovery(email: String): EmailVerification = mapExceptions {
        val response = noAuthHttpClient.post(Auth.Recovery.Start()) {
            setBody(AccountRecoveryStartRequestRemote(email))
            retry { noRetry() }
        }
        response.body<EmailVerificationStartedRemote>().toDomain()
    }

    override suspend fun getPasskeyChallenge(
        verificationId: Uuid,
        code: String,
    ): AccountRecoveryChallenge = mapExceptions {
        val response = noAuthHttpClient.post(Auth.Recovery.Challenge()) {
            setBody(AccountRecoveryChallengeRequestRemote(verificationId, code))
            retry { noRetry() }
        }
        response.body<AccountRecoveryChallengeRemote>().toDomain()
    }

    override suspend fun finishRecovery(data: AccountRecoveryData): TokenInfo = mapExceptions {
        val response = noAuthHttpClient.post(Auth.Recovery.Finish()) {
            setBody(data.toRemote())
            retry { noRetry() }
        }
        response.body<TokenInfoResponse>().toDomain()
    }
}
