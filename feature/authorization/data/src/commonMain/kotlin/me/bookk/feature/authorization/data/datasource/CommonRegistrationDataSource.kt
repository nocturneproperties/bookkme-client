package me.bookk.feature.authorization.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.post
import io.ktor.client.request.setBody
import me.bookk.core.data.DataSource
import me.bookk.feature.authorization.data.mapping.toDomain
import me.bookk.feature.authorization.data.mapping.toRemote
import me.bookk.feature.authorization.data.remote.api.AuthRouting.Api.Auth
import me.bookk.feature.authorization.data.remote.model.SignUpChallengeResponseRemote
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.data.session.keepsRefreshTokenInCookie
import me.bookk.feature.authorization.domain.api.StartSignUp.UserData
import me.bookk.feature.authorization.domain.datasource.registration.RegistrationData
import me.bookk.feature.authorization.domain.datasource.registration.RegistrationDataSource
import me.bookk.feature.authorization.domain.datasource.registration.ServerSignUpChallenge
import me.bookk.feature.authorization.domain.entity.TokenInfo

internal class CommonRegistrationDataSource(
    private val client: HttpClient,
) : DataSource(),
    RegistrationDataSource {
    override suspend fun getSignUpPasskeyChallenge(userData: UserData): ServerSignUpChallenge {
        return mapExceptions {
            val response = client.post(Auth.PassKey.SignUpChallenge()) {
                setBody(userData.toRemote())
            }
            response.body<SignUpChallengeResponseRemote>().toDomain()
        }
    }

    override suspend fun finishRegistration(data: RegistrationData): TokenInfo {
        return mapExceptions {
            val response = client.post(Auth.SignUp()) {
                setBody(data.toRemote(cookieSession = keepsRefreshTokenInCookie))
            }
            response.body<TokenInfoResponse>().toDomain()
        }
    }
}
