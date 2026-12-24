[← Operations](../README.md)

# Get appointment request

`GetAppointmentRequest.flow(id)` → local read of one `appointment_request` row
`GetAppointmentRequest.refresh(id)` → `GET /api/appointments/request/{id}` → cache the returned request
· called from `AppointmentRequestEditViewModel` (the Request screen)

`flow(id)` observes the cached request with its services in Room, whatever its status, and emits `null` while the
row is absent. It never reaches the network, so a request from the list opens offline. `refresh` returns nothing;
observers pick the result up from Room.

The request comes with its `conflicts`, the scheduled appointments blocking its approval. They are stored and read as in
[Get assigned appointment requests](get-assigned-appointment-requests.md).

```mermaid
flowchart TD
    Start([flow id]) --> DB[(AppointmentRequestCache.observeById id<br/>appointment_request with its conflicts)]
    DB -- row --> R([emit AppointmentRequest])
    DB -- no row --> Null([emit null])
    Refresh([refresh id]) --> Net["AppointmentRequestDataSource.getAppointmentRequestFromRemote<br/>GET /api/appointments/request/id"]
    Net -- 200 --> Save[(AppointmentRequestCache.save returned request<br/>conflicting appointments, request, links)]
    Save --> Done([return, flow re-emits])
    Net -- HTTP 404 --> Missing([throw Error.NotFound])
    Net -- other failure --> Failure([propagate without a cache write])
```

The screen prefills its form from the stored request. While nothing is changed, a refreshed request replaces what the
form shows; once the user changed something, their values stay and only the comparison base moves. A request that is
no longer `PENDING`, or `NotFound`, closes the screen with an error global message. Any other failure is one
notification beside the cached request.
