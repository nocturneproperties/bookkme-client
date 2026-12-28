package me.bookk.feature.appointments.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
internal data class FeatureFlagStateRemote(
    @ProtoNumber(1)
    val name: String,
    @ProtoNumber(2)
    val enabled: Boolean = false,
)
