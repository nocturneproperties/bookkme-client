package me.bookk.feature.appointments.domain.api

import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.business.domain.api.entity.WorkHour
import kotlin.uuid.Uuid

interface ApproveAppointmentRequest {
    suspend operator fun invoke(requestId: Uuid): Appointment

    sealed interface Error {
        class AppointmentExists :
            Throwable(),
            Error
        class DateNotAllowed :
            Throwable(),
            Error
        class TimeNotAllowed(
            val workingHours: List<WorkHour> = emptyList(),
        ) : Throwable(),
            Error
        class DateInPast :
            Throwable(),
            Error
        class EmployeeDateNotAllowed :
            Throwable(),
            Error
        class EmployeeTimeNotAllowed(
            val workingHours: List<WorkHour> = emptyList(),
        ) : Throwable(),
            Error
        class EmployeeSuspended :
            Throwable(),
            Error
        class EmployeeNotFound :
            Throwable(),
            Error
        class EmployeeLeaving :
            Throwable(),
            Error
        class AlreadyApproved :
            Throwable(),
            Error
        class AlreadyDeclined :
            Throwable(),
            Error
    }
}
