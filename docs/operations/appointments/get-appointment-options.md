[← Operations](../README.md)

# Get appointment options

`GetAppointmentOptions(businessId)` → `GetServices.refresh(businessId)`
· called from `AppointmentCreateViewModel` on start and `AppointmentDetailsViewModel` (service options)

Refreshes the services the appointment forms offer and maps them down to the snapshot type an appointment stores,
with the name of each service group (`groupNames`, keyed by group id) so the forms show picked services under their group.
The refresh rewrites the services cache, so [Observe appointment options](observe-appointment-options.md)
re-emits the fresh list; the screens render from that flow, not from this result. Clients are no longer part of
the options: the create form picks a client on the clients feature's paged "Select client" screen and reads the
picked one with [Get client snapshot](get-client-snapshot.md).

```mermaid
flowchart TD
    Start([invoke businessId]) --> S[GetServices.refresh businessId<br/>→ snapshotServices + groupNames]
    S -- ok --> R([AppointmentOptions services, groupNames])
    S -- failed --> EX([rethrow])
```

Composes [Get services](../services/get-services.md).
