[← Operations](../README.md)

# Send booking request

`SendBookingRequest(businessId, note)` → services' [Create quote](../services/create-quote.md)
(`POST /api/business/{businessId}/service/quote`), then appointments'
[Create appointment request](../appointments/create-appointment-request.md) (`POST /api/appointments/request`), then appointments'
[Get upcoming bookings](../appointments/get-upcoming-bookings.md) refresh (`GET /api/appointments/upcoming`)
· called by `BookingReviewViewModel` when the client presses "Send request"; bound by `bookingDomainModule()`

Sends exactly what the Review step shows. It reads the business's [booking preparation](get-booking-preparation.md)
(the approved services matched against the cached, available services, with the prices and durations the summary
shows) and compares it with the raw in-memory selection: when a picked service is no longer offered, the summary has
dropped it, so it throws `Error.ServicesChanged` instead of sending a service the client never saw priced. When the
specialist, the time or every service is missing it throws `Error.SelectionIncomplete` without asking the backend,
and the Review step leaves the booking flow, or goes back to Date & time when only the time is missing
(`BookingPreparation.isMissingOnlyTime`).

Otherwise it asks for a fresh quote, listing each service id once per unit (the quote signs the count per service),
and checks it against the preparation before using its token. A different count of a service, a service no longer
available or a changed duration throws `Error.ServicesChanged`; the same services at a different price throw
`Error.PricesChanged`. Neither sends, because the token would otherwise make the backend accept prices the client
never agreed to. In both cases, and when the backend answers the request itself with one of those changes, it
refreshes the business's services with services' `GetBusinessServices.refresh` (`GET /api/business/{businessId}/service`,
saved to Room) before rethrowing, so the cached services, and through them the preparation and the Review summary,
show the current prices: a repriced service then carries its new price beside the `approvedPrice` it was picked at,
and sending again approves the new price. A failed refresh is dropped (a cancellation passes through) and the
original error is thrown. Then it sends the request with the
quote's token, the counts, the time's start and the trimmed note. The quote is issued right before the request
because its token lives 10 minutes. Once the request is sent, the business's booking preparation is cleared, so the
next booking there starts from nothing; a failure keeps it, so the client can try again (a time that is too soon is
the one part forgotten, see below). A cancellation passes through
unchanged and also keeps the preparation. The backend answers the request with `204` and no body, so there is no
request to save: once it is sent, appointments' `GetUpcomingBookings.refresh` fetches the client's upcoming bookings
and saves them to Room (the new request lands in `appointment_request` as `PENDING`), so Home's
`appointmentRequestDao.observePending` shows it. A failed refresh is dropped (a cancellation passes through): the
request is already sent, and Home's next refresh picks it up. It returns the sent request's business, specialist and
time's start as a `SentBookingRequest`, which the Request sent step passes to [Get sent booking](get-sent-booking.md)
to find the request among the cached upcoming bookings.

The appointments and services errors are folded into the few the Review step tells apart, each shown as one popup.
An expired or already used quote throws `Error.OfferExpired` without refreshing the services: nothing was sent, and
sending again asks for a fresh quote. A services list the backend rejects as malformed throws `Error.ServicesInvalid`,
a business that stopped taking appointments `Error.BookingUnavailable` (the Review step then leaves the booking with
the same message as the Date & time step), a demo account `Error.DemoAccount`, and a client
the business suspended from booking online `Error.ClientSuspended` (the popup asks them to contact the business and
doesn't say they are suspended). A business that paused online
booking while the client was booking (`ONLINE_BOOKING_PAUSED`) throws `Error.OnlineBookingPaused` after refreshing its
[booking info](../appointments/get-booking-info.md) (failure dropped), so going back shows the pause on the Services
step. A start after the business's last bookable day (`BOOKING_TOO_FAR_AHEAD`, the owner lowered "Clients can book"
while the client was booking) throws `Error.TooFarAhead` after the same booking info refresh, so the Date & time step
the Review popup returns to stops at the new last bookable day. A start sooner than the business's minimum notice
(`BOOKING_TOO_SOON`: the time passed the limit, or the owner raised the notice, while the client was booking) throws
`Error.TooSoon` after the same booking info refresh. It then forgets the picked time and keeps the services and the
specialist. The Date & time step stays alive under Review and loads its week again when it sees the time gone, so
the client returns to current free times. The refresh comes first, so that step already knows the new notice.

