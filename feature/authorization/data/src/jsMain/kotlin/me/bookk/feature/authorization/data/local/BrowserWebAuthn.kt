package me.bookk.feature.authorization.data.local

import kotlinx.coroutines.await
import kotlin.coroutines.cancellation.CancellationException
import kotlin.js.Promise
import kotlin.js.json

internal class BrowserWebAuthn : WebAuthn {

    override suspend fun create(publicKeyJson: String): String {
        val passkeys = browserPasskeys()
        return request { signal ->
            val publicKey = passkeys.type.parseCreationOptionsFromJSON(JSON.parse(publicKeyJson))
            passkeys.container.create(json("publicKey" to publicKey, "signal" to signal))
        }
    }

    override suspend fun get(publicKeyJson: String): String {
        val passkeys = browserPasskeys()
        return request { signal ->
            val publicKey = passkeys.type.parseRequestOptionsFromJSON(JSON.parse(publicKeyJson))
            passkeys.container.get(json("publicKey" to publicKey, "signal" to signal))
        }
    }

    override suspend fun signalUnknownCredential(relyingParty: String, credentialId: String) {
        val type = signallingType("signalUnknownCredential") ?: return

        type.signalUnknownCredential(json("rpId" to relyingParty, "credentialId" to credentialId))
            .await()
    }

    override suspend fun signalAllAcceptedCredentials(
        relyingParty: String,
        userHandle: String,
        credentialIds: List<String>,
    ) {
        val type = signallingType("signalAllAcceptedCredentials") ?: return

        val accepted = json(
            "rpId" to relyingParty,
            "userId" to userHandle,
            "allAcceptedCredentialIds" to credentialIds.toTypedArray(),
        )
        type.signalAllAcceptedCredentials(accepted).await()
    }

    private suspend fun request(start: (Any?) -> Promise<PublicKeyCredential?>): String {
        val abort = AbortController()
        val credential = try {
            start(abort.signal).await()
        } catch (e: CancellationException) {
            abort.abort()
            throw e
        } catch (e: Throwable) {
            throw e.toWebAuthnException()
        }
        return JSON.stringify(credential?.toJSON() ?: throw noCredential())
    }
}

private class BrowserPasskeys(
    val type: PublicKeyCredentialType,
    val container: CredentialsContainer,
)

private fun browserPasskeys(): BrowserPasskeys {
    val type = publicKeyCredentialType()?.takeIf { it.supportsJsonOptions() }
    val container = credentialsContainer()
    if (type == null || container == null) throw notSupported()

    return BrowserPasskeys(type, container)
}

private fun signallingType(method: String): PublicKeyCredentialType? {
    return publicKeyCredentialType()?.takeIf { it.supports(method) }
}

private fun PublicKeyCredentialType.supportsJsonOptions(): Boolean {
    return supports("parseCreationOptionsFromJSON") && supports("parseRequestOptionsFromJSON")
}

private fun PublicKeyCredentialType.supports(method: String): Boolean {
    return jsTypeOf(asDynamic()[method]) == "function"
}

private fun Throwable.toWebAuthnException(): WebAuthnException {
    val name = asDynamic().name as? String
    return WebAuthnException(name ?: "UnknownError", message)
}

private fun notSupported(): WebAuthnException {
    return WebAuthnException("NotSupportedError", "This browser does not support passkeys")
}

private fun noCredential(): WebAuthnException {
    return WebAuthnException("UnknownError", "The browser returned no passkey")
}

private fun publicKeyCredentialType(): PublicKeyCredentialType? {
    return js("globalThis.PublicKeyCredential")
}

private fun credentialsContainer(): CredentialsContainer? {
    return js("globalThis.navigator && globalThis.navigator.credentials")
}

private external interface PublicKeyCredentialType {
    fun parseCreationOptionsFromJSON(options: Any?): Any?
    fun parseRequestOptionsFromJSON(options: Any?): Any?
    fun signalUnknownCredential(options: Any?): Promise<Any?>
    fun signalAllAcceptedCredentials(options: Any?): Promise<Any?>
}

private external interface CredentialsContainer {
    fun create(options: Any?): Promise<PublicKeyCredential?>
    fun get(options: Any?): Promise<PublicKeyCredential?>
}

private external interface PublicKeyCredential {
    fun toJSON(): Any?
}

private external class AbortController {
    val signal: Any?
    fun abort()
}
