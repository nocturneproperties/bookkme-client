package me.bookk.feature.authorization.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kotlin.uuid.Uuid

@Serializable
class DemoUpgradeStartRequestRemote(
    @ProtoNumber(1) val name: String,
    @ProtoNumber(2) val email: String,
    @ProtoNumber(3) val refreshToken: String? = null,
)

@Serializable
class DemoUpgradeFinishRequestRemote(
    @ProtoNumber(1) val requestId: String,
    @ProtoNumber(2) val publicKeyCredentialJson: String,
    @ProtoNumber(3) val verificationId: Uuid,
    @ProtoNumber(4) val emailCode: String,
    @ProtoNumber(5) val name: String,
    @ProtoNumber(6) val refreshToken: String? = null,
)
