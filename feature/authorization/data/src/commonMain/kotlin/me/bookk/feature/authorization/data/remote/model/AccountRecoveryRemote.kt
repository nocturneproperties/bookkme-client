package me.bookk.feature.authorization.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kotlin.uuid.Uuid

@Serializable
class AccountRecoveryStartRequestRemote(
    @ProtoNumber(1) val email: String,
)

@Serializable
class AccountRecoveryChallengeRequestRemote(
    @ProtoNumber(1) val verificationId: Uuid,
    @ProtoNumber(2) val code: String,
)

@Serializable
class AccountRecoveryChallengeRemote(
    @ProtoNumber(1) val requestId: String,
    @ProtoNumber(2) val challenge: String,
    @ProtoNumber(3) val challengeJson: String,
    @ProtoNumber(4) val userHandle: String,
    @ProtoNumber(5) val displayName: String,
)

@Serializable
class AccountRecoveryFinishRequestRemote(
    @ProtoNumber(1) val requestId: String,
    @ProtoNumber(2) val publicKeyCredentialJson: String,
    @ProtoNumber(3) val deviceInfo: VerifyAuthRequest.DeviceInfo,
)
