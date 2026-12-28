[← Operations](../README.md)

# Update appointment settings

`UpdateAppointmentSettings(settings)` → `PUT /api/appointments/settings/{businessId}`
· called from `AppointmentSettingsViewModel`; [Resume online booking](resume-online-booking.md) sends the same
request

`appointmentNote` is trimmed before it is sent. Server-first: the database is only written with the server's response, never with the submitted value.

The body is `AppointmentSettingsUpdate(businessId, automaticApproval, inBetweenBreakInMinutes,
appointmentNote, automaticCompletion?, clientReminders?, onlineBookingPaused?, maxBookingDaysAhead?,
minBookingNoticeMinutes?)`.
`automaticCompletion` (#5), `clientReminders` (#6), `onlineBookingPaused` (#7), `maxBookingDaysAhead` (#8) and
`minBookingNoticeMinutes` (#9, `0` for no notice, sent as `0` and never left out) are nullable on the wire, and the backend keeps the stored value when one is omitted. The client always sends the toggles'
values, the booking limit as loaded or as picked ("Clients can book": 7, 14, 30, 60, 90, 180, 365 or 730 days, or a
value set elsewhere, which the picker lists as "Up to %d days ahead" and keeps), the notice as loaded or as picked
("Minimum notice": 0, 30, 60, 120, 240, 720, 1440, 2880, 4320 or 10080 minutes, or a value set elsewhere, which the
picker lists in days, hours and minutes and keeps) and the reminder times as loaded or as chosen: `ClientReminders(offsets)` with at most two different
`ReminderOffset`s (`ONE_HOUR` 1, `TWO_HOURS` 2, `ONE_DAY` 3, `TWO_DAYS` 4); an empty list turns client reminders off.
The screen disables the remaining times once two are chosen, so `CLIENT_REMINDERS_INVALID` only comes back if the
rule changes on the server. The backend refuses a booking limit outside `1..730` with `MAX_BOOKING_DAYS_AHEAD_INVALID`
(300045); the picker offers only values in range, so it is not mapped and would show as a generic error.
A notice outside `0..10080` minutes, or longer than the booking limit after the update (whichever of the two changed),
is refused with `MIN_BOOKING_NOTICE_INVALID` (300047) and throws `Error.MinBookingNoticeInvalid`, shown as an error
message on save. The pickers' own options never conflict (the longest notice and the shortest limit are both 1 week);
only a value set elsewhere can.

```mermaid
flowchart TD
    Start([invoke settings]) --> Trim[settings.appointmentNote = appointmentNote.trim]
    Trim --> Net[AppointmentSettingsDataSource.updateAppointmentSettings<br/>PUT /api/appointments/settings/businessId]
    Net -- 2xx result --> Save[(saveAppointmentSettingsInDB result<br/>upsertWithChildren, client reminders included)]
    Save --> R([return result])
    Net -- "422 CLIENT_REMINDERS_INVALID (300036)" --> CRI([throw Error.ClientRemindersInvalid])
    Net -- "422 MIN_BOOKING_NOTICE_INVALID (300047)" --> MBN([throw Error.MinBookingNoticeInvalid])
    Net -- other error --> EX([rethrow])
```
