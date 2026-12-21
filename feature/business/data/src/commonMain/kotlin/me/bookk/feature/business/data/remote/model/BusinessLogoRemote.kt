package me.bookk.feature.business.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
class BusinessLogoRemote(
    @ProtoNumber(1) val path: String,
    @ProtoNumber(2) val version: String,
)

@Serializable
internal class BusinessLogoRequest(
    @ProtoNumber(1) val image: ByteArray,
)
