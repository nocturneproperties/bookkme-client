[← Operations](../README.md)

# Update appointment

`UpdateAppointment(appointment)` → `PUT /api/appointments/{id}`
· called from `AppointmentDetailsViewModel` (Reschedule) and `AppointmentEditViewModel` (Edit appointment)

The body is an `AppointmentUpdate`, which carries only ids: `id` (#1), `date` (#8), `note` (#9),
`employeeId` (#13) and `services` (#14) as `RequestedService(serviceId, count)`. The proto numbers are
deliberately sparse because they match the fields of the backend `Appointment`. `Appointment.toUpdateRemote()`
builds `services` by grouping the appointment's service snapshots by id, since the backend stores one
snapshot per booked count, and keeps booking order. The backend keeps the stored client and business, and
keeps the stored price of every service that is already on the appointment.

The server response is saved to the database and returned.

```mermaid
flowchart TD
    Start([invoke appointment]) --> Map[Appointment.toUpdateRemote<br/>services grouped by id into RequestedService serviceId, count]
    Map --> Net[AppointmentDataSource.updateAppointment<br/>PUT /api/appointments/id body AppointmentUpdate]
    Net -- 2xx result --> Save[(saveAppointmentInDB result<br/>upsertWithServices)]
    Save --> R([return result])
    Net -- business error --> Code{errorCode}
    Code -- 300003 BUSINESS_DATE_NOT_ALLOWED --> E1([throw Error.DateIsNotAllowed])
    Code -- 300002 BUSINESS_TIME_NOT_ALLOWED --> E2([throw Error.TimeIsNotAllowed workingHours])
    Code -- 300027 EMPLOYEE_DATE_NOT_ALLOWED --> E6([throw Error.EmployeeDateIsNotAllowed])
    Code -- 300028 EMPLOYEE_TIME_NOT_ALLOWED --> E7([throw Error.EmployeeTimeIsNotAllowed workingHours])
    Code -- "300004 APPOINTMENT_EXISTS, 300032 EMPLOYEE_BUSY" --> E3([throw Error.AppointmentOverlap])
    Code -- 300005 / 300006 / 300019 --> E4([throw Error.AppointmentNotScheduled])
    Code -- 200033 BUSINESS_EMPLOYEE_SUSPENDED --> E5([throw Error.EmployeeSuspended])
    Code -- 300012 --> Added300012([throw Error.DateInPast])
    Code -- 300024 --> Added300024([throw Error.InvalidServiceSelection])
    Code -- 200013 --> Added200013([throw Error.ServiceNotFound])
    Code -- 200024 --> Added200024([throw Error.EmployeeNotFound])
    Code -- 900001 --> Added900001([throw Error.ConcurrentModification])
    Code -- 300026 --> Added300026([throw Error.EditWindowClosed])
    Code -- other --> EX([rethrow])
```

A transaction conflict is reported as `ConcurrentModification`. For it and `EditWindowClosed`, the
details ViewModel shows a short error global message and calls `GetAppointment.refresh(id)`. The fresh
appointment is cached and rendered, including a changed date or status. The rejected update is not
automatically retried, and reloading does not play a success haptic.

`EditWindowClosed` means the appointment ended more than seven days ago.

## Edit appointment screen

Details shows **Edit** in its top bar when `Appointment.canBeEdited(now, timeZone)` (status `SCHEDULED`,
`COMPLETED` or `NO_SHOW`, within `Appointment.EDIT_WINDOW` after the end) and the caller has the appointments
update grant or is the assigned employee. The edit screen sends the whole edited appointment: services with
their counts, employee, date, time and note; the client is read-only. A service already on the appointment
keeps its stored snapshot (and price) in the picker, a newly added one takes its current price from
`ObserveAppointmentOptions`. The backend treats a new date or employee as a reschedule: it reopens a
completed or no-show appointment as `SCHEDULED` and clears its final price and adjusted services, so the
screen asks for confirmation before sending such a change. `DateInPast` is only checked on a reschedule.

| Error | Edit screen |
|---|---|
| `DateIsNotAllowed`, `EmployeeDateIsNotAllowed` | error under **Date**, Save disabled until the date, time, employee or services change |
| `TimeIsNotAllowed`, `EmployeeTimeIsNotAllowed` | error under **Time**, same |
| `DateInPast`, `AppointmentOverlap`, `InvalidServiceSelection`, `EmployeeNotFound`, `EmployeeSuspended` | message dialog |
| `ServiceNotFound` | message dialog, then `GetAppointmentOptions` refreshes the services |
| `EditWindowClosed`, `AppointmentNotScheduled`, `ConcurrentModification` | error global message, `GetAppointment.refresh(id)`, back to details |
| other | mapped notification |

A successful save plays `SuccessHaptic` and goes back; details redraws from Room.

A new date, employee or duration must fit the business schedule and then the employee's schedule. Keeping a
suspended employee still works (their schedule applies), and keeping a removed one checks only the business
schedule.

Its 422 answers are a `BookingServerError` (`BookingServerErrorRemote` in `:feature:appointments:data`:
`errorCode` 1, `message` 2, `conflicts` 3, `breakMinutes` 4, `workingHours` 5), a response of the booking routes
only, not part of the core `BusinessServerError`. The datasource call runs in `mapBookingExceptions`, which decodes
a 422 protobuf body into it and throws `BookingError` (an `Error.BusinessError` of the appointments domain carrying
`workingHours`); other answers go through the core mapping. For `BUSINESS_TIME_NOT_ALLOWED` (300002) and
`EMPLOYEE_TIME_NOT_ALLOWED` (300028) `workingHours` are the hours of the business or of the employee on the requested
date, an extra working day included, and the use case passes them on in the domain error, so the screen names which
schedule is closed and lists that day's hours.
