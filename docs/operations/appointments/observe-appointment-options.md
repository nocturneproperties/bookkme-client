[← Operations](../README.md)

# Observe appointment options

`ObserveAppointmentOptions()` → `Flow<List<ServiceSnapshot>>`, **local only**
· called from `AppointmentCreateViewModel` and `AppointmentDetailsViewModel`

Feeds the service picker on the appointment forms with the cached services of the dashboard business and
re-emits whenever the table changes. Each snapshot carries its group's current name (`groupName`), which the forms
use to show picked services under their group. That includes the refresh [Get appointment options](get-appointment-options.md)
runs on start, and services created while the form is open. No network calls.

```mermaid
flowchart TD
    Start([invoke]) --> S[GetServices.flow<br/>services table of dashboard business]
    S --> Map[snapshotServices with groupName]
    Map --> R([emit List of ServiceSnapshot])
```

Composes [Get services](../services/get-services.md).
