[← Operations](../README.md)

# Get sent booking

`GetSentBooking.flow(request)` → appointments' [Get upcoming bookings](../appointments/get-upcoming-bookings.md)
`flow()` (local only: Room `appointment` and `appointment_request`, with each booking's `businessName`)
· called by `BookingSentViewModel`, which shows the sent request's card on the Request sent step; bound by
`bookingDomainModule()`

The backend answers `POST /api/appointments/request` with `204` and no body, so the client never gets the new request's
id. [Send booking request](send-booking-request.md) returns what identifies it instead (`SentBookingRequest`: business,
specialist and the time's start) and has already refreshed the upcoming bookings into Room. This use case finds the one
upcoming booking at that business with that specialist at that time; the backend refuses a second request for the same
time, so at most one matches. It compares the start in the device's time zone, the one `GetUpcomingBookings` converts a
request's time to. It emits `null` until the request is cached (the step shows no card then), and keeps emitting as
the cache changes, so the card's status follows the business's answer. The end is the start plus the services' total
duration; the specialist is the booking's employee name, and the services are grouped by service group, one booked more
than once listed once with its count. The total is the sum of the services' prices. There is no `refresh()`: sending the request
already refreshed the upcoming bookings, and a failed refresh there is dropped.

```mermaid
flowchart TD
    Start([flow request]) --> Upcoming[GetUpcomingBookings.flow<br/>Room appointment + appointment_request, with businessName]
    Upcoming --> Match{a booking with services, businessId = request.businessId,<br/>employee.id = request.specialistId and<br/>date = request.startsAt in the device time zone?}
    Match -- no --> Null([emit null])
    Match -- yes --> Map[SentBooking id, startsAt = date,<br/>endsAt = startsAt + total service duration,<br/>specialistName = employee.fullName,<br/>services grouped by groupId, then by id with their count,<br/>total = sum of the service prices,<br/>status WAITING_FOR_CONFIRMATION or CONFIRMED]
    Map --> Emit([emit SentBooking, distinct until changed])
```
