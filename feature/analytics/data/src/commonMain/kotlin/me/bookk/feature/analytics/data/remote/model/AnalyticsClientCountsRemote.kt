package me.bookk.feature.analytics.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts

@Serializable
internal class AnalyticsClientCountsRemote(
    @ProtoNumber(1) val newOnline: Int = 0,
    @ProtoNumber(2) val newByTeam: Int = 0,
    @ProtoNumber(3) val withAccount: Int = 0,
    @ProtoNumber(4) val withoutAccount: Int = 0,
) {
    fun toDomain(): AnalyticsClientCounts {
        return AnalyticsClientCounts(newOnline, newByTeam, withAccount, withoutAccount)
    }
}
