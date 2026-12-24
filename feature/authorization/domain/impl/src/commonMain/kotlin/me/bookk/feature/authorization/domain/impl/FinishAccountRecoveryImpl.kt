package me.bookk.feature.authorization.domain.impl

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import library.device.api.DeviceFacade
import me.bookk.core.Logger
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.authorization.domain.api.FinishAccountRecovery
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryChallenge
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryData
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryDataSource
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySession
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySessionDataSource
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import me.bookk.feature.authorization.domain.datasource.registration.PasskeyVerificationPayload

internal class FinishAccountRecoveryImpl(
    private val recoveryDataSource: AccountRecoveryDataSource,
    private val sessionDataSource: AccountRecoverySessionDataSource,
    private val authorizationDataSource: AuthorizationDataSource,
    private val deviceDataSource: DeviceDataSource,
    private val deviceFacade: DeviceFacade,
    private val passKeyManager: PassKeyManager,
    private val initialAppDataFetch: InitialAppDataFetch,
) : FinishAccountRecovery {
    private val logger = Logger.create("FinishAccountRecovery")

    override suspend fun invoke(code: String) {
        val session = sessionDataSource.get()
            ?: throw FinishAccountRecovery.Error.RecoveryNotStarted()

        val challenge = obtainChallenge(session, code)
        val attestation = obtainPasskey(session, challenge)
        val data = createRecoveryData(challenge, attestation)
        val wasSentBefore = session.attestation != null
        withContext(NonCancellable) { restoreAccess(data, wasSentBefore) }
        signIn()
    }

    private suspend fun obtainChallenge(
        session: AccountRecoverySession,
        code: String,
    ): AccountRecoveryChallenge {
        session.challenge?.let { return it }

        val challenge = redeemCode(session, code)
        sessionDataSource.save(session.copy(challenge = challenge))
        return challenge
    }

    private suspend fun redeemCode(
        session: AccountRecoverySession,
        code: String,
    ): AccountRecoveryChallenge {
        return runSuspendCatching {
            recoveryDataSource.getPasskeyChallenge(session.verification.id, code)
        }
            .onBusinessError { throw it.toEmailVerificationError() ?: endRecovery(it) }
            .getOrThrow()
    }

    private suspend fun obtainPasskey(
        session: AccountRecoverySession,
        challenge: AccountRecoveryChallenge,
    ): PasskeyVerificationPayload {
        session.attestation?.let { return it }

        val attestation = createPasskey(challenge)
        sessionDataSource.save(session.copy(challenge = challenge, attestation = attestation))
        return attestation
    }

    private suspend fun createPasskey(
        challenge: AccountRecoveryChallenge,
    ): PasskeyVerificationPayload {
        return runSuspendCatching { passKeyManager.create(challenge.toCreationRequest()) }
            .getOrElse {
                logger.e(it)
                throw if (it is PassKeyManager.Error.UserCancelled) {
                    Error.Ignore(it)
                } else {
                    FinishAccountRecovery.Error.PasskeyCreationFailed()
                }
            }
    }

    private fun AccountRecoveryChallenge.toCreationRequest(): PassKeyManager.CreationRequest {
        return PassKeyManager.CreationRequest(
            userId = userHandle,
            userName = displayName,
            challengeJson = jsonChallengeData,
            challenge = challenge,
        )
    }

    private suspend fun createRecoveryData(
        challenge: AccountRecoveryChallenge,
        attestation: PasskeyVerificationPayload,
    ): AccountRecoveryData {
        return AccountRecoveryData(
            requestId = challenge.requestId,
            publicKeyCredentialJson = attestation.jsonPayload,
            deviceUuid = deviceDataSource.getOrCreateDeviceUUID(),
            deviceName = deviceFacade.getDeviceName(),
        )
    }

    private suspend fun restoreAccess(data: AccountRecoveryData, wasSentBefore: Boolean) {
        val tokenInfo = runSuspendCatching { recoveryDataSource.finishRecovery(data) }
            .onBusinessError { throw endRecovery(it).orUnconfirmed(wasSentBefore) }
            .getOrThrow()
        sessionDataSource.clear()
        authorizationDataSource.saveAuthorizationTokens(tokenInfo)
        authorizationDataSource.invalidateClientTokens()
    }

    private fun Throwable.orUnconfirmed(wasSentBefore: Boolean): Throwable {
        return if (wasSentBefore && this is FinishAccountRecovery.Error.ChallengeWindowExpired) {
            FinishAccountRecovery.Error.RecoveryUnconfirmed()
        } else {
            this
        }
    }

    private fun endRecovery(rejection: Error.BusinessError): Throwable {
        val error = rejection.toFinishError() ?: return rejection
        sessionDataSource.clear()
        return error
    }

    private fun Error.BusinessError.toFinishError(): Throwable? {
        return when (errorCode) {
            AuthErrorCodes.ACCOUNT_RECOVERY_CLOSED -> {
                FinishAccountRecovery.Error.RecoveryClosed()
            }

            AuthErrorCodes.VERIFICATION_FAILED -> {
                FinishAccountRecovery.Error.PasskeyVerificationFailed()
            }

            AuthErrorCodes.CHALLENGE_WINDOW_EXPIRED -> {
                FinishAccountRecovery.Error.ChallengeWindowExpired()
            }

            else -> {
                null
            }
        }
    }

    private suspend fun signIn() {
        runSuspendCatching { initialAppDataFetch.rawFetch() }
            .onFailure {
                logger.e(it)
                throw FinishAccountRecovery.Error.SignInFailed()
            }
        authorizationDataSource.setAuthorizationStatus(true)
    }
}
