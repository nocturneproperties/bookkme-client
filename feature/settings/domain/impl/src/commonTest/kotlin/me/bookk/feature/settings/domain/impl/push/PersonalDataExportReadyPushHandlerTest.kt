package me.bookk.feature.settings.domain.impl.push

import library.notifications.api.PushTarget
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class PersonalDataExportReadyPushHandlerTest {

    private class Fixture {
        val sut = PersonalDataExportReadyPushHandler()
    }

    @Test
    fun `opens pushes of its types`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val types = fixture.sut.types

        then()
        assertEquals(setOf("account.data_export_ready"), types)
    }

    @Test
    fun `opens personal data export`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(emptyMap())

        then()
        assertEquals(PushTarget.PersonalDataExport, target)
    }
}
