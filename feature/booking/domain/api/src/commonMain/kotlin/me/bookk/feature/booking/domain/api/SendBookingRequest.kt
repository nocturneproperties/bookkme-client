package me.bookk.feature.booking.domain.api

import me.bookk.feature.booking.domain.api.entity.SentBookingRequest
import kotlin.uuid.Uuid

interface SendBookingRequest {
    suspend operator fun invoke(businessId: Uuid, note: String): SentBookingRequest

    sealed interface Error {
        class SelectionIncomplete :
            Throwable(),
            Error
        class TimeUnavailable :
            Throwable(),
            Error
        class PendingRequestsLimitReached :
            Throwable(),
            Error
        class PricesChanged :
            Throwable(),
            Error
        class ServicesChanged :
            Throwable(),
            Error
        class SpecialistUnavailable :
            Throwable(),
            Error
        class OfferExpired :
            Throwable(),
            Error
        class ServicesInvalid :
            Throwable(),
            Error
        class BookingUnavailable :
            Throwable(),
            Error
        class OnlineBookingPaused :
            Throwable(),
            Error
        class TooFarAhead :
            Throwable(),
            Error
        class TooSoon :
            Throwable(),
            Error
        class ClientSuspended :
            Throwable(),
            Error
        class DemoAccount :
            Throwable(),
            Error
    }
}
