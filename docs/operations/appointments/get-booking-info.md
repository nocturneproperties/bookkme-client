[← Operations](../README.md)

# Get booking info

`GetBookingInfo.flow(businessId)` / `GetBookingInfo.refresh(businessId)` → `GET /api/appointments/booking-info/{businessId}`
· called by booking's [Get business message](../booking/get-business-message.md) (client web app's Review step),
[Get booking catalog](../booking/get-booking-catalog.md) (the Services step), and
[Get booking slots](../booking/get-booking-slots.md) and [Send booking request](../booking/send-booking-request.md)
after `ONLINE_BOOKING_PAUSED` or `BOOKING_TOO_FAR_AHEAD`; `flow` also feeds
[Get booking timetable](../booking/get-booking-timetable.md); bound by `clientAppointmentsDomainModule()`

What a client needs to know before booking at a business, currently the note the business wrote for clients in its
appointment settings ("Note to clients" in the business app). Staff read that note through the appointment settings,
which clients may not read; this route answers any signed-in user. The response is `BookingInfo` (`businessId` #1,
`appointmentNote` #2, empty when the business wrote none; a missing note reads as empty; `onlineBookingPaused` #3,
`true` while the business has paused online booking, a missing flag reads as `false`; `maxBookingDaysAhead` #4, how many
days after today in the business time zone a client may still book, `1..730`, a missing value reads as 730;
`minBookingNoticeMinutes` #5, how many minutes from now the earliest online booking may start, `0` for no notice, a
missing value reads as 0).

`flow()` observes the business's cached row in `ClientDatabase`'s `booking_info` table and emits `null` until the first
refresh saves one. `refresh()` fetches the info and upserts it. A `404` means the business does not take appointments:
the cached row is deleted, so no stale note stays on screen, and `Error.AppointmentsNotEnabled` is thrown. A successful
refresh returns the saved info. Any other
failure leaves the cached row as it is.

```mermaid
flowchart TD
    subgraph Flow [flow businessId]
        F1[ClientBookingDataSource.observeBookingInfo businessId<br/>Room booking_info WHERE businessId] --> F2([emit BookingInfo, or null while not cached])
    end
    subgraph Refresh [refresh businessId]
        R1[ClientBookingDataSource.getBookingInfo businessId<br/>GET /api/appointments/booking-info/businessId] -- 200 BookingInfoRemote --> R2[saveBookingInfoInDb<br/>bookingInfoDao.upsert]
        R2 --> R3([return BookingInfo])
        R1 -- 404 Error.NotFound --> R4[deleteBookingInfoInDb businessId<br/>bookingInfoDao.delete]
        R4 --> R5([throw Error.AppointmentsNotEnabled])
        R1 -- other error --> R6([rethrow, cached row kept])
    end
```
