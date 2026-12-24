[← Operations](../README.md)

# Resume online booking

`ResumeOnlineBooking(businessId)` → `GET /api/appointments/settings/{businessId}`, then
`PUT /api/appointments/settings/{businessId}` · called from `AppointmentListViewModel` when someone who may edit the
appointment settings taps "Resume" on Home's "Online booking is paused" notice; bound by `appointmentsDomainModule()`

Switches online booking back on without opening the settings screen. The notice is shown from the cached settings, so
the use case first fetches the current settings and sends them back with `onlineBookingPaused = false`: every other
setting goes out as the backend has it, never as a stale cached copy. When the fetched settings already have online
booking on (someone else resumed it), nothing is sent and the fetched settings are saved, which hides the notice. The
database is written only with the server's response, as in
[Update appointment settings](update-appointment-settings.md); a failure leaves the cached settings as they are.

```mermaid
flowchart TD
    Start([invoke businessId]) --> Get[AppointmentSettingsDataSource.getAppointmentSettings businessId<br/>GET /api/appointments/settings/businessId]
    Get -- error --> EX([rethrow, nothing saved])
    Get -- settings --> Paused{settings.onlineBookingPaused?}
    Paused -- no --> Save
    Paused -- yes --> Put[AppointmentSettingsDataSource.updateAppointmentSettings<br/>settings.copy onlineBookingPaused = false<br/>PUT /api/appointments/settings/businessId]
    Put -- error --> EX
    Put -- 2xx result --> Save[(saveAppointmentSettingsInDB<br/>upsertWithChildren)]
    Save --> Done([return Unit])
```
