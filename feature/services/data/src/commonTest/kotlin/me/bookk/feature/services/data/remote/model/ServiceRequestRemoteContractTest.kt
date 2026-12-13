package me.bookk.feature.services.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import library.money.api.Money
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ServiceRequestRemoteContractTest {

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map { i ->
            val number = getElementAnnotations(i).filterIsInstance<ProtoNumber>().single().number
            getElementName(i) to number
        }
    }

    private fun stubService(): Service {
        val businessId = Uuid.random()
        return Service(
            id = Uuid.random(),
            businessId = businessId,
            group = ServiceGroup(
                id = Uuid.random(),
                businessId = businessId,
                name = "Hair",
                createdAt = Instant.fromEpochMilliseconds(0),
            ),
            name = "Haircut",
            duration = 30.minutes,
            price = Money(1000L, Money.SupportedCurrency.USD),
            isAvailable = true,
            createdAt = Instant.fromEpochMilliseconds(0),
        )
    }

    private fun roundTrip(request: ServiceRequestRemote): ServiceRequestRemote {
        val bytes = dataSerializer.encodeToByteArray(ServiceRequestRemote.serializer(), request)
        return dataSerializer.decodeFromByteArray(ServiceRequestRemote.serializer(), bytes)
    }

    @Test
    fun `ServiceRequest field order matches the backend schema`() = runUnitTest {
        given()
        val descriptor = ServiceRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "id" to 1,
                "businessId" to 2,
                "group" to 3,
                "name" to 4,
                "duration" to 5,
                "price" to 6,
                "isAvailable" to 7,
                "createdAt" to 8,
                "employees" to 9,
            ),
            fields,
        )
    }

    @Test
    fun `ServiceEmployees field order matches the backend schema`() = runUnitTest {
        given()
        val descriptor = ServiceEmployeesRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("ids" to 1), fields)
    }

    @Test
    fun `sends the employee ids`() = runUnitTest {
        given()
        val ids = setOf(Uuid.random(), Uuid.random())
        val request = ServiceRequestRemote.fromDomain(stubService(), ids)

        whenn()
        val decoded = roundTrip(request)

        then()
        assertEquals(ids.toList(), decoded.employees?.ids)
    }

    @Test
    fun `sends an empty employee list so the service is taken from everyone`() = runUnitTest {
        given()
        val request = ServiceRequestRemote.fromDomain(stubService(), emptySet())

        whenn()
        val decoded = roundTrip(request)

        then()
        assertEquals(emptyList(), decoded.employees?.ids)
    }

    @Test
    fun `sends no employee list to keep who provides the service`() = runUnitTest {
        given()
        val request = ServiceRequestRemote.fromDomain(stubService(), null)

        whenn()
        val decoded = roundTrip(request)

        then()
        assertNull(decoded.employees)
    }
}
