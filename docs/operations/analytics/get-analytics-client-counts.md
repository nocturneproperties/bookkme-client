[← Operations](../README.md)

# Get analytics client counts

`GetAnalyticsClientCounts.flow(businessId, period)` → local only: Room `analytics_client_counts` ·
`GetAnalyticsClientCounts.refresh(businessId, period, force)` →
`GET /api/business/{businessId}/analytics/clients?from=&to=` · bound by `analyticsDomainModule()`

The business service's client counts for the Clients screen, which only the owner can read: the clients created in
the period who have a BookkMe account (`newOnline`: booked online, or added by the team and taken over by an account
since) and who don't (`newByTeam`: added by the team or imported), and every current client of the business with and
without an account (`withAccount`, `withoutAccount`, whatever the period). Clients deleted for inactivity or erased
are not counted. `from` and `to` are the period's first and last local day in the business's time zone, both
inclusive.

`flow` emits the row stored for the business and period, or `null` while the period was never fetched. `refresh`
fetches at most once per 10 minutes per period unless forced (pull to refresh), and replaces the period's row with
the answer and the time of the fetch. A failed fetch keeps the stored row.

```mermaid
flowchart TD
    Flow([flow businessId, period]) --> Obs[(analyticsClientCountsDao.observeCounts<br/>businessId, period.start, period.end)]
    Obs -- row --> Emit([emit AnalyticsClientCounts])
    Obs -- no row --> EmitNull([emit null])

    Refresh([refresh businessId, period, force]) --> Read[(getClientCountsFetchedAtInDb<br/>businessId, period.start, period.end)]
    Read --> Due{force, never fetched,<br/>or fetched 10 minutes ago or more?}
    Due -- no --> Skip([return])
    Due -- yes --> Fetch[AnalyticsClientCountsDataSource.fetchClientCounts<br/>GET /api/business/businessId/analytics/clients?from=period.start&to=period.end]
    Fetch -- 2xx ClientAnalytics --> Save[(replaceCounts: the period's row<br/>with the counts and fetchedAt = now)]
    Save --> Done([done])
    Fetch -- 403 BUSINESS_ANALYTICS_ACCESS_DENIED 200061 --> Denied([throw GetAnalyticsClientCounts.Error.AccessDenied])
    Fetch -- other error --> Rethrow([rethrow, the stored row stays])
```
