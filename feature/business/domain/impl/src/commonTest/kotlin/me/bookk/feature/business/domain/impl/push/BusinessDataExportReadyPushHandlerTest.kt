package me.bookk.feature.business.domain.impl.push

import library.notifications.api.PushTarget
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class BusinessDataExportReadyPushHandlerTest {

    private class Fixture {
        val sut = BusinessDataExportReadyPushHandler()
    }

    private val businessId = Uuid.random()
    private val entityId = Uuid.random()

    @Test
    fun `opens pushes of its types`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val types = fixture.sut.types

        then()
        assertEquals(setOf("account.business_data_export_ready"), types)
    }

    @Test
    fun `opens export of the push business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(mapOf("businessId" to businessId.toString()))

        then()
        assertEquals(PushTarget.BusinessDataExport(businessId), target)
    }

    @Test
    fun `opens nothing without business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(emptyMap())

        then()
        assertNull(target)
    }

    @Test
    fun `opens nothing with malformed business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(mapOf("businessId" to "not-a-uuid"))

        then()
        assertNull(target)
    }
}
