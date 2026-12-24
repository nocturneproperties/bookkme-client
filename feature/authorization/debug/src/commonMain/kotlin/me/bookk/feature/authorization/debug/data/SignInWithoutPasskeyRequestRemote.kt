package me.bookk.feature.authorization.debug.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
class SignInWithoutPasskeyRequestRemote(
    @ProtoNumber(1) val email: String,
    @ProtoNumber(2) val deviceInfo: DeviceInfo,
) {
    @Serializable
    class DeviceInfo(
        @ProtoNumber(1) val deviceUUID: String,
        @ProtoNumber(2) val deviceName: String,
    )
}
