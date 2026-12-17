package me.bookk.feature.authorization.data.local

internal interface WebAuthn {
    suspend fun create(publicKeyJson: String): String
    suspend fun get(publicKeyJson: String): String
    suspend fun signalUnknownCredential(relyingParty: String, credentialId: String)
    suspend fun signalAllAcceptedCredentials(
        relyingParty: String,
        userHandle: String,
        credentialIds: List<String>,
    )
}

internal class WebAuthnException(
    val name: String,
    message: String?,
) : Exception(message)
