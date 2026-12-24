[← Operations](../README.md)

# Get appointment

`GetAppointment.flow(id)` → local read, `appointmentDao.observeById(id)`
`GetAppointment.refresh(id)` → `GET /api/appointments/{id}` → cache the returned aggregate
· called from `AppointmentDetailsViewModel` and `AppointmentEditViewModel`

`flow(id)` observes the cached appointment and its service snapshots in Room and emits `null` while the row
is absent. It never reaches the network. Details renders every emission, so a change saved anywhere else
(edit, cancel, complete, a list refresh) shows up without reopening the screen; when the flow emits `null`
details calls `refresh(id)` once. Recovery after a mutation conflict or closed edit window also calls
`refresh(id)` to get current server details, including an appointment moved to a different date. The
network fetch and cache write are separate datasource methods orchestrated by this use case; `refresh`
returns nothing, observers pick the result up from Room.

```mermaid
flowchart TD
    Start([flow id]) --> DB[(appointmentDao.observeById id)]
    DB -- row --> R([emit Appointment])
    DB -- no row --> Null([emit null])
    Refresh([refresh id]) --> Net["AppointmentDataSource.getAppointmentFromRemote<br/>GET /api/appointments/id"]
    Net -- 200 --> Save[(saveAppointmentInDB returned appointment<br/>upsertWithServices and adjustment services)]
    Save --> Done([return, flow re-emits])
    Net -- HTTP 404 --> SharedMissing([shared Error.NotFound])
    SharedMissing --> Missing([throw GetAppointment.Error.NotFound])
    Net -- HTTP 401 --> Auth([propagate Unauthorized])
    Net -- HTTP 403 / 200034 --> Suspended([propagate BusinessAccessSuspended])
    Net -- other failure --> Failure([propagate without a cache write])
    Save -- write failure --> WriteFailure([propagate without returning success])
```

The endpoint requires the business's appointments view grant. HTTP 404 has a plain-text body and
means either the appointment is missing or the caller no longer has that grant. The shared HTTP
mapper represents that response as the shared `me.bookk.core.domain.entity.Error.NotFound`;
`refresh` maps that typed error to `GetAppointment.Error.NotFound` without inspecting HTTP status codes.
Other errors propagate, including suspended access through the shared mapper. Failed reads do not
overwrite the cache, and a successful single-appointment refresh does not update a per-day sync marker.

The details ViewModel shows a short error global message before refreshing and renders what the flow
emits afterwards, without a success haptic. A missing or inaccessible appointment closes details with an
unavailable global message. Other refresh failures use the normal notification mapper. A failed
mutation is never retried automatically. The edit ViewModel prefills its form from the first stored
emission only, so a later refresh never overwrites what the user is typing.
