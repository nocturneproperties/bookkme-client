[← Operations](../README.md)

# Update appointment request

`UpdateAppointmentRequest(request)` → `PUT /api/appointments/request/{id}`
· called from `AppointmentRequestEditViewModel` ("Save and approve")

Changes the services, employee, date and time of a pending request. The body is an `AppointmentRequestUpdateRemote`:
`id` (#1), `date` (#2), `employeeId` (#3) and `services` (#4) as `RequestedService(serviceId, count)`.
`AppointmentRequest.toUpdateRemote()` groups the request's service snapshots by id. The backend keeps the stored
price of every service already on the request, and the client, the note and the booking reference.

The changed request is saved to the database and returned, still `PENDING`.

The answer carries the request's `conflicts`: the scheduled appointments that still block its approval, which a change
that keeps the time and employee can leave. They are saved with the request (`AppointmentRequestCache.save`, see
[Get assigned appointment requests](get-assigned-appointment-requests.md)).

```mermaid
flowchart TD
    Start([invoke request]) --> Net[AppointmentRequestDataSource.updateAppointmentRequest<br/>PUT /api/appointments/request/id]
    Net -- 2xx result --> Save[(AppointmentRequestCache.save result<br/>conflicting appointments, request, links)]
    Save --> R([return AppointmentRequest])
    Net -- HTTP 404 --> E0([throw Error.RequestNotFound])
    Net -- business error --> Code{errorCode}
    Code -- "300008 REQUEST_ALREADY_APPROVED, 300007 REQUEST_ALREADY_DECLINED" --> Forget[(deleteAppointmentRequestsInDb requestId)]
    Forget --> Cancel[LocalNotificationManager.cancel<br/>appointment_request:requestId]
    Cancel --> E1([throw Error.AlreadyApproved / AlreadyDeclined])
    Code -- 300003 BUSINESS_DATE_NOT_ALLOWED --> E2([throw Error.DateIsNotAllowed])
    Code -- 300002 BUSINESS_TIME_NOT_ALLOWED --> E3([throw Error.TimeIsNotAllowed workingHours])
    Code -- 300027 EMPLOYEE_DATE_NOT_ALLOWED --> E4([throw Error.EmployeeDateIsNotAllowed])
    Code -- 300028 EMPLOYEE_TIME_NOT_ALLOWED --> E5([throw Error.EmployeeTimeIsNotAllowed workingHours])
    Code -- "300004 APPOINTMENT_EXISTS, 300032 EMPLOYEE_BUSY" --> E6([throw Error.AppointmentOverlap])
    Code -- 300012 DATE_IN_PAST --> E7([throw Error.DateInPast])
    Code -- 300024 SERVICE_SELECTION_INVALID --> E8([throw Error.InvalidServiceSelection])
    Code -- 200013 SERVICE_NOT_FOUND --> E9([throw Error.ServiceNotFound])
    Code -- 200024 BUSINESS_EMPLOYEE_NOT_EXISTS --> E10([throw Error.EmployeeNotFound])
    Code -- 200033 BUSINESS_EMPLOYEE_SUSPENDED --> E11([throw Error.EmployeeSuspended])
    Code -- 300042 EMPLOYEE_LEAVING --> E12([throw Error.EmployeeLeaving])
    Code -- 900001 TRANSACTION_CONFLICT --> E13([throw Error.ConcurrentModification])
    Code -- other --> EX([rethrow])
    Net -- network / other --> EX
```

## Request screen

The main button says **Approve** while nothing is changed and only calls
[Approve appointment request](approve-appointment-request.md). After a change it says **Save and approve** and calls
this use case first, then approves. There is no way to save a change and leave the request pending. When the save works
but the approval fails, the changed request is already in Room, so the screen stays open with the approval's error and
the button says **Approve** again.

The two calls are separate on the backend, so a client gets two pushes: one for the change and one for the approval.

A request whose time is taken (its `conflicts`, see [Get appointment request](get-appointment-request.md)) opens with **Date** and **Time** marked
as errors, the appointment in the way under them and the button disabled until the date, time or employee changes, or
until fewer services make the request end early enough.

| Error of either call | Request screen |
|---|---|
| business or employee date not allowed, `EmployeeLeaving` | error under **Date**, the button disabled until the date, time, employee or services change |
| business or employee time not allowed, `DateInPast`, overlap | error under **Time**, same |
| `InvalidServiceSelection`, `EmployeeNotFound`, `EmployeeSuspended` | message dialog |
| `ServiceNotFound`, `ConcurrentModification` | message dialog, then the request and the services are refreshed |
| `AlreadyApproved`, `AlreadyDeclined`, `RequestNotFound` | error global message, the screen closes |
| other | mapped notification |
