package me.bookk.feature.authorization.data.local

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import me.bookk.feature.authorization.domain.datasource.registration.PasskeyVerificationPayload

internal class JsPassKeyManager(
    private val relyingParty: String,
    private val webAuthn: WebAuthn,
) : PassKeyManager {

    override suspend fun create(
        challenge: PassKeyManager.CreationRequest,
    ): PasskeyVerificationPayload {
        val registration = runWebAuthn { webAuthn.create(publicKeyOf(challenge.challengeJson)) }
        return PasskeyVerificationPayload(registration)
    }

    override suspend fun authorize(
        challenge: PassKeyManager.AuthorizationRequest,
    ): PasskeyVerificationPayload {
        val assertion = runWebAuthn { webAuthn.get(publicKeyOf(challenge.challengeJson)) }
        return PasskeyVerificationPayload(assertion)
    }

    override suspend fun signalUnknownPasskey(assertion: PasskeyVerificationPayload) {
        val passkey = PasskeyAssertion.from(assertion)
        webAuthn.signalUnknownCredential(relyingParty, passkey.credentialId)
    }

    override suspend fun signalAcceptedPasskeys(passkeys: PassKeyManager.AcceptedPasskeys) {
        webAuthn.signalAllAcceptedCredentials(
            relyingParty = passkeys.relyingParty,
            userHandle = passkeys.userHandle,
            credentialIds = passkeys.credentialIds,
        )
    }

    private suspend fun runWebAuthn(request: suspend () -> String): String {
        return try {
            request()
        } catch (e: WebAuthnException) {
            throw e.toPassKeyError()
        }
    }
}

private fun publicKeyOf(challengeJson: String): String {
    return Json.parseToJsonElement(challengeJson).jsonObject.getValue("publicKey").toString()
}

private fun WebAuthnException.toPassKeyError(): PassKeyManager.Error {
    return when (name) {
        "NotAllowedError" -> PassKeyManager.Error.UserCancelled()
        "SecurityError", "NotSupportedError" -> PassKeyManager.Error.Infrastructure()
        else -> PassKeyManager.Error.Unknown(this)
    }
}
