package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlinx.coroutines.flow.flowOf
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsViewer
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.entity.UserProfile
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class GetAnalyticsViewerImplTest {

    private val userId = Uuid.random()

    private class Fixture(
        business: Business,
        userId: Uuid,
    ) {
        val observeUserBusinessesChanges = mock<ObserveUserBusinessesChanges> {
            every { invoke() } returns flowOf(listOf(business))
        }
        val userProfileCRUD = mock<UserProfileCRUD> {
            everySuspend { get() } returns
                UserProfile(userId, "Olena", "Kovalenko", "olena@example.com")
        }
        val sut = GetAnalyticsViewerImpl(observeUserBusinessesChanges, userProfileCRUD)
    }

    @Test
    fun `lets the owner see the whole business`() = runUnitTest {
        given()
        val fixture = Fixture(stubBusiness(ownerId = userId, employeeId = stubEmployeeId), userId)

        whenn()
        val viewer = fixture.sut(stubBusinessId)

        then()
        assertEquals(AnalyticsViewer(AnalyticsScope.Business, isOwner = true), viewer)
    }

    @Test
    fun `lets an employee see their own appointments`() = runUnitTest {
        given()
        val fixture =
            Fixture(stubBusiness(ownerId = Uuid.random(), employeeId = stubEmployeeId), userId)

        whenn()
        val viewer = fixture.sut(stubBusinessId)

        then()
        assertEquals(
            AnalyticsViewer(AnalyticsScope.Employee(stubEmployeeId), isOwner = false),
            viewer,
        )
    }
}