```mermaid
flowchart TD
    Start([invoke businessId, note]) --> Sel[BookingPreparationDataSource.observeSelection businessId .first]
    Sel --> Prep[GetBookingPreparation.flow businessId .first<br/>approved services matched against cached available services]
    Prep --> Dropped{as many prepared services as selected?}
    Dropped -- no --> E3([throw Error.ServicesChanged])
    Dropped -- yes --> Complete{specialist, time and at least one service?}
    Complete -- no --> E0([throw Error.SelectionIncomplete])
    Complete -- yes --> Quote[CreateQuote businessId, each serviceId repeated quantity times<br/>POST /api/business/businessId/service/quote]
    Quote -- CancellationException --> C([rethrow, preparation kept])
    Quote -- Error.ServiceNotFound 200013 --> Refresh3
    Quote -- other error --> EX([rethrow])
    Quote -- quote --> Match{each service quoted quantity times,<br/>available, at the shown duration?}
    Match -- no --> Refresh3[GetBusinessServices.refresh businessId<br/>GET /api/business/businessId/service, saved to Room<br/>failure dropped]
    Refresh3 --> E3
    Match -- yes --> Price{each at the shown price?}
    Price -- no --> RefreshP[GetBusinessServices.refresh businessId<br/>GET /api/business/businessId/service, saved to Room<br/>failure dropped]
    RefreshP --> E5([throw Error.PricesChanged])
    Price -- yes --> Request[CreateAppointmentRequest AppointmentRequestDraft<br/>businessId, employeeId = specialistId,<br/>services = serviceId + quantity, date = slotStart,<br/>note = note.trim, offerToken = quote.token<br/>POST /api/appointments/request]
    Request -- EmployeeBusy, TimeIsNotAllowed, DateIsNotAllowed,<br/>EmployeeDateIsNotAllowed, EmployeeTimeIsNotAllowed, DateInPast --> E1([throw Error.TimeUnavailable])
    Request -- PendingRequestsLimitReached --> E2([throw Error.PendingRequestsLimitReached])
    Request -- PriceChanged --> RefreshP
    Request -- DurationChanged, ServicesDoNotMatchOffer,<br/>ServiceNotFound --> Refresh3
    Request -- EmployeeNotFound, EmployeeSuspended --> E4([throw Error.SpecialistUnavailable])
    Request -- OfferExpired, OfferAlreadyUsed --> E6([throw Error.OfferExpired])
    Request -- InvalidServiceSelection --> E7([throw Error.ServicesInvalid])
    Request -- AppointmentsNotEnabled --> E8([throw Error.BookingUnavailable])
    Request -- DemoRestricted --> E9([throw Error.DemoAccount])
    Request -- ClientSuspended --> E12([throw Error.ClientSuspended])
    Request -- OnlineBookingPaused --> Info[GetBookingInfo.refresh businessId<br/>GET /api/appointments/booking-info/businessId, saved to Room<br/>failure dropped]
    Info --> E10([throw Error.OnlineBookingPaused])
    Request -- TooFarAhead --> InfoFar[GetBookingInfo.refresh businessId<br/>GET /api/appointments/booking-info/businessId, saved to Room<br/>failure dropped]
    InfoFar --> E11([throw Error.TooFarAhead])
    Request -- TooSoon --> InfoSoon[GetBookingInfo.refresh businessId<br/>GET /api/appointments/booking-info/businessId, saved to Room<br/>failure dropped]
    InfoSoon --> Forget[BookingPreparationDataSource.saveSelection businessId,<br/>selection with slotStart = null]
    Forget --> E13([throw Error.TooSoon])
    Request -- CancellationException --> C
    Request -- other error --> EX
    Request -- 204 --> Clear[BookingPreparationDataSource.saveSelection businessId, BookingSelection empty]
    Clear --> Upcoming[GetUpcomingBookings.refresh<br/>GET /api/appointments/upcoming, saved to Room<br/>failure dropped]
    Upcoming --> Done([return SentBookingRequest businessId, specialistId, slotStart])
```
