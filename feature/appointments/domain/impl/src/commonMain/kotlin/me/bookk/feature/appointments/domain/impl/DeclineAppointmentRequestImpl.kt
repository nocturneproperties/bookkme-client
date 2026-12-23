package me.bookk.feature.appointments.domain.impl

import library.notifications.api.LocalNotificationManager
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.appointments.domain.api.DeclineAppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import kotlin.uuid.Uuid

internal class DeclineAppointmentRequestImpl(
    private val dataSource: AppointmentRequestDataSource,
    private val notificationManager: LocalNotificationManager,
) : DeclineAppointmentRequest {

    override suspend fun invoke(requestId: Uuid, businessId: Uuid, reason: String) =
        runSuspendCatching {
            dataSource.declineAppointmentRequest(requestId, businessId, reason)
            forgetRequest(requestId)
        }
            .onBusinessError {
                when (it.errorCode) {
                    AppointmentErrorCodes.REQUEST_ALREADY_DECLINED -> {
                        forgetRequest(requestId)
                        throw DeclineAppointmentRequest.Error.AlreadyDeclined()
                    }

                    AppointmentErrorCodes.REQUEST_ALREADY_APPROVED -> {
                        forgetRequest(requestId)
                        throw DeclineAppointmentRequest.Error.AlreadyApproved()
                    }
                }
            }
            .getOrThrow()

    private suspend fun forgetRequest(requestId: Uuid) {
        dataSource.deleteAppointmentRequestsInDb(listOf(requestId))
        notificationManager.cancelRequestNotification(requestId)
    }
}
