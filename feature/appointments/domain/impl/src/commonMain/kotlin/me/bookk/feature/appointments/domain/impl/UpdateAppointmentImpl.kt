package me.bookk.feature.appointments.domain.impl

import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.appointments.domain.api.UpdateAppointment
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource

internal class UpdateAppointmentImpl(
    private val appointmentDataSource: AppointmentDataSource,
) : UpdateAppointment {

    override suspend fun invoke(appointment: Appointment): Appointment {
        return runCatching {
            val result = appointmentDataSource.updateAppointment(appointment)
            appointmentDataSource.saveAppointmentInDB(result)
            result
        }
            .onBusinessError {
                when (it.errorCode) {
                    AppointmentErrorCodes.DATE_IN_PAST -> {
                        throw UpdateAppointment.Error.DateInPast()
                    }

                    AppointmentErrorCodes.SERVICE_SELECTION_INVALID -> {
                        throw UpdateAppointment.Error.InvalidServiceSelection()
                    }

                    AppointmentErrorCodes.BUSINESS_QUOTE_SERVICE_NOT_FOUND -> {
                        throw UpdateAppointment.Error.ServiceNotFound()
                    }

                    AppointmentErrorCodes.BUSINESS_EMPLOYEE_NOT_EXISTS -> {
                        throw UpdateAppointment.Error.EmployeeNotFound()
                    }

                    AppointmentErrorCodes.TRANSACTION_CONFLICT -> {
                        throw UpdateAppointment.Error.ConcurrentModification()
                    }

                    AppointmentErrorCodes.APPOINTMENT_EDIT_WINDOW_CLOSED -> {
                        throw UpdateAppointment.Error.EditWindowClosed()
                    }

                    AppointmentErrorCodes.BUSINESS_DATE_NOT_ALLOWED -> {
                        throw UpdateAppointment.Error.DateIsNotAllowed()
                    }

                    AppointmentErrorCodes.BUSINESS_TIME_NOT_ALLOWED -> {
                        throw UpdateAppointment.Error.TimeIsNotAllowed(it.workHours())
                    }

                    AppointmentErrorCodes.EMPLOYEE_DATE_NOT_ALLOWED -> {
                        throw UpdateAppointment.Error.EmployeeDateIsNotAllowed()
                    }

                    AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED -> {
                        throw UpdateAppointment.Error.EmployeeTimeIsNotAllowed(it.workHours())
                    }

                    AppointmentErrorCodes.APPOINTMENT_EXISTS,
                    AppointmentErrorCodes.EMPLOYEE_BUSY,
                    -> {
                        throw UpdateAppointment.Error.AppointmentOverlap()
                    }

                    AppointmentErrorCodes.APPOINTMENT_ALREADY_CANCELED,
                    AppointmentErrorCodes.APPOINTMENT_ALREADY_COMPLETED,
                    AppointmentErrorCodes.APPOINTMENT_MARKED_NO_SHOW,
                    -> {
                        throw UpdateAppointment.Error.AppointmentNotScheduled()
                    }

                    AppointmentErrorCodes.BUSINESS_EMPLOYEE_SUSPENDED -> {
                        throw UpdateAppointment.Error.EmployeeSuspended()
                    }
                }
            }
            .getOrThrow()
    }
}
