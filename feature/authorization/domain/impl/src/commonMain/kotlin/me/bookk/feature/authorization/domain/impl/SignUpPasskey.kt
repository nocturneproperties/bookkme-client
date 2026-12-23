package me.bookk.feature.authorization.domain.impl

import me.bookk.core.Logger
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import me.bookk.feature.authorization.domain.datasource.registration.PasskeyVerificationPayload
import me.bookk.feature.authorization.domain.datasource.registration.ServerSignUpChallenge
import me.bookk.feature.authorization.domain.datasource.registration.SignUpSession
import me.bookk.feature.authorization.domain.datasource.registration.SignUpSessionDataSource

internal class SignUpPasskey(
    private val passKeyManager: PassKeyManager,
    private val signUpSessionDataSource: SignUpSessionDataSource,
) {
    private val logger = Logger.create("SignUpPasskey")

    suspend fun obtain(
        session: SignUpSession,
        challenge: ServerSignUpChallenge,
        creationFailure: () -> Throwable,
    ): PasskeyVerificationPayload {
        session.attestation?.let { return it }

        val attestation = create(challenge, creationFailure)
        signUpSessionDataSource.save(session.copy(attestation = attestation))
        return attestation
    }

    private suspend fun create(
        challenge: ServerSignUpChallenge,
        creationFailure: () -> Throwable,
    ): PasskeyVerificationPayload {
        return runSuspendCatching { passKeyManager.create(challenge.toCreationRequest()) }
            .getOrElse {
                logger.e(it)
                throw if (it is PassKeyManager.Error.UserCancelled) {
                    Error.Ignore(it)
                } else {
                    creationFailure()
                }
            }
    }

    private fun ServerSignUpChallenge.toCreationRequest(): PassKeyManager.CreationRequest {
        return PassKeyManager.CreationRequest(
            userId = userHandle,
            userName = displayName,
            challengeJson = jsonChallengeData,
            challenge = challenge,
        )
    }
}
