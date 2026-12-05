package me.bookk.site.guides

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class BusinessRowTest {

    @Test
    fun `shows the first three rows around a team row`() = runUnitTest {
        given()
        val tapped = BusinessRow.SERVICES

        whenn()
        val rows = tapped.neighbourhood()

        then()
        assertEquals(listOf(BusinessRow.EMPLOYEES, BusinessRow.CLIENTS, BusinessRow.SERVICES), rows)
    }

    @Test
    fun `centres a lower row between its neighbours`() = runUnitTest {
        given()
        val tapped = BusinessRow.SETTINGS

        whenn()
        val rows = tapped.neighbourhood()

        then()
        assertEquals(
            listOf(BusinessRow.BUSINESS_LINK, BusinessRow.SETTINGS, BusinessRow.PLUGINS),
            rows,
        )
    }

    @Test
    fun `ends with the last row when it is tapped`() = runUnitTest {
        given()
        val tapped = BusinessRow.DATA_EXPORT

        whenn()
        val rows = tapped.neighbourhood()

        then()
        assertEquals(
            listOf(BusinessRow.SETTINGS, BusinessRow.PLUGINS, BusinessRow.DATA_EXPORT),
            rows,
        )
    }
}
