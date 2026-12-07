package library.notifications.api

import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

sealed interface PushTarget {

    val consumers: Set<PushTargetConsumer>
        get() {
            return setOf(PushTargetConsumer.DASHBOARD)
        }

    data class AppointmentRequests(
        val businessId: Uuid,
    ) : PushTarget

    data class Appointment(
        val businessId: Uuid,
        val appointmentId: Uuid,
    ) : PushTarget

    data class AppointmentDay(
        val businessId: Uuid,
        val date: LocalDate,
    ) : PushTarget {
        override val consumers: Set<PushTargetConsumer>
            get() {
                return setOf(PushTargetConsumer.DASHBOARD, PushTargetConsumer.SCHEDULE)
            }
    }

    data class Employee(
        val businessId: Uuid,
        val employeeId: Uuid,
    ) : PushTarget

    data class BusinessDataExport(
        val businessId: Uuid,
    ) : PushTarget

    data object PersonalDataExport : PushTarget

    data object AccountDeletion : PushTarget
}
