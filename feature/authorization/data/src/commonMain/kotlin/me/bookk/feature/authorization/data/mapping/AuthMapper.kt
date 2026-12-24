package me.bookk.feature.authorization.data.mapping

import me.bookk.database.entity.UserProfileEntity
import me.bookk.feature.authorization.data.remote.model.AcceptedLegalDocumentsRemote
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryChallengeRemote
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryFinishRequestRemote
import me.bookk.feature.authorization.data.remote.model.AuthChallengeResponse
import me.bookk.feature.authorization.data.remote.model.DeleteAccountRequestRemote
import me.bookk.feature.authorization.data.remote.model.DemoBusinessKindRemote
import me.bookk.feature.authorization.data.remote.model.DemoStartRequestRemote
import me.bookk.feature.authorization.data.remote.model.DemoUpgradeFinishRequestRemote
import me.bookk.feature.authorization.data.remote.model.EmailVerificationStartedRemote
import me.bookk.feature.authorization.data.remote.model.PassKeySignUpStartInfo
import me.bookk.feature.authorization.data.remote.model.SignUpChallengeResponseRemote
import me.bookk.feature.authorization.data.remote.model.TelegramSignInRequestRemote
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.data.remote.model.UserProfileRemote
import me.bookk.feature.authorization.data.remote.model.VerifyAccountCreationRequest
import me.bookk.feature.authorization.data.remote.model.VerifyAuthRequest
import me.bookk.feature.authorization.domain.api.StartSignUp
import me.bookk.feature.authorization.domain.datasource.authorization.DeleteAccountRequest
import me.bookk.feature.authorization.domain.datasource.authorization.DemoStartData
import me.bookk.feature.authorization.domain.datasource.authorization.ServerAuthenticationChallenge
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.datasource.authorization.TelegramSignInData
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeData
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryChallenge
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryData
import me.bookk.feature.authorization.domain.datasource.registration.RegistrationData
import me.bookk.feature.authorization.domain.datasource.registration.ServerSignUpChallenge
import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import me.bookk.feature.authorization.domain.entity.EmailVerification
import me.bookk.feature.authorization.domain.entity.TokenInfo
import me.bookk.feature.authorization.domain.entity.UserProfile

internal fun StartSignUp.UserData.toRemote(): PassKeySignUpStartInfo {
    return PassKeySignUpStartInfo(
        name = name,
        email = email,
    )
}

internal fun EmailVerificationStartedRemote.toDomain(): EmailVerification {
    return EmailVerification(
        id = verificationId,
        expiresAt = expiresAt,
        resendAvailableAt = resendAvailableAt,
    )
}

internal fun SignUpChallengeResponseRemote.toDomain(): ServerSignUpChallenge {
    return ServerSignUpChallenge(
        requestId = requestId,
        displayName = displayName,
        jsonChallengeData = challengeJson,
        challenge = challenge,
        userHandle = userHandle,
        emailVerification = emailVerification.toDomain(),
    )
}

internal fun TokenInfoResponse.toDomain(): TokenInfo {
    return TokenInfo(
        accessToken = accessToken,
        refreshToken = refreshToken,
    )
}

internal fun RegistrationData.toRemote(cookieSession: Boolean): VerifyAccountCreationRequest {
    return VerifyAccountCreationRequest(
        requestId = requestId,
        deviceInfo = VerifyAccountCreationRequest.DeviceInfo(
            deviceName = deviceInfo.deviceName,
            deviceUUID = deviceInfo.deviceUUID,
        ),
        userInfo = VerifyAccountCreationRequest.UserInfo(
            name = userInfo.name,
            email = userInfo.email,
        ),
        publicKeyCredentialJson = publicKeyCredentialJson,
        acceptedDocuments = acceptedDocuments.toRemote(),
        verificationId = verificationId,
        emailCode = emailCode,
        cookieSession = cookieSession,
    )
}

internal fun AuthChallengeResponse.toDomain(): ServerAuthenticationChallenge {
    return ServerAuthenticationChallenge(
        requestId = requestId,
        challengeJson = challengeJson,
        challenge = challenge,
    )
}

