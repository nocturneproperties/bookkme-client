[← Operations](../README.md)

# Get assigned appointment requests

`GetAssignedAppointmentRequests.flow(businessId)` / `.refresh(businessId)` / `.loadMore(businessId, cursor)` (a
`PagedSource<Uuid, AppointmentRequest>` keyed by the business id) →
`GET /api/appointments/request/history/{businessId}?employeeId=&status=PENDING&order=SOONEST_FIRST[&cursor=]`
· called from `AppointmentListViewModel` (request count), `AppointmentRequestViewModel` (requests list, paged) and
`AppointmentRequestCreatedPushHandler` (`refresh` when a new request push arrives, mobile app)

The request history route returns one page (`AppointmentRequestPage`: `data`, `nextCursor`, default 50 rows) of the
business's requests. The filters ask for the `PENDING` ones the caller is booked to serve, earliest first: the
`employeeId` is the signed-in user's `Business.employeeId` from `ObserveUserBusinessesChanges`, and a dashboard
business without one is an `Error.InvalidApplicationState`. The route needs the appointments `view` permission
and answers 404 without it, which reaches the callers as a mapped error (`AppointmentListViewModel` ignores it,
`AppointmentRequestViewModel` shows it). `appointment_request` therefore only holds requests assigned to the
signed-in user, and the stale-row cleanup below cannot remove anything else. `flow()` still filters to `PENDING`
and sorts by `date`, so a row whose status changed locally drops out at once.

`refresh` reads the first page and replaces the cache with it, so rows of later pages loaded before are dropped
until the list scrolls to them again. `loadMore` reads the page after the given cursor and adds it to the cache.
The use case keeps no paging state: the cursor comes from the `ListPager` of the screen (designsystem
`convenience`, created with `listPager(listState, notifications, source)`), which keeps the business id it loaded
the first page for together with the `nextCursor` of the last page in memory, and offers the next page only while
there is one. The server rejecting the cursor (`PAGE_CURSOR_INVALID` 900004) restarts from the first page
through `refresh`, whose page carries the cursor the pager continues from (`fetchPageOrRestart` and `Page` in
`core/domain/pagination`).

## New request pushes

An `appointment.request_created` push that arrives while the app is open reloads the requests of its `businessId`, so
the request count and the list update through `flow()` without a pull to refresh. `NotificationBridge.receivePush`
gets the push from `FCMService.onMessageReceived` (Android) and from
`FirebaseDelegate.userNotificationCenter(_:willPresent:withCompletionHandler:)` (iOS, which shows the push itself), and
`PushRouter` hands its data to `AppointmentRequestCreatedPushHandler`. The handler launches `refresh` in the
application scope one second after the last push of that business, so pushes that arrive together cause one request; a
new push also cancels a reload that is still running and starts the wait again. Each business has its own wait. A push
without a valid `businessId` reloads nothing, and a failed reload is only logged.

The system shows the push itself while the app is in the background and does not call the app, so nothing is reloaded
then.

## Requests whose time is taken

A pending request does not hold its time, so an appointment can be booked over it, or closer to it than the break
between appointments. The backend sends those scheduled appointments in the request's `conflicts` (field 16); an empty
list means the time is free, and two pending requests at the same time are not a conflict. `AppointmentRequestCache`
saves the conflicting appointments, the requests and the links between them (`appointment_request_conflict`), and puts
the conflicts back on each request when it is read, so they are there offline too.

The requests screen lists all requests together, soonest first, and marks the blocked ones.
`AppointmentRequest.blocker(breakTime, timeZone)` names the appointment to show: one at the same time first, otherwise
the earliest one within the break. It reads the stored appointments, so a request is free again as soon as the
appointment was cancelled, moved or given to another employee on this device. The break comes from the appointment
settings, which `AppointmentRequestViewModel` refreshes when it loads the list.

```mermaid
flowchart TD
    F([flow businessId]) --> Obs[(AppointmentRequestCache.observe<br/>appointmentRequestDao.observeForBusiness<br/>+ appointmentRequestConflictDao.observeForBusiness)]
    Obs --> Filt1[filter PENDING, sortBy date] --> FR([emit List])

    P([push appointment.request_created]) --> PId{businessId<br/>is a Uuid?}
    PId -- no --> PIgnore([ignored])
    PId -- yes --> Wait[application scope<br/>wait 1 s, restarted by the next push<br/>of the business]
    Wait --> R

    R([refresh businessId]) --> Emp[ObserveUserBusinessesChanges<br/>employeeId of businessId]
    Emp -- none --> Inv([throw Error.InvalidApplicationState])
    Emp --> Net[AppointmentRequestDataSource.getAssignedAppointmentRequests cursor = null<br/>GET /api/appointments/request/history/businessId<br/>?employeeId&status=PENDING&order=SOONEST_FIRST]
    Net --> Ids[(getAppointmentRequestIdsInDb businessId)]
    Ids --> Stale{ids not in first page?}
    Stale -- yes --> Del[(deleteAppointmentRequestsInDb staleIds<br/>chunked, cascades snapshots)]
    Stale -- no --> Save
    Del --> Save[(AppointmentRequestCache.save<br/>saveAppointmentsInDB conflicts<br/>saveAppointmentRequestsInDB<br/>replaceConflictsInDb)]
    Save --> Mark[saveLastSyncedAt businessId]
    Mark --> RR([return Page])

    M([loadMore businessId, cursor]) --> Emp2[ObserveUserBusinessesChanges<br/>employeeId of businessId]
    Emp2 --> Net2[getAssignedAppointmentRequests cursor<br/>GET .../request/history/businessId?cursor&employeeId&status=PENDING&order=SOONEST_FIRST]
    Net2 -- 422 PAGE_CURSOR_INVALID 900004 --> R
    Net2 --> Save2[(AppointmentRequestCache.save<br/>no stale cleanup)]
    Save2 --> MR([return Page])
```
