package me.bookk.feature.authorization.debug.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.post
import io.ktor.client.request.setBody
import me.bookk.core.data.DataSource
import me.bookk.feature.authorization.debug.domain.DebugSignInDataSource
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.entity.TokenInfo

internal class CommonDebugSignInDataSource(
    private val httpClient: HttpClient,
) : DataSource(),
    DebugSignInDataSource {

    override suspend fun signIn(email: String, deviceInfo: SignInData.DeviceInfo): TokenInfo {
        return mapExceptions {
            val response = httpClient.post(DebugSignIn()) {
                setBody(
                    SignInWithoutPasskeyRequestRemote(
                        email = email,
                        deviceInfo = SignInWithoutPasskeyRequestRemote.DeviceInfo(
                            deviceUUID = deviceInfo.deviceUUID,
                            deviceName = deviceInfo.deviceName,
                        ),
                    ),
                )
            }
            response.body<AuthTokensRemote>().toDomain()
        }
    }
}
