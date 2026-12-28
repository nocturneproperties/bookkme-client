package me.bookk.feature.appointments.domain.impl

import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.appointments.domain.api.CreateAppointmentRequest
import me.bookk.feature.appointments.domain.api.CreateAppointmentRequest.Error
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequestDraft
import me.bookk.feature.appointments.domain.api.entity.RequestedService
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource

internal class CreateAppointmentRequestImpl(
    private val appointmentRequestDataSource: AppointmentRequestDataSource,
) : CreateAppointmentRequest {

    override suspend fun invoke(draft: AppointmentRequestDraft) {
        val normalizedDraft = draft.copy(services = draft.services.mergedByService())
        runCatching {
            appointmentRequestDataSource.createAppointmentRequest(normalizedDraft)
        }
            .onBusinessError {
                when (it.errorCode) {
                    AppointmentErrorCodes.REQUEST_EXISTS -> {
                        throw Error.RequestForThisTimeExists()
                    }

                    AppointmentErrorCodes.BUSINESS_TIME_NOT_ALLOWED -> {
                        throw Error.TimeIsNotAllowed()
                    }

                    AppointmentErrorCodes.BUSINESS_DATE_NOT_ALLOWED -> {
                        throw Error.DateIsNotAllowed()
                    }

                    AppointmentErrorCodes.EMPLOYEE_DATE_NOT_ALLOWED -> {
                        throw Error.EmployeeDateIsNotAllowed()
                    }

                    AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED -> {
                        throw Error.EmployeeTimeIsNotAllowed()
                    }

                    AppointmentErrorCodes.DATE_IN_PAST -> {
                        throw Error.DateInPast()
                    }

                    AppointmentErrorCodes.PRICE_CHANGED -> {
                        throw Error.PriceChanged()
                    }

                    AppointmentErrorCodes.DURATION_CHANGED -> {
                        throw Error.DurationChanged()
                    }

                    AppointmentErrorCodes.SERVICES_VALIDATION_FAILED -> {
                        throw Error.ServicesDoNotMatchOffer()
                    }

                    AppointmentErrorCodes.QUOTE_TOKEN_ALREADY_USED -> {
                        throw Error.OfferAlreadyUsed()
                    }

                    AppointmentErrorCodes.BUSINESS_QUOTE_SERVICE_NOT_FOUND -> {
                        throw Error.ServiceNotFound()
                    }

                    AppointmentErrorCodes.BUSINESS_EMPLOYEE_NOT_EXISTS -> {
                        throw Error.EmployeeNotFound()
                    }

                    AppointmentErrorCodes.BUSINESS_EMPLOYEE_SUSPENDED -> {
                        throw Error.EmployeeSuspended()
                    }

                    AppointmentErrorCodes.PENDING_REQUESTS_LIMIT_REACHED -> {
                        throw Error.PendingRequestsLimitReached()
                    }

                    AppointmentErrorCodes.EMPLOYEE_BUSY -> {
                        throw Error.EmployeeBusy()
                    }

                    AppointmentErrorCodes.OFFER_EXPIRED -> {
                        throw Error.OfferExpired()
                    }

                    AppointmentErrorCodes.SERVICE_SELECTION_INVALID -> {
                        throw Error.InvalidServiceSelection()
                    }

                    AppointmentErrorCodes.APPOINTMENTS_NOT_ENABLED -> {
                        throw Error.AppointmentsNotEnabled()
                    }

                    AppointmentErrorCodes.ONLINE_BOOKING_PAUSED -> {
                        throw Error.OnlineBookingPaused()
                    }

                    AppointmentErrorCodes.BOOKING_TOO_FAR_AHEAD -> {
                        throw Error.TooFarAhead()
                    }

                    AppointmentErrorCodes.BOOKING_TOO_SOON -> {
                        throw Error.TooSoon()
                    }

                    AppointmentErrorCodes.BUSINESS_CLIENT_SUSPENDED -> {
                        throw Error.ClientSuspended()
                    }

                    AppointmentErrorCodes.APPOINTMENTS_DEMO_RESTRICTED -> {
                        throw Error.DemoRestricted()
                    }
                }
            }
            .getOrThrow()
    }

    private fun List<RequestedService>.mergedByService(): List<RequestedService> {
        return groupBy { it.serviceId }
            .map { (serviceId, entries) ->
                RequestedService(serviceId = serviceId, count = entries.sumOf { it.count })
            }
    }
}
