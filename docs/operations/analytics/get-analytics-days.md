[← Operations](../README.md)

# Get analytics days

`GetAnalyticsDays.flow(businessId, from, to)` → local only (Room `analytics_day` with its bucket and service tables,
`analytics_synced_day`) · `GetAnalyticsDays.refresh(businessId, from, to, force)` →
`GET /api/appointments/analytics/{businessId}/days?from&to` · bound by `analyticsDomainModule()`; the analytics
figures (#255 step 3) build on it

`flow` emits the stored per-day rows of the range (one per employee and day with an appointment or a request) and
the range's synced days, which tell the figures which days were fetched at all and which have request data.

`refresh` fetches only what may have changed. A day is skipped when it is final: its `fetchedAt` falls more than 8
days after the day, both in the business time zone (the backend's 7-day edit window for appointments plus a day; every
figure on a row is counted on the day it happened, so nothing changes after that). Finality is computed from
`fetchedAt`, not stored. A day is also skipped, unless `force` (pull to refresh), when it was
fetched less than 10 minutes ago. Every other day, including every day never fetched and every day from 8 days ago
on, is fetched as one span from the first to the last of them, split into requests of at most 92 days (the backend's
limit), one after another. Final days inside the span are fetched again and stay final.
Each response replaces its whole range in one transaction and marks every day of it synced, rows or not, so a
failed request keeps the ranges saved before it. Today comes from the injected `Clock` in the time zone of the
business's cached appointment settings, or the device's while they are not cached.

```mermaid
flowchart TD
    Flow([flow businessId, from, to]) --> Combine{{combine}}
    Combine --> Days[(AnalyticsDayDao.observeDays<br/>analytics_day + bucket + service)]
    Combine --> SyncedFlow[(AnalyticsDayDao.observeSyncedDays<br/>analytics_synced_day)]
    Days --> Emit([emit AnalyticsDays days, syncedDays])
    SyncedFlow --> Emit

    Refresh([refresh businessId, from, to, force]) --> Zone[(GetAppointmentSettings.flow first<br/>time zone, else device)]
    Zone --> Today[today = clock.now in time zone]
    Today --> Synced[(AnalyticsDayDao.getSyncedDays from..to)]
    Synced --> Pick{for each day: never synced,<br/>or fetchedAt not more than 8 days after the day<br/>and force or fetched 10+ min ago?}
    Pick -- no --> Skip([skip the day])
    Pick -- yes --> Runs[span from the first to the last of them,<br/>split into ranges of at most 92 days]
    Runs --> Fetch[GET /api/appointments/analytics/businessId/days<br/>from, to of one range]
    Fetch -- 403 ANALYTICS_ACCESS_DENIED 300038 --> Denied([throw GetAnalyticsDays.Error.AccessDenied])
    Fetch -- 403 BUSINESS_EMPLOYEE_ACCESS_SUSPENDED 200034 --> Suspended([throw Error.BusinessAccessSuspended])
    Fetch -- other error --> Rethrow([rethrow; earlier ranges stay saved])
    Fetch -- 200 --> Map[amounts to cents by the response's currency and scale]
    Map --> Mark[synced day for every day of the range:<br/>hasRequestData = rows carry request totals,<br/>or no rows and not older than today - 60<br/>fetchedAt = now]
    Mark --> Replace[(AnalyticsDayDao.replaceRange in one transaction:<br/>delete the range's days, children cascade,<br/>and synced days, insert the fresh ones)]
    Replace --> Next{more ranges?}
    Next -- yes --> Fetch
    Next -- no --> Done([done])
```
