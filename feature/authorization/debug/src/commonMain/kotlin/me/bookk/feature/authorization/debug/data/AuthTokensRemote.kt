package me.bookk.feature.authorization.debug.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.feature.authorization.domain.entity.TokenInfo

@Serializable
class AuthTokensRemote(
    @ProtoNumber(1) val accessToken: String,
    @ProtoNumber(2) val refreshToken: String? = null,
) {
    fun toDomain(): TokenInfo {
        return TokenInfo(accessToken = accessToken, refreshToken = refreshToken)
    }
}
