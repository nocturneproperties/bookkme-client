[← Local database ER diagrams](README.md)

# Analytics

The per-day totals the business app's Analytics screens add up for any period, offline. Written by
`CommonAnalyticsDayDataSource` (`feature/analytics/data`) from `GET /api/appointments/analytics/{businessId}/days`
([Get analytics days](../operations/analytics/get-analytics-days.md)). `BusinessDatabase` only: the DAO
(`analyticsDayDao`) is in `BusinessDaos` alone.

`analytics_day` holds one row per business, employee and local day (in the business time zone) that has an
appointment or a request; the owner gets every employee's rows, an employee only their own. Amounts are in cents
(`Money`), converted from the response's unscaled amounts and scale, with the business currency on every row.
`fromNow_*` is set on today's row only. `requests_created` counts the requests sent that day and `requests_expired`
the requests the backend's hourly job cancelled that day because their time passed unanswered (backend
nocturneproperties/bookkme#258). Every figure is counted on the day it happened, so a row stops
changing once the backend's 7-day edit window for appointments has passed. `requests_*` is null on days older than
60 days, whose requests the backend has deleted. Its collections are two child tables with a composite `CASCADE` foreign key to the day row:
`analytics_day_bucket` holds the histograms by `kind` (`LEAD_TIME_DAYS`, `COMPLETED_BY_HOUR`) and `analytics_day_service` the completed
visits and revenue per service.

`analytics_synced_day` records every day of a fetched range, rows or not, so a day without bookings is known to be
empty rather than never fetched. `fetchedAt` decides when the day is fetched again: never once it was fetched more
than 8 days after the day, both dates in the business time zone (the 7-day edit window plus a day: the day is final,
which is computed when refreshing, not stored), otherwise at most once per 10 minutes on automatic refreshes; `hasRequestData` is false for a day fetched when it was already older than 60 days, or whose rows
came without request totals.

A refresh replaces a fetched range in one transaction (`replaceRange`): it deletes the range's day rows (children
cascade) and synced days, then inserts the fresh ones, so a row the backend no longer returns does not outlive it.

```mermaid
erDiagram
    ANALYTICS_DAY ||--o{ ANALYTICS_DAY_BUCKET : "has (CASCADE)"
    ANALYTICS_DAY ||--o{ ANALYTICS_DAY_SERVICE : "has (CASCADE)"

    ANALYTICS_DAY {
        uuid businessId PK "logical FK -> business.id"
        uuid employeeId PK "logical FK -> employee.id"
        string day PK "LocalDate ISO, business time zone"
        int completed
        int cancelled
        int noShow
        int unresolved
        int scheduled
        string currency "ISO 4217, same on every row of a business"
        long earned "cents"
        long lost "cents"
        long scheduledValue "cents"
        long upsellValue "cents"
        int upsellVisits
        int bookedMinutes
        int onlineCount
        int lastMinuteCancellations
        int fromNow_bookedMinutes "nullable; today only"
        long fromNow_scheduledValue "nullable; cents"
        int fromNow_scheduled "nullable"
        int requests_created "nullable; null when older than 60 days"
        int requests_expired "nullable; cancelled unanswered that day"
    }

    ANALYTICS_DAY_BUCKET {
        uuid businessId PK,FK
        uuid employeeId PK,FK
        string day PK,FK
        string kind PK "LEAD_TIME_DAYS, COMPLETED_BY_HOUR"
        int start PK "bucket start: days, hour or minutes"
        int count
    }

    ANALYTICS_DAY_SERVICE {
        uuid businessId PK,FK
        uuid employeeId PK,FK
        string day PK,FK
        uuid serviceId PK "logical FK -> service.id"
        int completed
        long revenue "cents"
    }

    ANALYTICS_SYNCED_DAY {
        uuid businessId PK "logical FK -> business.id"
        string day PK "LocalDate ISO"
        long fetchedAt "Instant, epoch millis; final once more than 8 days after day"
        bool hasRequestData
    }
```
