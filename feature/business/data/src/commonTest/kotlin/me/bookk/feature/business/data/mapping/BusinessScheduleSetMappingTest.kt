package me.bookk.feature.business.data.mapping

import kotlinx.datetime.TimeZone
import library.money.api.Currency
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.relation.BusinessLocal
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.business.data.remote.model.BusinessDemoRemote
import me.bookk.feature.business.data.remote.model.BusinessLogoRemote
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
import kotlin.test.assertNull
import kotlin.time.Instant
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

    @Test
    fun `cached business keeps its demo flag`() = runUnitTest {
        given()
        val business = business().copy(isDemo = true)

        whenn()
        val restored = BusinessLocal(
            business.toLocal(),
            emptyList(),
            emptyList(),
            emptyList(),
            emptyList(),
        ).toDomain()

        then()
        assertEquals(true, restored.isDemo)
    }

    @Test
    fun `maps the demo flag of the backend to the domain`() = runUnitTest {
        given()
        val remote = remoteBusiness(demo = true)

        whenn()
        val business = remote.toDomain()

        then()
        assertEquals(true, business.isDemo)
    }

    @Test
    fun `cached business keeps when its demo runs and what kind it is`() = runUnitTest {
        given()
        val business = business().copy(isDemo = true, demoDetails = demoDetails)

        whenn()
        val restored = BusinessLocal(
            business.toLocal(),
            emptyList(),
            emptyList(),
            emptyList(),
            emptyList(),
        ).toDomain()

        then()
        assertEquals(demoDetails, restored.demoDetails)
    }

    @Test
    fun `cached business without demo details has none`() = runUnitTest {
        given()
        val business = business().copy(isDemo = true)

        whenn()
        val restored = BusinessLocal(
            business.toLocal(),
            emptyList(),
            emptyList(),
            emptyList(),
            emptyList(),
        ).toDomain()

        then()
        assertNull(restored.demoDetails)
    }

    @Test
    fun `maps the demo details of the backend to the domain`() = runUnitTest {
        given()
        val remote = remoteBusiness(
            demo = true,
            demoDetails = BusinessDemoRemote(
                startedAt = demoDetails.startedAt,
                expiresAt = demoDetails.expiresAt,
                kind = BusinessDemoRemote.Kind.EMPTY,
            ),
        )

        whenn()
        val business = remote.toDomain()

        then()
        assertEquals(demoDetails, business.demoDetails)
    }

    @Test
    fun `cached business keeps its logo version`() = runUnitTest {
        given()
        val business = business().copy(logoVersion = "0123456789abcdef")

        whenn()
        val restored = BusinessLocal(
            business.toLocal(),
            emptyList(),
            emptyList(),
            emptyList(),
            emptyList(),
        ).toDomain()

        then()
        assertEquals("0123456789abcdef", restored.logoVersion)
    }

    @Test
    fun `maps the logo version of the backend to the domain`() = runUnitTest {
        given()
        val remote = remoteBusiness(
            logo = BusinessLogoRemote(path = "/api/business/1/logo?version=v1", version = "v1"),
        )

        whenn()
        val business = remote.toDomain()

        then()
        assertEquals("v1", business.logoVersion)
    }

    @Test
    fun `maps a business without a logo to no logo version`() = runUnitTest {
        given()
        val remote = remoteBusiness(logo = null)

        whenn()
        val business = remote.toDomain()

        then()
        assertNull(business.logoVersion)
    }

    @Test
    fun `maps the logo of the backend to its download path`() = runUnitTest {
        given()
        val remote = remoteBusiness(
            logo = BusinessLogoRemote(
                path = "/api/business/00000000-0000-0000-0000-000000000001/logo?version=v1",
                version = "v1",
            ),
        )

        whenn()
        val business = remote.toDomain()

        then()
        assertEquals(
            "/api/business/00000000-0000-0000-0000-000000000001/logo?version=v1",
            business.logoPath,
        )
    }

    @Test
    fun `cached business keeps the download path of its logo`() = runUnitTest {
        given()
        val business = business().copy(logoVersion = "v2")

        whenn()
        val restored = BusinessLocal(
            business.toLocal(),
            emptyList(),
            emptyList(),
            emptyList(),
            emptyList(),
        ).toDomain()

        then()
        assertEquals(
            "/api/business/00000000-0000-0000-0000-000000000001/logo?version=v2",
            restored.logoPath,
        )
    }

    @Test
    fun `maps a business without a logo to no logo path`() = runUnitTest {
        given()
        val remote = remoteBusiness(logo = null)

        whenn()
        val business = remote.toDomain()

        then()
        assertNull(business.logoPath)
    }

    private fun remoteBusiness(
        demo: Boolean = false,
        scheduleSet: Boolean = false,
        logo: BusinessLogoRemote? = null,
        demoDetails: BusinessDemoRemote? = null,
    ): BusinessRemote {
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
            demo = demo,
            scheduleSet = scheduleSet,
            logo = logo,
            demoDetails = demoDetails,
        )
    }

    private companion object {
        val demoDetails = Business.DemoDetails(
            startedAt = Instant.parse("2026-12-17T10:00:00Z"),
            expiresAt = Instant.parse("2026-12-31T10:00:00Z"),
            kind = DemoBusinessKind.EMPTY,
        )
    }
}
