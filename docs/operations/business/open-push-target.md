[← Operations](../README.md)

# Open push target

`OpenPushTarget(target)` → no network call except the best-effort dashboard sync of `SwitchDashboardBusiness` ·
`ObservePushTarget()` → local only · both called from `DashboardViewModel` (mobile app)

Tapping a shown push opens the screen it is about, from a cold start, from the background and while the app is open.
The contract is the backend's `docs/push-notifications.md`: every shown push carries data `type` plus the ids of what
it is about, and `businessId` when it belongs to a business.

`library/notifications` does not depend on features. `MainActivity` (Android, the tapped notification's intent
extras in `onCreate` and `onNewIntent`; `launchMode="singleTop"` so a tap on a running app reaches `onNewIntent`) and
`FirebaseDelegate.userNotificationCenter(_:didReceive:withCompletionHandler:)` (iOS, `userInfo`) pass the push data
to `NotificationBridge.openPush`. Its `PushRouter.open` picks the Koin-bound `OpenedPushHandler` whose `types`
contain the data's `type`; the handler turns the ids into a `PushTarget`, which waits in the in-memory
`PendingPushTarget` (a single value, cleared on logout) until every consumer it needs has handled it. A push with an unknown or
missing `type`, or without the ids its handler needs, keeps no target and just opens the app. Older servers send
no `type`, so their pushes just open the app too.

| `type` | Handler (feature) | `PushTarget` | Tab and screen |
|---|---|---|---|
| `appointment.request_created` | `AppointmentRequestCreatedPushHandler` (appointments) | `AppointmentRequests(businessId)` | the selected tab, pending requests screen |
| `appointment.cancelled_for_deleted_client`, `appointment.employee_reminder` | `AppointmentPushHandler` (appointments) | `Appointment(businessId, appointmentId)` | Home, appointment details |
| `appointment.employee_day_summary` | `AppointmentDaySummaryPushHandler` (appointments) | `AppointmentDay(businessId, date)` | Home, the schedule on `date` (see below) |
| `employee.invitation_redeemed` | `EmployeeJoinedPushHandler` (employees) | `Employee(businessId, employeeId)` | Business, employee details |
| `account.business_data_export_ready` | `BusinessDataExportReadyPushHandler` (business) | `BusinessDataExport(businessId)` | Business, business data export |
| `account.data_export_ready` | `PersonalDataExportReadyPushHandler` (settings) | `PersonalDataExport` | Settings, personal data export |
| `account.deletion_scheduled`, `account.deletion_reminder` | `AccountDeletionPushHandler` (settings) | `AccountDeletion` | Settings, delete account |

The other `type`s (the client's request approved, rejected, appointment cancelled and `appointment.reminder` pushes,
deletion cancelled and the dormancy warnings) have no handler and open the app normally: the business app has no
screen for the user's own bookings as a client.

Each `PushTarget` names the `PushTargetConsumer`s that must handle it (`consumers`): `DASHBOARD` for every target,
plus `SCHEDULE` for `AppointmentDay`. `PendingPushTarget.observe(consumer)` emits the target only to a consumer that
still has to handle it, and `consume(target, consumer)` removes the target once its last consumer has consumed it.
`discard(target)` removes it for every consumer at once. A target that needs another screen (like the day summary)
only declares one more consumer; `OpenPushTarget` needs no change for it.

A day summary is opened in two steps. `OpenPushTarget` consumes it as `DASHBOARD`, switches the business and the
dashboard pushes `DashboardHomeNavigationDestination.Schedule`, which returns the Home stack to its root, the schedule
list. The list reads the day as `SCHEDULE` through
[Observe pushed schedule day](../appointments/observe-pushed-schedule-day.md) for its current business, so the day is
picked once the switch is done, and then consumes it; whichever consumer comes last removes the target.

The dashboard exists only while signed in, so a signed-out app shows sign-in as usual. `DashboardViewModel` collects
`ObservePushTarget` (`observe(DASHBOARD)`) and calls `OpenPushTarget`, which first consumes the target as `DASHBOARD`
(only that target, so a newer tap is kept). A target with a business checks the user's cached businesses: one the user
no longer has throws `Error.BusinessUnavailable`, and the dashboard stays where it is; a business other than the
dashboard business is switched to through `SwitchDashboardBusiness`. When opening fails for any reason, the target is
discarded for every consumer, so a day summary never waits for the schedule and later moves it to an old date. The ViewModel then selects the target's tab (pending
requests open on whichever tab is selected, pushed onto the stack that tab shows) and pushes a
`DashboardHomeNavigationDestination`. Each screen loads its own data from Room first, then refreshes (employee details
always refresh when opened, see [Get employee](../employees/get-employee.md)), and handles a 404 for something
removed in the meantime.

```mermaid
flowchart TD
    Tap([push tapped]) --> Bridge[NotificationBridge.openPush data]
    Bridge --> Router{PushRouter.open<br/>OpenedPushHandler for type?}
    Router -- none --> App([app opens normally])
    Router -- handler --> Ids{ids in data<br/>are Uuids?}
    Ids -- no --> App
    Ids -- yes --> Pending[(PendingPushTarget.open target<br/>in memory, cleared on logout)]
    Pending --> Observe[DashboardViewModel<br/>ObservePushTarget<br/>observe DASHBOARD]
    Observe --> Consume[OpenPushTarget<br/>consume target, DASHBOARD<br/>removed once no consumer is left]
    Consume --> HasBusiness{target has businessId?}
    HasBusiness -- no --> Show
    HasBusiness -- yes --> Member{observeUserBusinessInfoInDb<br/>user has the business?}
    Member -- no --> Unavailable[throw Error.BusinessUnavailable]
    Member -- yes --> Current{dashboardId == businessId?}
    Current -- yes --> Show
    Current -- no --> Switch[SwitchDashboardBusiness businessId]
    Switch -- throws --> Failed([PendingPushTarget.discard target<br/>rethrow, dashboard stays as it is])
    Unavailable --> Failed
    Switch -- done --> Show[select target tab, if any<br/>push DashboardHomeNavigationDestination]
```
