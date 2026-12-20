package me.bookk.feature.appointments.domain.impl

import library.notifications.api.LocalNotificationManager
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import kotlin.uuid.Uuid

internal class ApproveAppointmentRequestImpl(
    private val dataSource: AppointmentRequestDataSource,
    private val appointmentDataSource: AppointmentDataSource,
    private val notificationManager: LocalNotificationManager,
) : ApproveAppointmentRequest {

    override suspend fun invoke(requestId: Uuid): Appointment {
        return runSuspendCatching {
            dataSource.createAppointmentFromRequest(requestId).also {
                appointmentDataSource.saveAppointmentInDB(it)
                dataSource.deleteAppointmentRequestsInDb(listOf(requestId))
                notificationManager.cancelRequestNotification(requestId)
            }
        }
            .onBusinessError {
                when (it.errorCode) {
                    AppointmentErrorCodes.REQUEST_ALREADY_APPROVED,
                    AppointmentErrorCodes.REQUEST_ALREADY_DECLINED,
                    -> {
                        notificationManager.cancelRequestNotification(requestId)
                    }

                    AppointmentErrorCodes.APPOINTMENT_EXISTS,
                    AppointmentErrorCodes.EMPLOYEE_BUSY,
                    -> {
                        throw ApproveAppointmentRequest.Error.AppointmentExists()
                    }

                    AppointmentErrorCodes.BUSINESS_DATE_NOT_ALLOWED -> {
                        throw ApproveAppointmentRequest.Error.DateNotAllowed()
                    }

                    AppointmentErrorCodes.BUSINESS_TIME_NOT_ALLOWED -> {
                        throw ApproveAppointmentRequest.Error.TimeNotAllowed(it.workHours())
                    }

                    AppointmentErrorCodes.DATE_IN_PAST -> {
                        throw ApproveAppointmentRequest.Error.DateInPast()
                    }

                    AppointmentErrorCodes.EMPLOYEE_DATE_NOT_ALLOWED -> {
                        throw ApproveAppointmentRequest.Error.EmployeeDateNotAllowed()
                    }

                    AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED -> {
                        throw ApproveAppointmentRequest.Error.EmployeeTimeNotAllowed(it.workHours())
                    }

                    AppointmentErrorCodes.BUSINESS_EMPLOYEE_SUSPENDED -> {
                        throw ApproveAppointmentRequest.Error.EmployeeSuspended()
                    }

                    AppointmentErrorCodes.BUSINESS_EMPLOYEE_NOT_EXISTS -> {
                        throw ApproveAppointmentRequest.Error.EmployeeNotFound()
                    }
                }
            }
            .getOrThrow()
    }
}
