[← Operations](../README.md)

# Update appointment settings

`UpdateAppointmentSettings(settings)` → `PUT /api/appointments/settings/{businessId}`
· called from `AppointmentSettingsViewModel`; [Resume online booking](resume-online-booking.md) sends the same
request

`appointmentNote` is trimmed before it is sent. Server-first: the database is only written with the server's response, never with the submitted value.

The body is `AppointmentSettingsUpdate(businessId, automaticApproval, inBetweenBreakInMinutes,
appointmentNote, automaticCompletion?, clientReminders?, onlineBookingPaused?)`. `automaticCompletion` (#5),
`clientReminders` (#6) and `onlineBookingPaused` (#7) are nullable on the wire, and the backend keeps the stored value
when one is omitted. The client always sends the toggles' values and the reminder times as loaded or as chosen: `ClientReminders(offsets)` with at most two different
`ReminderOffset`s (`ONE_HOUR` 1, `TWO_HOURS` 2, `ONE_DAY` 3, `TWO_DAYS` 4); an empty list turns client reminders off.
The screen disables the remaining times once two are chosen, so `CLIENT_REMINDERS_INVALID` only comes back if the
rule changes on the server.

```mermaid
flowchart TD
    Start([invoke settings]) --> Trim[settings.appointmentNote = appointmentNote.trim]
    Trim --> Net[AppointmentSettingsDataSource.updateAppointmentSettings<br/>PUT /api/appointments/settings/businessId]
    Net -- 2xx result --> Save[(saveAppointmentSettingsInDB result<br/>upsertWithChildren, client reminders included)]
    Save --> R([return result])
    Net -- "422 CLIENT_REMINDERS_INVALID (300036)" --> CRI([throw Error.ClientRemindersInvalid])
    Net -- other error --> EX([rethrow])
```
