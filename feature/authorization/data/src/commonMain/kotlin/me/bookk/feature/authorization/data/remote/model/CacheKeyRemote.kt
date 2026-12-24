package me.bookk.feature.authorization.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
class CacheKeyRemote(
    @ProtoNumber(1) val key: ByteArray,
)
