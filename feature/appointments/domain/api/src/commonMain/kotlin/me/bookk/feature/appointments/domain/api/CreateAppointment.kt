package me.bookk.feature.appointments.domain.api

import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentDraft
import me.bookk.feature.business.domain.api.entity.WorkHour

interface CreateAppointment {
    suspend operator fun invoke(draft: AppointmentDraft): Appointment

    sealed interface Error {
        class PriceChanged :
            Exception(),
            Error
        class DurationChanged :
            Exception(),
            Error
        class ServicesChanged :
            Exception(),
            Error
        class ServiceNotFound :
            Exception(),
            Error
        class EmptyServices :
            Exception(),
            Error
        class DateInPast :
            Exception(),
            Error
        class OfferAlreadyUsed :
            Exception(),
            Error
        class EmployeeNotFound :
            Exception(),
            Error
        class ClientNotFound :
            Exception(),
            Error
        class EmployeeSuspended :
            Exception(),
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
        class NotAnEmployee :
            Throwable(),
            Error
    }
}
