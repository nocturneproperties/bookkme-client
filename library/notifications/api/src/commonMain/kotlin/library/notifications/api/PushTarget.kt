package library.notifications.api

import kotlin.uuid.Uuid

sealed interface PushTarget {

    data class AppointmentRequests(
        val businessId: Uuid,
    ) : PushTarget

    data class Appointment(
        val businessId: Uuid,
        val appointmentId: Uuid,
    ) : PushTarget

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
