[← Operations](../README.md)

# Decline appointment request

`DeclineAppointmentRequest(requestId, businessId, reason)` → `POST /api/appointments/request/{id}/decline`
· called from `AppointmentRequestViewModel` (the list) and `AppointmentRequestEditViewModel` (the Request screen)

After the network call succeeds, the declined `appointment_request` row is deleted in a separate datasource
call, so every [Get assigned appointment requests](get-assigned-appointment-requests.md) `flow()` subscriber (the requests list
and the request count on the appointment list) drops it at once.

The request's push (tag and APNs collapse id `appointment_request:<requestId>`) is then removed from the tray
through `LocalNotificationManager.cancel`. When the backend says the request was already declined or approved, the
cached row and the push are removed too, because both are stale; on any other error the request is still pending and
both stay.

The request body is `AppointmentCancellation { id = 1, reason = 3 }`. Field 2 (`businessId`) was removed by the
backend and stays retired. `businessId` is still passed through to the datasource but is not sent.

```mermaid
flowchart TD
    Start([invoke requestId, businessId, reason]) --> Net[AppointmentRequestDataSource.declineAppointmentRequest<br/>POST /api/appointments/request/id/decline]
    Net -- 2xx --> Del[(deleteAppointmentRequestsInDb requestId<br/>appointmentRequestDao.deleteByIds)]
    Del --> Cancel[LocalNotificationManager.cancel<br/>appointment_request:requestId]
    Cancel --> R([Unit])
    Net -- business error --> Code{errorCode}
    Code -- 300007 REQUEST_ALREADY_DECLINED --> D1[(deleteAppointmentRequestsInDb requestId)]
    D1 --> C1[LocalNotificationManager.cancel<br/>appointment_request:requestId]
    C1 --> E1([throw Error.AlreadyDeclined])
    Code -- 300008 REQUEST_ALREADY_APPROVED --> D2[(deleteAppointmentRequestsInDb requestId)]
    D2 --> C2[LocalNotificationManager.cancel<br/>appointment_request:requestId]
    C2 --> E2([throw Error.AlreadyApproved])
    Code -- other --> EX([rethrow])
```
