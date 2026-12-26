package me.bookk.feature.clients.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
internal class ClientRemote(
    @ProtoNumber(1) val id: Uuid,
    @ProtoNumber(2) val name: String,
    @ProtoNumber(3) val lastName: String,
    @ProtoNumber(4) val phone: String?,
    @ProtoNumber(5) val email: String?,
    @ProtoNumber(6) val userId: Uuid?,
    @ProtoNumber(7) val description: String?,
    @ProtoNumber(8) val createdAt: Instant? = null,
    @ProtoNumber(9) val telegramUsername: String? = null,
    @ProtoNumber(10) val suspendedAt: Instant? = null,
)

@Serializable
internal class ClientUpdateRemote(
    @ProtoNumber(1) val id: Uuid,
    @ProtoNumber(2) val name: String? = null,
    @ProtoNumber(3) val lastName: String? = null,
    @ProtoNumber(4) val phone: String? = null,
    @ProtoNumber(5) val email: String? = null,
    @ProtoNumber(6) val description: String? = null,
    @ProtoNumber(7) val telegramUsername: String? = null,
    @ProtoNumber(8) val suspended: Boolean? = null,
)
