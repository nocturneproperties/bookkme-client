package me.bookk.feature.analytics.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import kotlin.uuid.Uuid

@Serializable
internal class AnalyticsClientsByIdsRequest(
    @ProtoNumber(1) val ids: List<Uuid>,
)

@Serializable
internal class AnalyticsClientNameRemote(
    @ProtoNumber(1) val id: Uuid,
    @ProtoNumber(2) val name: String,
    @ProtoNumber(3) val lastName: String,
) {
    fun toDomain(): AnalyticsClientName.Named {
        return AnalyticsClientName.Named(name, lastName)
    }
}
