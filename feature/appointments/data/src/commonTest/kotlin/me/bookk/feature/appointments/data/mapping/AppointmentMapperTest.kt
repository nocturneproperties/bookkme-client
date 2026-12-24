package me.bookk.feature.appointments.data.mapping

import kotlinx.datetime.LocalDateTime
import library.money.api.Money
import me.bookk.core.data.dataSerializer
import me.bookk.core.domain.entity.BookingReference
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.relation.AppointmentLocal
import me.bookk.database.relation.AppointmentRequestLocal
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestStatusRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestUpdateRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentStatusRemote
import me.bookk.feature.appointments.data.remote.model.ClientSnapshotRemote
import me.bookk.feature.appointments.data.remote.model.EmployeeSnapshotRemote
import me.bookk.feature.appointments.data.remote.model.RequestedServiceRemote
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentCompletedBy
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.PriceAdjustment
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AppointmentMapperTest {

    private fun service(name: String) = ServiceSnapshot(
        id = Uuid.random(),
        name = name,
        groupId = Uuid.random(),
        groupName = "Hair",
        price = Money(50.0, Money.SupportedCurrency.USD),
        duration = 30.minutes,
    )

    private fun appointment(services: List<ServiceSnapshot>) = Appointment.stub(
        date = LocalDateTime(2026, 10, 3, 10, 0),
    ).copy(services = services)

    private fun Appointment.toLocal() = AppointmentLocal(
        entity = toEntity(),
        services = toServiceEntities(),
        adjustmentServices = toAdjustmentServiceEntities(),
    )

    private fun AppointmentRequest.toLocal() = AppointmentRequestLocal(
        entity = toRequestEntity(),
        services = toRequestServiceEntities(),
    )

    @Test
    fun `cached appointment preserves the linked client user`() = runUnitTest {
        given()
        val original = appointment(emptyList())
        val linked = original.copy(
            client = original.client.copy(
                userId = Uuid.parse("00000000-0000-0000-0000-000000000001"),
            ),
        )

        whenn()
        val restored = linked.toLocal().toDomain()

        then()
        assertEquals(linked.client.userId, restored.client.userId)
    }

    @Test
    fun `update request groups repeated service snapshots into counts in booking order`() =
        runUnitTest {
            given()
            val haircut = service("Haircut")
            val beard = service("Beard")
            val appointment = appointment(listOf(haircut, beard, haircut))

            whenn()
            val update = appointment.toUpdateRemote()

            then()
            assertEquals(
                listOf(RequestedServiceRemote(haircut.id, 2), RequestedServiceRemote(beard.id, 1)),
                update.services,
            )
        }

    @Test
    fun `update request carries the appointment id, assigned employee, note and date`() =
        runUnitTest {
            given()
            val appointment = appointment(listOf(service("Haircut"))).copy(note = "Window seat")

            whenn()
            val update = appointment.toUpdateRemote()

            then()
            assertEquals(appointment.id, update.id)
            assertEquals(appointment.employee.id, update.employeeId)
            assertEquals("Window seat", update.note)
            assertEquals(appointment.toRemote().date, update.date)
        }

    @Test
    fun `stored appointment keeps completer and price adjustment with its additional services`() =
        runUnitTest {
            given()
            val extra = service("Polish")
            val appointment = appointment(listOf(service("Haircut"))).copy(
                status = AppointmentStatus.COMPLETED,
                completedBy = AppointmentCompletedBy.USER,
                priceAdjustment = PriceAdjustment(
                    additionalServices = listOf(extra, extra),
                    price = Money(120.0, Money.SupportedCurrency.USD),
                    reason = "Extra polish",
                ),
            )

            whenn()
            val restored = appointment.toLocal().toDomain()

            then()
            assertEquals(appointment, restored)
        }

    @Test
    fun `stored appointment without adjustment restores no adjustment and no completer`() =
        runUnitTest {
            given()
            val appointment = appointment(listOf(service("Haircut")))

            whenn()
            val restored = appointment.toLocal().toDomain()

            then()
            assertNull(restored.priceAdjustment)
            assertNull(restored.completedBy)
        }

    @Test
    fun `stored appointment keeps the client's note`() = runUnitTest {
        given()
        val appointment = appointment(listOf(service("Haircut"))).copy(
            clientNote = "Short nails, please.",
        )

        whenn()
        val restored = appointment.toLocal().toDomain()

        then()
        assertEquals("Short nails, please.", restored.clientNote)
    }

    @Test
    fun `fetched appointment carries the client's note`() = runUnitTest {
        given()
        val remote = appointment(listOf(service("Haircut"))).toRemote().copy(
            clientNote = "Short nails, please.",
        )

        whenn()
        val appointment = remote.toDomain()

        then()
        assertEquals("Short nails, please.", appointment.clientNote)
    }

    @Test
    fun `stored appointment keeps its business name`() = runUnitTest {
        given()
        val appointment = appointment(
            listOf(service("Haircut")),
        ).copy(businessName = "Studio Lumen")

        whenn()
        val restored = appointment.toLocal().toDomain()

        then()
        assertEquals("Studio Lumen", restored.businessName)
    }

    @Test
    fun `fetched appointment carries its business name`() = runUnitTest {
        given()
        val remote = appointment(listOf(service("Haircut"))).toRemote().copy(
            businessName = "Studio Lumen",
        )

        whenn()
        val appointment = remote.toDomain()

        then()
        assertEquals("Studio Lumen", appointment.businessName)
    }

    @Test
    fun `stored request keeps its business name`() = runUnitTest {
        given()
        val request = AppointmentRequest.stub().copy(businessName = "Nail Room")

        whenn()
        val restored = AppointmentRequestLocal(
            entity = request.toRequestEntity(),
            services = request.toRequestServiceEntities(),
        ).toDomain()

        then()
        assertEquals("Nail Room", restored.businessName)
    }

    @Test
    fun `stored no-show appointment restores its status`() = runUnitTest {
        given()
        val appointment = appointment(
            listOf(service("Haircut")),
        ).copy(status = AppointmentStatus.NO_SHOW)

        whenn()
        val restored = appointment.toLocal().toDomain()

        then()
        assertEquals(AppointmentStatus.NO_SHOW, restored.status)
    }

    @Test
    fun `decodes appended unresolved wire status into the domain status`() = runUnitTest {
        given()
        val payload = byteArrayOf(4)

        whenn()
        val status = dataSerializer.decodeFromByteArray(
            AppointmentStatusRemote.serializer(),
            payload,
        ).toDomain()

        then()
        assertEquals(AppointmentStatus.UNRESOLVED, status)
    }

    @Test
    fun `maps unresolved appointment to the appended remote status`() = runUnitTest {
        given()
        val appointment = appointment(listOf(service("Haircut"))).copy(
            status = AppointmentStatus.UNRESOLVED,
        )

        whenn()
        val remote = appointment.toRemote()

        then()
        assertEquals(AppointmentStatusRemote.UNRESOLVED, remote.status)
    }

    @Test
    fun `stored unresolved appointment restores its status`() = runUnitTest {
        given()
        val appointment = appointment(listOf(service("Haircut"))).copy(
            status = AppointmentStatus.UNRESOLVED,
        )

        whenn()
        val local = appointment.toLocal()
        val restored = local.toDomain()

        then()
        assertEquals("UNRESOLVED", local.entity.status)
        assertEquals(appointment, restored)
    }

    @Test
    fun `stored appointment keeps every booked count of a repeated service`() = runUnitTest {
        given()
        val haircut = service("Haircut")
        val beard = service("Beard")
        val appointment = appointment(listOf(haircut, beard, haircut))

        whenn()
        val restored = appointment.toLocal().toDomain()

        then()
        assertEquals(
            mapOf(haircut.id to 2, beard.id to 1),
            restored.services.groupingBy {
                it.id
            }.eachCount(),
        )
    }

    @Test
    fun `stored repeated service is written as one row with its count`() = runUnitTest {
        given()
        val haircut = service("Haircut")
        val appointment = appointment(listOf(haircut, haircut))

        whenn()
        val rows = appointment.toServiceEntities()

        then()
        assertEquals(listOf(haircut.id to 2), rows.map { it.id to it.count })
    }

    @Test
    fun `stored appointment keeps the group name of its services`() = runUnitTest {
        given()
        val appointment = appointment(listOf(service("Haircut").copy(groupName = "Hair")))

        whenn()
        val restored = appointment.toLocal().toDomain()

        then()
        assertEquals(listOf("Hair"), restored.services.map { it.groupName })
    }

    @Test
    fun `stored request keeps the group name of its services`() = runUnitTest {
        given()
        val request = AppointmentRequest.stub().copy(
            services = listOf(service("Manicure").copy(groupName = "Nails")),
        )

        whenn()
        val restored = AppointmentRequestLocal(
            entity = request.toRequestEntity(),
            services = request.toRequestServiceEntities(),
        ).toDomain()

        then()
        assertEquals(listOf("Nails"), restored.services.map { it.groupName })
    }

    @Test
    fun `stored request keeps every requested count of a repeated service`() = runUnitTest {
        given()
        val haircut = service("Haircut")
        val beard = service("Beard")
        val request = AppointmentRequest.stub().copy(services = listOf(haircut, beard, haircut))

        whenn()
        val restored = request.toLocal().toDomain()

        then()
        assertEquals(
            mapOf(haircut.id to 2, beard.id to 1),
            restored.services.groupingBy { it.id }.eachCount(),
        )
    }

    @Test
    fun `stored repeated requested service is written as one row with its count`() = runUnitTest {
        given()
        val haircut = service("Haircut")
        val request = AppointmentRequest.stub().copy(services = listOf(haircut, haircut))

        whenn()
        val rows = request.toRequestServiceEntities()

        then()
        assertEquals(listOf(haircut.id to 2), rows.map { it.id to it.count })
    }

    @Test
    fun `request update carries only the request id, date, employee and service counts`() =
        runUnitTest {
            given()
            val haircut = service("Haircut")
            val beard = service("Beard")
            val request = AppointmentRequest.stub(date = Instant.parse("2026-12-24T09:30:00Z"))
                .copy(services = listOf(haircut, beard, haircut))

            whenn()
            val update = request.toUpdateRemote()

            then()
            assertEquals(
                AppointmentRequestUpdateRemote(
                    id = request.id,
                    date = Instant.parse("2026-12-24T09:30:00Z"),
                    employeeId = request.employee.id,
                    services = listOf(
                        RequestedServiceRemote(haircut.id, 2),
                        RequestedServiceRemote(beard.id, 1),
                    ),
                ),
                update,
            )
        }

    @Test
    fun `fetched appointment carries the group name of its services`() = runUnitTest {
        given()
        val remote = appointment(listOf(service("Haircut").copy(groupName = "Hair"))).toRemote()

        whenn()
        val appointment = remote.toDomain()

        then()
        assertEquals(listOf("Hair"), appointment.services.map { it.groupName })
    }

    @Test
    fun `fetched appointment carries its booking reference`() = runUnitTest {
        given()
        val remote = appointment(listOf(service("Haircut"))).toRemote().copy(reference = 4829137)

        whenn()
        val appointment = remote.toDomain()

        then()
        assertEquals(BookingReference(4829137), appointment.reference)
    }

    @Test
    fun `fetched appointment without a reference has none`() = runUnitTest {
        given()
        val remote = appointment(listOf(service("Haircut"))).toRemote().copy(reference = 0)

        whenn()
        val appointment = remote.toDomain()

        then()
        assertNull(appointment.reference)
    }

    @Test
    fun `stored appointment keeps its booking reference`() = runUnitTest {
        given()
        val appointment = appointment(listOf(service("Haircut"))).copy(
            reference = BookingReference(4829137),
        )

        whenn()
        val restored = appointment.toLocal().toDomain()

        then()
        assertEquals(BookingReference(4829137), restored.reference)
    }

    @Test
    fun `fetched request carries its booking reference`() = runUnitTest {
        given()
        val remote = requestRemote(reference = 4829137)

        whenn()
        val request = remote.toDomain()

        then()
        assertEquals(BookingReference(4829137), request.reference)
    }

    @Test
    fun `fetched request carries the appointments blocking it`() = runUnitTest {
        given()
        val appointment = Appointment.stub()
        val remote = requestRemote(reference = 0).copy(conflicts = listOf(appointment.toRemote()))

        whenn()
        val request = remote.toDomain()

        then()
        assertEquals(listOf(appointment.id), request.conflicts.map { it.id })
    }

    @Test
    fun `fetched request without a reference has none`() = runUnitTest {
        given()
        val remote = requestRemote(reference = 0)

        whenn()
        val request = remote.toDomain()

        then()
        assertNull(request.reference)
    }

    @Test
    fun `stored request keeps its booking reference`() = runUnitTest {
        given()
        val request = AppointmentRequest.stub().copy(reference = BookingReference(4829137))

        whenn()
        val restored = AppointmentRequestLocal(
            entity = request.toRequestEntity(),
            services = request.toRequestServiceEntities(),
        ).toDomain()

        then()
        assertEquals(BookingReference(4829137), restored.reference)
    }

    private fun requestRemote(reference: Int) = AppointmentRequestRemote(
        id = Uuid.random(),
        initiatorUserId = Uuid.random(),
        businessId = Uuid.random(),
        employee = EmployeeSnapshotRemote(
            id = Uuid.random(),
            userId = Uuid.random(),
            fullName = "Olena",
        ),
        client = ClientSnapshotRemote(
            id = Uuid.random(),
            fullName = "Anna",
            phone = null,
            email = null,
            userId = null,
        ),
        services = emptyList(),
        status = AppointmentRequestStatusRemote.PENDING,
        date = Instant.fromEpochMilliseconds(0),
        note = "",
        declineReason = "",
        reference = reference,
    )
}
