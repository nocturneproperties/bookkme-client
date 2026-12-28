[← Operations](../README.md)

# Create appointment request

`CreateAppointmentRequest(draft)` → `POST /api/appointments/request`
· called by booking's [Send booking request](../booking/send-booking-request.md) (client web app's Review step);
bound by `appointmentsDomainModule()` and `clientAppointmentsDomainModule()`

A client asks a business for a slot. The `AppointmentRequestDraft` carries only ids and the slot:
`businessId` (#1), `employeeId` (#2), `services` (#3) as `RequestedService(serviceId, count)`, `date` (#4),
`note` (#5) and `offerToken` (#6). The token is the signed quote that `CreateQuote`
(`POST /api/business/{businessId}/service/quote`) returns, and it freezes the price and duration the client
saw. The backend resolves employee, client and services itself and attaches the request to the caller.

The backend rejects the same `serviceId` appearing in two entries, so the use case first merges such entries
into a single count, in first-booked order. The response is `204` with no body. Nothing is written locally,
since the request belongs to the business's request list and not the client's.

```mermaid
flowchart TD
    Start([invoke draft]) --> Merge[merge services with the same serviceId<br/>into one RequestedService, counts summed]
    Merge --> Net[AppointmentRequestDataSource.createAppointmentRequest<br/>POST /api/appointments/request body AppointmentRequestDraft]
    Net -- 204 --> R([return Unit])
    Net -- business error --> Code{errorCode}
    Code -- 300001 REQUEST_EXISTS --> E1([throw Error.RequestForThisTimeExists])
    Code -- 300002 BUSINESS_TIME_NOT_ALLOWED --> E2([throw Error.TimeIsNotAllowed])
    Code -- 300003 BUSINESS_DATE_NOT_ALLOWED --> E3([throw Error.DateIsNotAllowed])
    Code -- 300027 EMPLOYEE_DATE_NOT_ALLOWED --> E12([throw Error.EmployeeDateIsNotAllowed])
    Code -- 300028 EMPLOYEE_TIME_NOT_ALLOWED --> E13([throw Error.EmployeeTimeIsNotAllowed])
    Code -- 300012 DATE_IN_PAST --> E4([throw Error.DateInPast])
    Code -- 300013 PRICE_CHANGED --> E5([throw Error.PriceChanged])
    Code -- 300017 DURATION_CHANGED --> E6([throw Error.DurationChanged])
    Code -- 300014 SERVICES_VALIDATION_FAILED --> E7([throw Error.ServicesDoNotMatchOffer])
    Code -- 300016 QUOTE_TOKEN_ALREADY_USED --> E8([throw Error.OfferAlreadyUsed])
    Code -- 200013 BUSINESS_QUOTE_SERVICE_NOT_FOUND --> E9([throw Error.ServiceNotFound])
    Code -- 200024 BUSINESS_EMPLOYEE_NOT_EXISTS --> E10([throw Error.EmployeeNotFound])
    Code -- 200033 BUSINESS_EMPLOYEE_SUSPENDED --> E11([throw Error.EmployeeSuspended])
    Code -- 300029 PENDING_REQUESTS_LIMIT_REACHED --> E14([throw Error.PendingRequestsLimitReached])
    Code -- 300032 EMPLOYEE_BUSY --> E15([throw Error.EmployeeBusy])
    Code -- 300040 OFFER_EXPIRED --> E16([throw Error.OfferExpired])
    Code -- 300024 SERVICE_SELECTION_INVALID --> E17([throw Error.InvalidServiceSelection])
    Code -- 300030 APPOINTMENTS_NOT_ENABLED --> E18([throw Error.AppointmentsNotEnabled])
    Code -- 300035 APPOINTMENTS_DEMO_RESTRICTED --> E19([throw Error.DemoRestricted])
    Code -- 300043 ONLINE_BOOKING_PAUSED --> E20([throw Error.OnlineBookingPaused])
    Code -- 300044 BOOKING_TOO_FAR_AHEAD --> E21([throw Error.TooFarAhead])
    Code -- 300046 BOOKING_TOO_SOON --> E23([throw Error.TooSoon])
    Code -- 200079 BUSINESS_CLIENT_SUSPENDED --> E22([throw Error.ClientSuspended])
    Code -- other --> EX([rethrow])
```

`PriceChanged`, `DurationChanged`, `OfferAlreadyUsed` and `OfferExpired` mean the quote is stale, spent or older
than its 10 minutes: request a new quote and resubmit. The backend releases the token again on every other failure, so retrying with the same
token after fixing the slot is fine.

`PendingRequestsLimitReached` means the caller already has the business's maximum of requests waiting there
(`maxPendingRequestsPerClient`, 10 by default); one has to be answered or withdrawn first.

`EmployeeBusy` means the employee already has a booking at that time: someone else's request for it was approved
since the client saw the slot.

`InvalidServiceSelection` means the services list is empty, repeats a service or has a count below 1; the backend
rejects it before reserving the offer. The merge above keeps the app from sending repeats.

`AppointmentsNotEnabled` means the business no longer takes appointments (it had none or turned them off).

`DemoRestricted` means the caller is a demo account, which can't book anywhere until it is upgraded.

`TooSoon` means the slot starts sooner than the business's minimum notice
(`AppointmentSettings.minBookingNoticeMinutes`, counted in exact minutes from now), with automatic approval too.

`ClientSuspended` means staff suspended the caller from booking online at this business
(see [Set client suspended](../clients/set-client-suspended.md)).

`REQUEST_EXISTS` (300001) is no longer documented for this route; it stays mapped for older backends.

Its 422 answers are a `BookingServerError`, which the datasource call decodes in `mapBookingExceptions` into a
`BookingError` (see [Create appointment](create-appointment.md)), so the error codes above still apply. The
`workingHours` it carries are not passed on: [Send booking request](../booking/send-booking-request.md) turns every
date or time error into `TimeUnavailable`, and the client picks another free time.
