package me.bookk.feature.appointments.domain.impl

import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import library.notifications.api.LocalNotificationManager
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import me.bookk.feature.appointments.domain.datasource.BookingConflictDataSource
import kotlin.time.Duration
import kotlin.uuid.Uuid

internal class ApproveAppointmentRequestImpl(
    private val dataSource: AppointmentRequestDataSource,
    private val requestCache: AppointmentRequestCache,
    private val appointmentDataSource: AppointmentDataSource,
    private val conflictDataSource: BookingConflictDataSource,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val notificationManager: LocalNotificationManager,
) : ApproveAppointmentRequest {

    override suspend fun invoke(requestId: Uuid): Appointment {
        return runSuspendCatching {
            dataSource.createAppointmentFromRequest(requestId).also {
                appointmentDataSource.saveAppointmentInDB(it)
                forgetRequest(requestId)
                blockRequestsAt(it)
            }
        }
            .onBusinessError {
                when (it.errorCode) {
                    AppointmentErrorCodes.REQUEST_ALREADY_APPROVED -> {
                        forgetRequest(requestId)
                        throw ApproveAppointmentRequest.Error.AlreadyApproved()
                    }

                    AppointmentErrorCodes.REQUEST_ALREADY_DECLINED -> {
                        forgetRequest(requestId)
                        throw ApproveAppointmentRequest.Error.AlreadyDeclined()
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

                    AppointmentErrorCodes.EMPLOYEE_LEAVING -> {
                        throw ApproveAppointmentRequest.Error.EmployeeLeaving()
                    }
                }
            }
            .getOrThrow()
    }

    private suspend fun forgetRequest(requestId: Uuid) {
        dataSource.deleteAppointmentRequestsInDb(listOf(requestId))
        notificationManager.cancelRequestNotification(requestId)
    }

    private suspend fun blockRequestsAt(appointment: Appointment) {
        val settings = getAppointmentSettings.flow(appointment.businessId).first()
        val breakTime = settings?.breakTime ?: Duration.ZERO
        val timeZone = TimeZone.currentSystemDefault()
        val blocked = requestCache
            .observe(appointment.businessId)
            .first()
            .filter { it.isBlockedBy(appointment, breakTime, timeZone) }
        conflictDataSource.replaceConflictsInDb(
            blocked.map { it.copy(conflicts = it.conflicts + appointment) },
        )
    }
}
