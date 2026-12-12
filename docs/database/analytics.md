[← Local database ER diagrams](README.md)

# Analytics

The per-day totals and client visits the business app's Analytics screens add up for any period, offline.
`BusinessDatabase` only: the four DAOs (`analyticsDayDao`, `analyticsVisitDao`, `analyticsClientNameDao`,
`analyticsClientCountsDao`) are in `BusinessDaos` alone.

## Day totals

Written by `CommonAnalyticsDayDataSource` (`feature/analytics/data`) from
`GET /api/appointments/analytics/{businessId}/days` ([Get analytics days](../operations/analytics/get-analytics-days.md)).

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

## Client visits

Written by `CommonAnalyticsVisitDataSource` (`feature/analytics/data`) from
`GET /api/appointments/analytics/{businessId}/visits` ([Get analytics visits](../operations/analytics/get-analytics-visits.md)).

`analytics_visit` holds one row per completed or missed visit, without names: the client's id, the visit's local
date in the business time zone (decoded from the response's per-client day deltas), the employee, the status, the
final price in cents with the business currency, and whether the visit was linked to a client account. The owner gets
every visit of the business, an employee only their own. Erased clients stay by id. Rows have a generated `id`, since
a client can have two visits on one day. `analytics_scheduled_client` holds the clients with a scheduled appointment
that has not started, which keeps them out of the lost clients. `analytics_visit_sync` holds one row per business:
the `syncToken` sent as `since` on the next download and `fetchedAt`, which limits automatic downloads to one per
10 minutes; a business without the row was never downloaded.

A download replaces in one transaction (`replaceVisits`): every visit of the business when the response is `full`,
otherwise the visits from the response's `visitsFrom` on (8 days before the token's date, or earlier), which the
response holds again; older visits can no longer change. The scheduled clients and the sync row are replaced every
time.

## Client names

Written by `CommonAnalyticsClientNameDataSource` (`feature/analytics/data`) from
`POST /api/business/{businessId}/clients/bulk` ([Get analytics lost clients](../operations/analytics/get-analytics-lost-clients.md)).

The visits carry no names. A name is read from the cached `client` table first; `analytics_client_name` holds the
names of the clients that table does not have. Only ids without a name in either table are asked for, at most 100 per
request, so a stored name or removed mark is never asked for again (a renamed client keeps the stored name unless the
`client` cache has them). It is a table of its own because the clients list refresh deletes every cached `client` row that is not on
its first page. A row with a `name` is a current client of the business; a row without one is an id the answer left
out (a deleted or erased client), which lists leave out and figures still count. Rows are written in one transaction
per request (`replaceNames`). When the server refuses the read (404: the caller can no longer view the
business's clients), nothing is stored and those clients are shown without names.

## Client counts

Written by `CommonAnalyticsClientCountsDataSource` (`feature/analytics/data`) from
`GET /api/business/{businessId}/analytics/clients?from=&to=` ([Get analytics client counts](../operations/analytics/get-analytics-client-counts.md)),
which only the owner can read.

`analytics_client_counts` holds one row per business and period (`periodStart`, `periodEnd`: the period's first and
last local day): the clients created in the period with an account (`newOnline`) and without one (`newByTeam`), and
every current client of the business with and without an account (`withAccount`, `withoutAccount`, the same for any
period). `fetchedAt` limits automatic refreshes of the period to one per 10 minutes. A fetch replaces the period's row
in one transaction (`replaceCounts`).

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

    ANALYTICS_VISIT {
        long id PK "autoGenerate"
        uuid businessId "logical FK -> business.id; indexed with day"
        uuid clientId "logical FK -> client.id; erased clients kept"
        string day "LocalDate ISO, business time zone"
        uuid employeeId "logical FK -> employee.id"
        string status "COMPLETED, NO_SHOW (an AnalyticsVisitStatus name)"
        string currency "ISO 4217"
        long finalPrice "cents"
        bool hasAccount "linked to a client account"
    }

    ANALYTICS_SCHEDULED_CLIENT {
        uuid businessId PK "logical FK -> business.id"
        uuid clientId PK "logical FK -> client.id"
    }

    ANALYTICS_VISIT_SYNC {
        uuid businessId PK "logical FK -> business.id"
        string syncToken "sent as since"
        long fetchedAt "Instant, epoch millis; 10-minute throttle"
    }

    ANALYTICS_CLIENT_COUNTS {
        uuid businessId PK "logical FK -> business.id"
        string periodStart PK "LocalDate ISO"
        string periodEnd PK "LocalDate ISO"
        int newOnline "created in the period, with an account"
        int newByTeam "created in the period, without an account"
        int withAccount "every current client, any period"
        int withoutAccount "every current client, any period"
        long fetchedAt "Instant, epoch millis; 10-minute throttle"
    }

    ANALYTICS_CLIENT_NAME {
        uuid businessId PK "logical FK -> business.id"
        uuid clientId PK "logical FK -> client.id"
        string name "nullable; null: left out of the answer (deleted or erased)"
        string lastName "nullable"
    }
```
