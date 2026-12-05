package me.bookk.shared.common

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PasskeyEnvironmentTest {

    @Test
    fun `signals passkeys when the api is served from the relying party domain`() = runUnitTest {
        given()
        val baseUrl = "https://bookkme.app/api"

        whenn()
        val result = passkeySignalsFor(baseUrl)

        then()
        assertTrue(result.isEnabled)
    }

    @Test
    fun `does not signal passkeys when the api is a subdomain sharing the relying party`() =
        runUnitTest {
            given()
            val baseUrl = "https://local.bookkme.app/api"

            whenn()
            val result = passkeySignalsFor(baseUrl)

            then()
            assertFalse(result.isEnabled)
        }

    @Test
    fun `does not signal passkeys when no api is configured`() = runUnitTest {
        given()
        val baseUrl = ""

        whenn()
        val result = passkeySignalsFor(baseUrl)

        then()
        assertFalse(result.isEnabled)
    }

    @Test
    fun `uses the registrable domain of a subdomain api as the relying party`() = runUnitTest {
        given()
        val baseUrl = "https://local.bookkme.app/api"

        whenn()
        val result = relyingPartyOf(baseUrl)

        then()
        assertEquals("bookkme.app", result)
    }
}
