package me.bookk.feature.business.data.mapping

import kotlinx.datetime.TimeZone
import library.money.api.Currency
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.relation.BusinessLocal
import me.bookk.feature.business.data.remote.model.BusinessPermissionsRemote
import me.bookk.feature.business.data.remote.model.BusinessRemote
import me.bookk.feature.business.data.remote.model.ResourcePermissionRemote
import me.bookk.feature.business.data.remote.model.toRemote
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class BusinessScheduleSetMappingTest {
    private fun business(): Business {
        val permissions = ResourcePermission(false, false, false)
        return Business(
            id = Uuid.parse("00000000-0000-0000-0000-000000000001"),
            name = "Business",
            description = "",
            address = "",
            location = null,
            currency = Currency("USD"),
            timeZone = TimeZone.UTC,
            socials = emptyMap(),
            schedule = WorkingSchedule(emptyMap(), emptyList()),
            permissions = BusinessPermissions(
                permissions,
                permissions,
                permissions,
                permissions,
                permissions,
            ),
        )
    }

    @Test
    fun `cached business keeps its saved work hours flag`() = runUnitTest {
        given()
        val business = business().copy(isScheduleSet = true)

        whenn()
        val restored = BusinessLocal(
            business.toLocal(),
            emptyList(),
            emptyList(),
            emptyList(),
            emptyList(),
        ).toDomain()

        then()
        assertEquals(true, restored.isScheduleSet)
    }

    @Test
    fun `maps the saved work hours flag of the backend to the domain`() = runUnitTest {
        given()
        val remote = remoteBusiness(scheduleSet = true)

        whenn()
        val business = remote.toDomain()

        then()
        assertEquals(true, business.isScheduleSet)
    }

    private fun remoteBusiness(scheduleSet: Boolean): BusinessRemote {
        val business = business()
        val permission = ResourcePermissionRemote()
        return BusinessRemote(
            id = business.id,
            name = business.name,
            description = business.description,
            address = business.address,
            timeZone = business.timeZone,
            location = null,
            currencyCode = business.currency.code(),
            socials = emptyList(),
            schedule = business.schedule.toRemote(),
            permissions = BusinessPermissionsRemote(
                permission,
                permission,
                permission,
                permission,
                permission,
            ),
            ownerId = Uuid.NIL,
            employeeId = null,
            clientId = null,
            scheduleSet = scheduleSet,
        )
    }
}
