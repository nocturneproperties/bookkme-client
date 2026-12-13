[← Operations](../README.md)

# Get analytics report

`GetAnalyticsReport.flow(businessId, period, scope)` → local only (combines `GetAnalyticsDays.flow`,
`GetAppointmentSettings.flow`, `GetEmployees.flow`, `GetBusinessServices.flow`, `ObserveUserBusinessesChanges`) ·
`GetAnalyticsReport.refresh(businessId, period, force)` → `GetAnalyticsDays.refresh` for the period and the one
before it · bound by `analyticsDomainModule()`; read by the Analytics and person's analytics screens

`flow` reads the stored days from the start of the period before to the end of the period, so every figure has
something to compare with. The scope is the whole business (`AnalyticsScope.Business`) or one person
(`AnalyticsScope.Employee`); a person's figures count only their own rows.

- **Totals** for the period and the period before: completed, cancelled, no-shows, unresolved, scheduled, earned,
  lost, money added during visits, online bookings, cancellations less than 24 hours before, and the merged
  booked-ahead buckets (their median: the bucket holding the (n + 1) / 2-th booking).
- **Working time** is computed on the phone: each person's schedule intersected with the business's
  appointment-settings schedule, per day of the period, a shift counted on the day it starts. Current schedules are
  used for every day. The business scope adds up every person who is not suspended. `null` while a schedule is not
  cached.
- **Booked ahead** (today's `fromNow` plus the scheduled value and count of later days) and **free time left** only
  while the period has not ended.
- **Requests** only when every day of the period has request data (the backend keeps it for 60 days); `expired` is
  `null` while requests are approved automatically.
- **Services** by revenue, with the services that nobody booked (for a person: only the services they provide).
- **Appointments by weekday** count everything that was not cancelled.

The currency comes from the stored rows, else from the business (Room `business`), so a period without appointments
has figures of zero. `figures` is `null` only while there is no row and the business is not stored. `isSynced` is
`true` once every day of both periods has been fetched. `isRefreshable` is `false` once every day of both periods
is final (fetched more than 8 days after it), so a forced `refresh` would fetch nothing; the Analytics screen then
hides its refresh button.

```mermaid
flowchart TD
    Flow([flow businessId, period, scope]) --> Combine{{combine}}
    Combine --> Days[(GetAnalyticsDays.flow<br/>previous.start..period.end)]
    Combine --> Settings[(GetAppointmentSettings.flow<br/>Room appointment_settings: schedule, time zone)]
    Combine --> Employees[(GetEmployees.flow<br/>Room employee, filtered by businessId)]
    Combine --> Services[(GetBusinessServices.flow<br/>Room service)]
    Combine --> Business[(ObserveUserBusinessesChanges<br/>Room business: currency)]
    Days --> Snapshot[AnalyticsSnapshot: today and now in the business time zone<br/>isRefreshable = a day of both periods not fetched or not final]
    Settings --> Snapshot
    Employees --> Snapshot
    Business --> Snapshot
    Services --> Figures
    Snapshot --> Currency{currency of the first row,<br/>else of the business?}
    Currency -- none --> Empty([emit AnalyticsReport isSynced, figures = null, isRefreshable])
    Currency -- found --> Figures[totals for scope: current and previous<br/>working time = schedules ∩ business schedule<br/>booked ahead and free time while not finished<br/>requests if every day has request data<br/>services, not booked, by weekday]
    Figures --> Emit([emit AnalyticsReport isSynced, figures, isRefreshable])

    Refresh([refresh businessId, period, force]) --> Fetch[GetAnalyticsDays.refresh<br/>previous.start..period.end, force]
    Fetch -- GetAnalyticsDays.Error.AccessDenied --> Denied([throw GetAnalyticsReport.Error.AccessDenied])
    Fetch -- other error --> Rethrow([rethrow])
    Fetch -- ok --> Done([done; flow emits the stored days])
```
