package me.bookk.feature.business.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.business.domain.api.entity.Business
import kotlin.time.Instant

@Serializable
class BusinessDemoRemote(
    @ProtoNumber(1) val startedAt: Instant,
    @ProtoNumber(2) val expiresAt: Instant,
    @ProtoNumber(3) val kind: Kind,
) {
    fun toDomain(): Business.DemoDetails {
        return Business.DemoDetails(
            startedAt = startedAt,
            expiresAt = expiresAt,
            kind = kind.domainKind,
        )
    }

    enum class Kind(
        val domainKind: DemoBusinessKind,
    ) {
        GENERAL(DemoBusinessKind.GENERAL),
        BEAUTY(DemoBusinessKind.BEAUTY),
        FITNESS(DemoBusinessKind.FITNESS),
        TUTORING(DemoBusinessKind.TUTORING),
        HEALTH(DemoBusinessKind.HEALTH),
        EMPTY(DemoBusinessKind.EMPTY),
    }
}
