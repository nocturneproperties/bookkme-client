package me.bookk.feature.authorization.data.remote.model

import kotlinx.datetime.TimeZone
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.data.TimeZoneSerializer
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind

@Serializable
class DemoStartRequestRemote(
    @ProtoNumber(1) val deviceInfo: VerifyAuthRequest.DeviceInfo,
    @ProtoNumber(2) val acceptedDocuments: AcceptedLegalDocumentsRemote,
    @ProtoNumber(3)
    @Serializable(with = TimeZoneSerializer::class)
    val timeZone: TimeZone,
    @ProtoNumber(4) val businessKind: DemoBusinessKindRemote? = null,
)

@Serializable
enum class DemoBusinessKindRemote {
    GENERAL,
    BEAUTY,
    FITNESS,
    TUTORING,
    HEALTH,
    EMPTY,
    ;

    companion object {
        fun fromDomain(kind: DemoBusinessKind): DemoBusinessKindRemote {
            return when (kind) {
                DemoBusinessKind.GENERAL -> GENERAL
                DemoBusinessKind.BEAUTY -> BEAUTY
                DemoBusinessKind.FITNESS -> FITNESS
                DemoBusinessKind.TUTORING -> TUTORING
                DemoBusinessKind.HEALTH -> HEALTH
                DemoBusinessKind.EMPTY -> EMPTY
            }
        }
    }
}
