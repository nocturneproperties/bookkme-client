package me.bookk.feature.appointments.domain.api.entity

import me.bookk.core.domain.entity.BookingReference
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class AppointmentRequest(
    val id: Uuid,
    val userId: Uuid,
    val businessId: Uuid,
    val employee: EmployeeSnapshot,
    val client: ClientSnapshot,
    val services: List<ServiceSnapshot>,
    val status: AppointmentRequestStatus,
    val date: Instant,
    val note: String,
    val declineReason: String,
    val businessName: String = "",
    val reference: BookingReference? = null,
) {

    val total: String by lazy(LazyThreadSafetyMode.NONE) {
        services.map { it.price }.reduce { acc, money -> acc + money }.toString()
    }

    companion object {
        fun stub(
            id: Uuid = Uuid.random(),
            userId: Uuid = Uuid.random(),
            businessId: Uuid = Uuid.random(),
            date: Instant = Instant.fromEpochMilliseconds(0),
        ) = AppointmentRequest(
            id = id,
            userId = userId,
            businessId = businessId,
            employee = EmployeeSnapshot.stub(),
            client = ClientSnapshot.stub(),
            services = listOf(ServiceSnapshot.stub()),
            status = AppointmentRequestStatus.PENDING,
            date = date,
            note = "Note",
            declineReason = "",
        )
    }
}