internal fun SignInData.toRemote(cookieSession: Boolean): VerifyAuthRequest {
    return VerifyAuthRequest(
        requestId = requestId,
        deviceInfo = VerifyAuthRequest.DeviceInfo(
            deviceUUID = deviceInfo.deviceUUID,
            deviceName = deviceInfo.deviceName,
        ),
        publicKeyCredentialJson = publicKeyCredentialJson,
        cookieSession = cookieSession,
    )
}

internal fun TelegramSignInData.toRemote(): TelegramSignInRequestRemote {
    return TelegramSignInRequestRemote(
        initData = initData,
        deviceInfo = VerifyAuthRequest.DeviceInfo(
            deviceUUID = deviceInfo.deviceUUID,
            deviceName = deviceInfo.deviceName,
        ),
        acceptedDocuments = acceptedDocuments?.toRemote(),
    )
}

internal fun DemoStartData.toRemote(): DemoStartRequestRemote {
    return DemoStartRequestRemote(
        deviceInfo = VerifyAuthRequest.DeviceInfo(
            deviceUUID = deviceInfo.deviceUUID,
            deviceName = deviceInfo.deviceName,
        ),
        acceptedDocuments = acceptedDocuments.toRemote(),
        timeZone = timeZone,
        businessKind = businessKind?.let(DemoBusinessKindRemote::fromDomain),
    )
}

internal fun DemoUpgradeData.toRemote(): DemoUpgradeFinishRequestRemote {
    return DemoUpgradeFinishRequestRemote(
        requestId = requestId,
        publicKeyCredentialJson = publicKeyCredentialJson,
        verificationId = verificationId,
        emailCode = emailCode,
        name = name,
        refreshToken = refreshToken,
    )
}

internal fun AccountRecoveryChallengeRemote.toDomain(): AccountRecoveryChallenge {
    return AccountRecoveryChallenge(
        requestId = requestId,
        displayName = displayName,
        jsonChallengeData = challengeJson,
        challenge = challenge,
        userHandle = userHandle,
    )
}

internal fun AccountRecoveryData.toRemote(): AccountRecoveryFinishRequestRemote {
    return AccountRecoveryFinishRequestRemote(
        requestId = requestId,
        publicKeyCredentialJson = publicKeyCredentialJson,
        deviceInfo = VerifyAuthRequest.DeviceInfo(
            deviceUUID = deviceUuid,
            deviceName = deviceName,
        ),
    )
}

private fun AcceptedLegalDocuments.toRemote(): AcceptedLegalDocumentsRemote {
    return AcceptedLegalDocumentsRemote(
        privacyPolicy = privacyPolicy,
        termsOfService = termsOfService,
        dataProcessingAgreement = dataProcessingAgreement,
    )
}

internal fun UserProfileEntity.toDomain(): UserProfile {
    return UserProfile(
        id = id,
        firstName = firstName,
        lastName = lastName,
        email = email,
        phone = phone,
        isTelegramAttached = isTelegramAttached,
    )
}

internal fun UserProfile.toRemote(): UserProfileRemote {
    return UserProfileRemote(
        id = id,
        firstName = firstName,
        lastName = lastName,
        email = email,
        phone = phone,
    )
}

internal fun UserProfile.toDb(): UserProfileEntity {
    return UserProfileEntity(
        id = id,
        firstName = firstName,
        lastName = lastName,
        email = email,
        phone = phone,
        isTelegramAttached = isTelegramAttached,
    )
}

internal fun UserProfileRemote.toDomain(): UserProfile {
    return UserProfile(
        id = id,
        firstName = firstName,
        lastName = lastName,
        email = email,
        phone = phone,
        isTelegramAttached = telegramUserId != null,
    )
}

internal fun DeleteAccountRequest.toRemote(): DeleteAccountRequestRemote {
    return DeleteAccountRequestRemote(
        confirmationToken = confirmationToken,
    )
}
