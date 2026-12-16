package me.bookk.shared.common

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class PasskeyEnvironmentTest {

    @Test
    fun `uses the production site domain as the relying party of the production api`() =
        runUnitTest {
            given()
            val baseUrl = "https://app.bookkme.com/api"

            whenn()
            val result = relyingPartyOf(baseUrl)

            then()
            assertEquals("bookkme.com", result)
        }

    @Test
    fun `uses the development domain as the relying party of the development api`() = runUnitTest {
        given()
        val baseUrl = "https://local-app.bookkme.app/api"

        whenn()
        val result = relyingPartyOf(baseUrl)

        then()
        assertEquals("bookkme.app", result)
    }

    @Test
    fun `uses the api host itself as the relying party when it is a registrable domain`() =
        runUnitTest {
            given()
            val baseUrl = "https://booking.example/api"

            whenn()
            val result = relyingPartyOf(baseUrl)

            then()
            assertEquals("booking.example", result)
        }
}
