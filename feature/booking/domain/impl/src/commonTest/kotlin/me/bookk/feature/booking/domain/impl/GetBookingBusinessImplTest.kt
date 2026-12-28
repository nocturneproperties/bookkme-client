package me.bookk.feature.booking.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.Business
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class GetBookingBusinessImplTest {

    private val businessId = Uuid.random()

    private inner class Fixture {
        val getBusinesses = mock<GetBusinesses> {
            everySuspend { refresh(any()) } returns emptyList()
        }
        val sut = GetBookingBusinessImpl(getBusinesses)

        fun stubCache(vararg businesses: Business) {
            every { getBusinesses.flow(setOf(businessId)) } returns flowOf(businesses.toList())
        }
    }

    @Test
    fun `emits the business's info, address, logo and filled in contacts`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubCache(stubContactableBusiness(businessId))

        whenn()
        val business = fixture.sut.flow(businessId).first()

        then()
        assertEquals(STUB_BOOKING_BUSINESS, business)
    }

    @Test
    fun `emits only the name of a business with nothing filled in`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubCache(stubBusiness(businessId, "Studio Lumen"))

        whenn()
        val business = fixture.sut.flow(businessId).first()

        then()
        assertEquals("Studio Lumen", business?.name)
        assertEquals("", business?.address)
        assertEquals(emptyList(), business?.contacts)
    }

    @Test
    fun `emits null while the business is not cached`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubCache()

        whenn()
        val business = fixture.sut.flow(businessId).first()

        then()
        assertNull(business)
    }

    @Test
    fun `refreshes the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(businessId)

        then()
        verifySuspend { fixture.getBusinesses.refresh(setOf(businessId)) }
    }
}
