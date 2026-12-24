package me.bookk.feature.appointments.domain.impl

import library.notifications.api.LocalNotificationManager
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.appointments.domain.api.UpdateAppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import kotlin.uuid.Uuid

internal class UpdateAppointmentRequestImpl(
    private val dataSource: AppointmentRequestDataSource,
    private val requestCache: AppointmentRequestCache,
    private val notificationManager: LocalNotificationManager,
) : UpdateAppointmentRequest {

    override suspend fun invoke(request: AppointmentRequest): AppointmentRequest {
        val updated = update(request)
        requestCache.save(listOf(updated))
        return updated
    }

    private suspend fun update(request: AppointmentRequest): AppointmentRequest {
        return runSuspendCatching { dataSource.updateAppointmentRequest(request) }
            .onFailure {
                if (it is Error.NotFound) throw UpdateAppointmentRequest.Error.RequestNotFound()
            }
            .onBusinessError {
                when (it.errorCode) {
                    AppointmentErrorCodes.DATE_IN_PAST -> {
                        throw UpdateAppointmentRequest.Error.DateInPast()
                    }

                    AppointmentErrorCodes.SERVICE_SELECTION_INVALID -> {
                        throw UpdateAppointmentRequest.Error.InvalidServiceSelection()
                    }

                    AppointmentErrorCodes.BUSINESS_QUOTE_SERVICE_NOT_FOUND -> {
                        throw UpdateAppointmentRequest.Error.ServiceNotFound()
                    }

                    AppointmentErrorCodes.BUSINESS_EMPLOYEE_NOT_EXISTS -> {
                        throw UpdateAppointmentRequest.Error.EmployeeNotFound()
                    }

                    AppointmentErrorCodes.BUSINESS_EMPLOYEE_SUSPENDED -> {
                        throw UpdateAppointmentRequest.Error.EmployeeSuspended()
                    }

                    AppointmentErrorCodes.EMPLOYEE_LEAVING -> {
                        throw UpdateAppointmentRequest.Error.EmployeeLeaving()
                    }

                    AppointmentErrorCodes.TRANSACTION_CONFLICT -> {
                        throw UpdateAppointmentRequest.Error.ConcurrentModification()
                    }

                    AppointmentErrorCodes.BUSINESS_DATE_NOT_ALLOWED -> {
                        throw UpdateAppointmentRequest.Error.DateIsNotAllowed()
                    }

                    AppointmentErrorCodes.BUSINESS_TIME_NOT_ALLOWED -> {
                        throw UpdateAppointmentRequest.Error.TimeIsNotAllowed(it.workHours())
                    }

                    AppointmentErrorCodes.EMPLOYEE_DATE_NOT_ALLOWED -> {
                        throw UpdateAppointmentRequest.Error.EmployeeDateIsNotAllowed()
                    }

                    AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED -> {
                        throw UpdateAppointmentRequest.Error.EmployeeTimeIsNotAllowed(
                            it.workHours(),
                        )
                    }

                    AppointmentErrorCodes.APPOINTMENT_EXISTS,
                    AppointmentErrorCodes.EMPLOYEE_BUSY,
                    -> {
                        throw UpdateAppointmentRequest.Error.AppointmentOverlap()
                    }

                    AppointmentErrorCodes.REQUEST_ALREADY_APPROVED -> {
                        forgetRequest(request.id)
                        throw UpdateAppointmentRequest.Error.AlreadyApproved()
                    }

                    AppointmentErrorCodes.REQUEST_ALREADY_DECLINED -> {
                        forgetRequest(request.id)
                        throw UpdateAppointmentRequest.Error.AlreadyDeclined()
                    }
                }
            }
            .getOrThrow()
    }

    private suspend fun forgetRequest(requestId: Uuid) {
        dataSource.deleteAppointmentRequestsInDb(listOf(requestId))
        notificationManager.cancelRequestNotification(requestId)
    }
}
