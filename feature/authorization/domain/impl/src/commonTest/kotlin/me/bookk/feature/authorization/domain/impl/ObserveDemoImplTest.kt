package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.TimeZone
import library.money.api.Currency
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.Demo
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.authorization.domain.entity.UserProfile
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ObserveDemoImplTest {

    private class Fixture(
        businesses: List<Business>,
        isEnded: Boolean = false,
        profile: UserProfile? = UserProfile(userId, "Anna", "Nowak", "anna@example.com"),
    ) {
        val observeUserBusinessesChanges = mock<ObserveUserBusinessesChanges> {
            every { invoke() } returns flowOf(businesses)
        }
        val userProfileCRUD = mock<UserProfileCRUD> {
            every { observe() } returns flowOf(profile)
        }
        val authorizationDataSource = mock<AuthorizationDataSource> {
            every { isDemoEndedFlow() } returns flowOf(isEnded)
        }
        val sut = ObserveDemoImpl(
            observeUserBusinessesChanges,
            userProfileCRUD,
            authorizationDataSource,
        )
    }

    @Test
    fun `a demo ends when the server says and can be kept for 7 more days`() = runUnitTest {
        given()
        val fixture = Fixture(listOf(business()))

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(
            Demo(
                endsAt = Instant.parse("2026-12-31T10:00:00Z"),
                erasedAt = Instant.parse("2027-01-07T10:00:00Z"),
                hasEnded = false,
            ),
            result,
        )
    }

    @Test
    fun `the demo has ended once the server said so`() = runUnitTest {
        given()
        val fixture = Fixture(listOf(business()), isEnded = true)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(true, result?.hasEnded)
    }

    @Test
    fun `finds the demo next to a business the user only works in`() = runUnitTest {
        given()
        val workplace = business(ownerId = Uuid.random(), demoDetails = null)
        val fixture = Fixture(listOf(workplace, business()))

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(Instant.parse("2026-12-31T10:00:00Z"), result?.endsAt)
    }

    @Test
    fun `an employee of a demo business is not on a demo`() = runUnitTest {
        given()
        val fixture = Fixture(listOf(business(ownerId = Uuid.random())))

        whenn()
        val result = fixture.sut().first()

        then()
        assertNull(result)
    }

    @Test
    fun `an owner of a regular business is not on a demo`() = runUnitTest {
        given()
        val fixture = Fixture(listOf(business(demoDetails = null)))

        whenn()
        val result = fixture.sut().first()

        then()
        assertNull(result)
    }

    @Test
    fun `nobody is on a demo while no profile is stored`() = runUnitTest {
        given()
        val fixture = Fixture(listOf(business(ownerId = null)), profile = null)

        whenn()
        val result = fixture.sut().first()

        then()
        assertNull(result)
    }

    private fun business(
        ownerId: Uuid? = userId,
        demoDetails: Business.DemoDetails? = runningDemo,
    ): Business {
        val permission = ResourcePermission()
        return Business(
            id = Uuid.random(),
            name = "Business",
            description = "",
            address = "",
            location = null,
            currency = Currency("USD"),
            timeZone = TimeZone.UTC,
            socials = emptyMap(),
            schedule = WorkingSchedule(),
            permissions = BusinessPermissions(
                permission,
                permission,
                permission,
                permission,
                permission,
            ),
            ownerId = ownerId,
            isDemo = demoDetails != null,
            demoDetails = demoDetails,
        )
    }

    private companion object {
        val userId = Uuid.parse("00000000-0000-0000-0000-000000000001")
        val runningDemo = Business.DemoDetails(
            startedAt = Instant.parse("2026-12-17T10:00:00Z"),
            expiresAt = Instant.parse("2026-12-31T10:00:00Z"),
            kind = DemoBusinessKind.BEAUTY,
        )
    }
}
