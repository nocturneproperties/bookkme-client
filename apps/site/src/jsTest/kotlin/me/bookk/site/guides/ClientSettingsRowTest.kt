package me.bookk.site.guides

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class ClientSettingsRowTest {

    @Test
    fun `shows the first three rows around the first row`() = runUnitTest {
        given()
        val tapped = ClientSettingsRow.NOTIFICATIONS

        whenn()
        val rows = tapped.neighbourhood()

        then()
        assertEquals(
            listOf(
                ClientSettingsRow.NOTIFICATIONS,
                ClientSettingsRow.PRIVACY,
                ClientSettingsRow.EXPORT_MY_DATA,
            ),
            rows,
        )
    }

    @Test
    fun `centres a middle row between its neighbours`() = runUnitTest {
        given()
        val tapped = ClientSettingsRow.TERMS_OF_USE

        whenn()
        val rows = tapped.neighbourhood()

        then()
        assertEquals(
            listOf(
                ClientSettingsRow.CONTACT_US,
                ClientSettingsRow.TERMS_OF_USE,
                ClientSettingsRow.PRIVACY_POLICY,
            ),
            rows,
        )
    }

    @Test
    fun `ends with delete account when it is tapped`() = runUnitTest {
        given()
        val tapped = ClientSettingsRow.DELETE_ACCOUNT

        whenn()
        val rows = tapped.neighbourhood()

        then()
        assertEquals(
            listOf(
                ClientSettingsRow.TERMS_OF_USE,
                ClientSettingsRow.PRIVACY_POLICY,
                ClientSettingsRow.DELETE_ACCOUNT,
            ),
            rows,
        )
    }
}
