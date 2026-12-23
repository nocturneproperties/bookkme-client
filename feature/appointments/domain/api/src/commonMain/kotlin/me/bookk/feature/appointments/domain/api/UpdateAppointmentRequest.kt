package me.bookk.feature.appointments.domain.api

import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.business.domain.api.entity.WorkHour

interface UpdateAppointmentRequest {
    suspend operator fun invoke(request: AppointmentRequest): AppointmentRequest

    sealed interface Error {
        class DateInPast :
            Throwable(),
            Error
        class InvalidServiceSelection :
            Throwable(),
            Error
        class ServiceNotFound :
            Throwable(),
            Error
        class EmployeeNotFound :
            Throwable(),
            Error
        class EmployeeSuspended :
            Throwable(),
            Error
        class EmployeeLeaving :
            Throwable(),
            Error
        class ConcurrentModification :
            Throwable(),
            Error
        class DateIsNotAllowed :
            Throwable(),
            Error
        class TimeIsNotAllowed(
            val workingHours: List<WorkHour> = emptyList(),
        ) : Throwable(),
            Error
        class EmployeeDateIsNotAllowed :
            Throwable(),
            Error
        class EmployeeTimeIsNotAllowed(
            val workingHours: List<WorkHour> = emptyList(),
        ) : Throwable(),
            Error
        class AppointmentOverlap :
            Throwable(),
            Error
        class AlreadyApproved :
            Throwable(),
            Error
        class AlreadyDeclined :
            Throwable(),
            Error
        class RequestNotFound :
            Throwable(),
            Error
    }
}
