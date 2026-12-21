package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.entity.BusinessAccess
import me.bookk.feature.business.domain.datasource.BusinessAccessDataSource
import me.bookk.feature.business.domain.impl.stubBusiness
import kotlin.test.Test
import kotlin.test.assertEquals

class GetCachedBusinessAccessImplTest {

    private class Fixture {
        val dataSource = mock<BusinessAccessDataSource>()
        val sut = GetCachedBusinessAccessImpl(dataSource)
    }

    @Test
    fun `returns the access kept in memory`() = runUnitTest {
        given()
        val fixture = Fixture()
        val access =
            BusinessAccess(stubBusiness(), userId = null, isAppointmentsPluginEnabled = false)
        every { fixture.dataSource.get() } returns access

        whenn()
        val result = fixture.sut()

        then()
        assertEquals(access, result)
    }
}
