[← Operations](../README.md)

# Approve appointment request

`ApproveAppointmentRequest(requestId)` → `POST /api/appointments` (body `AppointmentRequestIdRemote`)
· called from `AppointmentRequestViewModel`

Turns a pending request into a real appointment on the backend. The new appointment is saved to the
`appointment` table, and the approved `appointment_request` row is deleted, each in its own datasource call.
`AppointmentListViewModel` redraws the day and the request count from those tables.

The request's push (tag and APNs collapse id `appointment_request:<requestId>`) is then removed from the tray
through `LocalNotificationManager.cancel`. It is also removed when the backend says the request was already
approved or declined, because the push is stale then too; on any other error the request is still pending and
the push stays.

The slot must fit the business schedule and the requested employee's current schedule, checked in that
order. Approval also fails when that employee has since been suspended (422) or removed (404).

Its 422 answers are a `BookingServerError`, which the datasource call decodes in `mapBookingExceptions` into a
`BookingError` (see [Create appointment](create-appointment.md)). For `BUSINESS_TIME_NOT_ALLOWED` (300002) and
`EMPLOYEE_TIME_NOT_ALLOWED` (300028) its `workingHours` are the business's or the employee's hours on the requested
date, and the use case passes them on in `TimeNotAllowed` / `EmployeeTimeNotAllowed`, so the requests screen lists
that day's hours (without hours it says the time is outside the business's or the employee's working hours).

```mermaid
flowchart TD
    Start([invoke requestId]) --> Net[AppointmentRequestDataSource.createAppointmentFromRequest<br/>POST /api/appointments]
    Net -- 2xx result --> Save[(AppointmentDataSource.saveAppointmentInDB result<br/>upsertWithServices)]
    Save --> Del[(AppointmentRequestDataSource.deleteAppointmentRequestsInDb requestId<br/>appointmentRequestDao.deleteByIds)]
    Del --> Cancel[LocalNotificationManager.cancel<br/>appointment_request:requestId]
    Cancel --> R([return Appointment])
    Net -- business error --> Code{errorCode}
    Code -- 300008 REQUEST_ALREADY_APPROVED<br/>300007 REQUEST_ALREADY_DECLINED --> CancelStale[LocalNotificationManager.cancel<br/>appointment_request:requestId]
    CancelStale --> EX
    Code -- "300004 APPOINTMENT_EXISTS, 300032 EMPLOYEE_BUSY" --> E1([throw Error.AppointmentExists])
    Code -- 300003 BUSINESS_DATE_NOT_ALLOWED --> E2([throw Error.DateNotAllowed])
    Code -- 300002 BUSINESS_TIME_NOT_ALLOWED --> E3([throw Error.TimeNotAllowed workingHours])
    Code -- 300012 DATE_IN_PAST --> E4([throw Error.DateInPast])
    Code -- 300027 EMPLOYEE_DATE_NOT_ALLOWED --> E5([throw Error.EmployeeDateNotAllowed])
    Code -- 300028 EMPLOYEE_TIME_NOT_ALLOWED --> E6([throw Error.EmployeeTimeNotAllowed workingHours])
    Code -- 200033 BUSINESS_EMPLOYEE_SUSPENDED --> E7([throw Error.EmployeeSuspended])
    Code -- 200024 BUSINESS_EMPLOYEE_NOT_EXISTS --> E8([throw Error.EmployeeNotFound])
    Code -- other --> EX([rethrow])
    Net -- network / other --> EX
```
