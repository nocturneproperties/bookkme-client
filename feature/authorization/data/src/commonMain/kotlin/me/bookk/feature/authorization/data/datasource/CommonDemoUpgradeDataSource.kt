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
import me.bookk.feature.authorization.data.remote.model.DemoUpgradeStartRequestRemote
import me.bookk.feature.authorization.data.remote.model.SignUpChallengeResponseRemote
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeData
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeDataSource
import me.bookk.feature.authorization.domain.datasource.registration.ServerSignUpChallenge
import me.bookk.feature.authorization.domain.entity.TokenInfo

internal class CommonDemoUpgradeDataSource(
    private val httpClient: HttpClient,
    private val noAuthHttpClient: HttpClient,
) : DataSource(),
    DemoUpgradeDataSource {

    override suspend fun startUpgrade(
        name: String,
        email: String,
        refreshToken: String?,
    ): ServerSignUpChallenge = mapExceptions {
        reportingDemoExpiry {
            val response = clientFor(refreshToken).post(Auth.Demo.Upgrade.Challenge()) {
                setBody(DemoUpgradeStartRequestRemote(name, email, refreshToken))
                refreshToken?.let { retry { noRetry() } }
            }
            response.body<SignUpChallengeResponseRemote>().toDomain()
        }
    }

    override suspend fun finishUpgrade(data: DemoUpgradeData): TokenInfo = mapExceptions {
        reportingDemoExpiry {
            val response = clientFor(data.refreshToken).post(Auth.Demo.Upgrade()) {
                setBody(data.toRemote())
                data.refreshToken?.let { retry { noRetry() } }
            }
            response.body<TokenInfoResponse>().toDomain()
        }
    }

    private fun clientFor(refreshToken: String?): HttpClient {
        return if (refreshToken == null) httpClient else noAuthHttpClient
    }
}
