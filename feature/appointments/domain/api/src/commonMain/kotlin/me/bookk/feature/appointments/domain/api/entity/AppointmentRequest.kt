package me.bookk.feature.appointments.domain.api.entity

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import me.bookk.core.domain.entity.BookingReference
import kotlin.time.Duration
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
    val conflicts: List<Appointment> = emptyList(),
) {

    val total: String by lazy(LazyThreadSafetyMode.NONE) {
        services.map { it.price }.reduce { acc, money -> acc + money }.toString()
    }

    fun blocker(breakTime: Duration?, timeZone: TimeZone): BookingBlocker? {
        val blockers = conflicts
            .mapNotNull { blockerOf(it, breakTime, timeZone) }
            .sortedBy { it.appointment.date }
        return blockers.firstOrNull { it.reason == BookingBlocker.Reason.TIME_TAKEN }
            ?: blockers.firstOrNull()
    }

    fun isBlockedBy(appointment: Appointment, breakTime: Duration, timeZone: TimeZone): Boolean {
        return blockerOf(appointment, breakTime, timeZone) != null
    }

    private fun blockerOf(
        appointment: Appointment,
        breakTime: Duration?,
        timeZone: TimeZone,
    ): BookingBlocker? {
        if (!competesWith(appointment)) return null

        val start = appointment.date.toInstant(timeZone)
        val end = start + appointment.services.totalDuration()
        val gap = maxOf(date - end, start - (date + services.totalDuration()))
        val reason = when {
            gap < Duration.ZERO -> BookingBlocker.Reason.TIME_TAKEN
            breakTime != null && gap >= breakTime -> return null
            start < date -> BookingBlocker.Reason.TOO_CLOSE_AFTER
            else -> BookingBlocker.Reason.TOO_CLOSE_BEFORE
        }
        return BookingBlocker(appointment, reason, breakTime)
    }

    private fun competesWith(appointment: Appointment): Boolean {
        return appointment.status == AppointmentStatus.SCHEDULED &&
            appointment.employee.id == employee.id
    }

    private fun List<ServiceSnapshot>.totalDuration(): Duration {
        return fold(Duration.ZERO) { total, service -> total + service.duration }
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
