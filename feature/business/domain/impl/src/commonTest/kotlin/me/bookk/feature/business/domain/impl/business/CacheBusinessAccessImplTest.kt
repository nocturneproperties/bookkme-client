package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.entity.UserProfile
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessAccess
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.domain.datasource.BusinessAccessDataSource
import me.bookk.feature.business.domain.impl.stubBusiness
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class CacheBusinessAccessImplTest {

    private class Fixture(
        business: Business? = stubBusiness(),
        pluginEnabled: Boolean? = true,
        profile: UserProfile? = UserProfile(USER_ID, "Anna", "Nowak", "anna@example.com"),
    ) {
        val dataSource = mock<BusinessAccessDataSource> {
            every { save(any()) } returns Unit
        }
        val observeDashboardBusinessChanges = mock<ObserveDashboardBusinessChanges> {
            every { invoke() } returns flowOf(business)
        }
        val isAppointmentsPluginEnabled = mock<IsAppointmentsPluginEnabled> {
            every { flow(any()) } returns flowOf(pluginEnabled)
        }
        val userProfileCRUD = mock<UserProfileCRUD> {
            every { observe() } returns flowOf(profile)
        }
        val sut = CacheBusinessAccessImpl(
            observeDashboardBusinessChanges,
            isAppointmentsPluginEnabled,
            userProfileCRUD,
            dataSource,
        )
    }

    @Test
    fun `saves the dashboard business with the user and plugin state`() = runUnitTest {
        given()
        val business = stubBusiness()
        val fixture = Fixture(business = business)

        whenn()
        fixture.sut().first()

        then()
        verify {
            fixture.dataSource.save(
                BusinessAccess(business, USER_ID, isAppointmentsPluginEnabled = true),
            )
        }
    }

    @Test
    fun `treats an unknown plugin state as disabled`() = runUnitTest {
        given()
        val fixture = Fixture(pluginEnabled = null)

        whenn()
        val access = fixture.sut().first()

        then()
        assertEquals(false, access?.isAppointmentsPluginEnabled)
    }

    @Test
    fun `saves no access when there is no dashboard business`() = runUnitTest {
        given()
        val fixture = Fixture(business = null)

        whenn()
        val access = fixture.sut().first()

        then()
        assertNull(access)
        verify { fixture.dataSource.save(null) }
    }

    private companion object {
        val USER_ID = Uuid.random()
    }
}
