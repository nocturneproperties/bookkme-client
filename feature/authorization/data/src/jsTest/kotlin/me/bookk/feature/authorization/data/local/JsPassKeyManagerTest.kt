package me.bookk.feature.authorization.data.local

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import me.bookk.feature.authorization.domain.datasource.registration.PasskeyVerificationPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class JsPassKeyManagerTest {

    private class FakeWebAuthn : WebAuthn {
        val createdWith = mutableListOf<String>()
        val requestedWith = mutableListOf<String>()
        val unknownCredentials = mutableListOf<Pair<String, String>>()
        val acceptedCredentials = mutableListOf<Triple<String, String, List<String>>>()
        var failure: WebAuthnException? = null

        override suspend fun create(publicKeyJson: String): String {
            createdWith += publicKeyJson
            failure?.let { throw it }
            return REGISTRATION_JSON
        }

        override suspend fun get(publicKeyJson: String): String {
            requestedWith += publicKeyJson
            failure?.let { throw it }
            return ASSERTION_JSON
        }

        override suspend fun signalUnknownCredential(relyingParty: String, credentialId: String) {
            unknownCredentials += relyingParty to credentialId
        }

        override suspend fun signalAllAcceptedCredentials(
            relyingParty: String,
            userHandle: String,
            credentialIds: List<String>,
        ) {
            acceptedCredentials += Triple(relyingParty, userHandle, credentialIds)
        }
    }

    private class Fixture {
        val webAuthn = FakeWebAuthn()
        val sut = JsPassKeyManager(RELYING_PARTY, webAuthn)
    }

    @Test
    fun `creates the passkey from the public key options of the challenge`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.create(creationRequest())

        then()
        assertEquals(listOf(CREATION_OPTIONS_JSON), fixture.webAuthn.createdWith)
    }

    @Test
    fun `returns the registration the browser created`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.create(creationRequest())

        then()
        assertEquals(REGISTRATION_JSON, result.jsonPayload)
    }

    @Test
    fun `asks the browser for a passkey with the public key options of the challenge`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            fixture.sut.authorize(authorizationRequest())

            then()
            assertEquals(listOf(REQUEST_OPTIONS_JSON), fixture.webAuthn.requestedWith)
        }

    @Test
    fun `returns the assertion the browser signed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.authorize(authorizationRequest())

        then()
        assertEquals(ASSERTION_JSON, result.jsonPayload)
    }

    @Test
    fun `reports a dismissed passkey prompt as cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.webAuthn.failure = WebAuthnException("NotAllowedError", "dismissed")

        whenn()
        then()
        assertFailsWith<PassKeyManager.Error.UserCancelled> {
            fixture.sut.authorize(authorizationRequest())
        }
    }

    @Test
    fun `reports a dismissed passkey creation as cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.webAuthn.failure = WebAuthnException("NotAllowedError", "dismissed")

        whenn()
        then()
        assertFailsWith<PassKeyManager.Error.UserCancelled> {
            fixture.sut.create(creationRequest())
        }
    }

    @Test
    fun `reports a page outside the relying party as an infrastructure failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.webAuthn.failure = WebAuthnException("SecurityError", "rp id")

        whenn()
        then()
        assertFailsWith<PassKeyManager.Error.Infrastructure> {
            fixture.sut.authorize(authorizationRequest())
        }
    }

    @Test
    fun `reports a browser without passkeys as an infrastructure failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.webAuthn.failure = WebAuthnException("NotSupportedError", "no passkeys")

        whenn()
        then()
        assertFailsWith<PassKeyManager.Error.Infrastructure> {
            fixture.sut.create(creationRequest())
        }
    }

    @Test
    fun `reports any other browser failure as unknown with its cause`() = runUnitTest {
        given()
        val fixture = Fixture()
        val failure = WebAuthnException("InvalidStateError", "already registered")
        fixture.webAuthn.failure = failure

        whenn()
        val error = assertFailsWith<PassKeyManager.Error.Unknown> {
            fixture.sut.create(creationRequest())
        }

        then()
        assertSame(failure, error.cause)
    }

    @Test
    fun `tells the browser which passkey the relying party does not know`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.signalUnknownPasskey(PasskeyVerificationPayload(ASSERTION_JSON))

        then()
        assertEquals(listOf(RELYING_PARTY to "AAECAw"), fixture.webAuthn.unknownCredentials)
    }

    @Test
    fun `tells the browser which passkeys the account still accepts`() = runUnitTest {
        given()
        val fixture = Fixture()
        val passkeys = PassKeyManager.AcceptedPasskeys("bookkme.app", "dXNlcg", listOf("AAECAw"))

        whenn()
        fixture.sut.signalAcceptedPasskeys(passkeys)

        then()
        assertEquals(
            listOf(Triple("bookkme.app", "dXNlcg", listOf("AAECAw"))),
            fixture.webAuthn.acceptedCredentials,
        )
    }

    private fun creationRequest(): PassKeyManager.CreationRequest {
        return PassKeyManager.CreationRequest(
            userId = "dXNlcg",
            userName = "Ann",
            challengeJson = """{"publicKey":$CREATION_OPTIONS_JSON}""",
            challenge = "Y2hhbGxlbmdl",
        )
    }

    private fun authorizationRequest(): PassKeyManager.AuthorizationRequest {
        return PassKeyManager.AuthorizationRequest(
            challengeJson = """{"publicKey":$REQUEST_OPTIONS_JSON}""",
            challenge = "Y2hhbGxlbmdl",
        )
    }

    private companion object {
        const val RELYING_PARTY = "bookkme.app"
        const val CREATION_OPTIONS_JSON =
            """{"rp":{"name":"BookkMe","id":"bookkme.app"},"user":{"name":"Ann","displayName":"Ann","id":"dXNlcg"},"challenge":"Y2hhbGxlbmdl"}"""
        const val REQUEST_OPTIONS_JSON =
            """{"challenge":"Y2hhbGxlbmdl","rpId":"bookkme.app","userVerification":"required"}"""
        const val REGISTRATION_JSON =
            """{"id":"AAECAw","rawId":"AAECAw","type":"public-key","response":{}}"""
        const val ASSERTION_JSON =
            """{"id":"AAECAw","rawId":"AAECAw","type":"public-key","response":{"userHandle":"dXNlcg"}}"""
    }
}
