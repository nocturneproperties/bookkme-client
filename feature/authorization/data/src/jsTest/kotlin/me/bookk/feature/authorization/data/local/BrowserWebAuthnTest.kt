package me.bookk.feature.authorization.data.local

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BrowserWebAuthnTest {

    private class Fixture {
        val sut = BrowserWebAuthn()
    }

    @Test
    fun `reports a runtime without passkeys as not supported when creating one`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val error = assertFailsWith<WebAuthnException> { fixture.sut.create("{}") }

        then()
        assertEquals("NotSupportedError", error.name)
    }

    @Test
    fun `reports a runtime without passkeys as not supported when signing in`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val error = assertFailsWith<WebAuthnException> { fixture.sut.get("{}") }

        then()
        assertEquals("NotSupportedError", error.name)
    }

    @Test
    fun `leaves an unknown passkey alone when the runtime cannot signal`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = runCatching { fixture.sut.signalUnknownCredential("bookkme.app", "AAECAw") }

        then()
        assertEquals(true, result.isSuccess)
    }

    @Test
    fun `leaves accepted passkeys alone when the runtime cannot signal`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = runCatching {
            fixture.sut.signalAllAcceptedCredentials("bookkme.app", "dXNlcg", listOf("AAECAw"))
        }

        then()
        assertEquals(true, result.isSuccess)
    }
}
