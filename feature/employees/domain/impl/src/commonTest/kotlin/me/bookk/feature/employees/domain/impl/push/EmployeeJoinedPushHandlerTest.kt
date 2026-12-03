package me.bookk.feature.employees.domain.impl.push

import library.notifications.api.PushTarget
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class EmployeeJoinedPushHandlerTest {

    private class Fixture {
        val sut = EmployeeJoinedPushHandler()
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
        assertEquals(setOf("employee.invitation_redeemed"), types)
    }

    @Test
    fun `opens employee who joined`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf(
                "employeeId" to entityId.toString(),
                "businessId" to businessId.toString(),
            ),
        )

        then()
        assertEquals(PushTarget.Employee(businessId = businessId, employeeId = entityId), target)
    }

    @Test
    fun `opens nothing without employee id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(mapOf("businessId" to businessId.toString()))

        then()
        assertNull(target)
    }

    @Test
    fun `opens nothing with malformed employee id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf(
                "employeeId" to "not-a-uuid",
                "businessId" to businessId.toString(),
            ),
        )

        then()
        assertNull(target)
    }

    @Test
    fun `opens nothing without business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(mapOf("employeeId" to entityId.toString()))

        then()
        assertNull(target)
    }
}
