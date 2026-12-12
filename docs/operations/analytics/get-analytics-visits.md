[← Operations](../README.md)

# Get analytics visits

`GetAnalyticsVisits.flow(businessId)` → local only (Room `analytics_visit`, `analytics_scheduled_client`,
`analytics_visit_sync`) · `GetAnalyticsVisits.refresh(businessId, force)` →
`GET /api/appointments/analytics/{businessId}/visits?since` · bound by `analyticsDomainModule()`; the client figures
([Get analytics clients](get-analytics-clients.md)) build on it

`flow` emits every stored visit of the business (completed and missed, by client id, without names), the clients
with a scheduled appointment that has not started, and whether the visits were ever downloaded (a sync row exists).

`refresh` downloads at most once per 10 minutes unless `force` (pull to refresh). The first download sends no
token and gets the full history. Later downloads send the stored token as `since`; the server then answers either
the full history (`full`: the token is older than 7 days, from another business or scope, or clients were merged
since) or only the visits from `visitsFrom` on. A refused token (422 `ANALYTICS_SYNC_TOKEN_INVALID`) is dropped and
the full history downloaded again, once. The answer replaces the stored visits in one transaction, together with
the scheduled clients and the new token.

```mermaid
flowchart TD
    Flow([flow businessId]) --> Combine{{combine}}
    Combine --> Visits[(AnalyticsVisitDao.observeVisits<br/>analytics_visit)]
    Combine --> Scheduled[(AnalyticsVisitDao.observeScheduledClientIds<br/>analytics_scheduled_client)]
    Combine --> SyncFlow[(AnalyticsVisitDao.observeSync<br/>analytics_visit_sync)]
    Visits --> Emit([emit AnalyticsVisits visits, scheduledClientIds,<br/>isSynced = sync row exists])
    Scheduled --> Emit
    SyncFlow --> Emit

    Refresh([refresh businessId, force]) --> Sync[(AnalyticsVisitDao.getSync)]
    Sync --> Due{no sync row, force,<br/>or fetched 10+ min ago?}
    Due -- no --> Skip([skip])
    Due -- yes --> Fetch[GET /api/appointments/analytics/businessId/visits<br/>since = stored token, none the first time]
    Fetch -- 422 ANALYTICS_SYNC_TOKEN_INVALID 300039, a token was sent --> Full[GET ... /visits without since]
    Full --> Map
    Fetch -- 403 ANALYTICS_ACCESS_DENIED 300038 --> Denied([throw GetAnalyticsVisits.Error.AccessDenied])
    Fetch -- 403 BUSINESS_EMPLOYEE_ACCESS_SUSPENDED 200034 --> Suspended([throw Error.BusinessAccessSuspended])
    Fetch -- other error --> Rethrow([rethrow; stored visits kept])
    Fetch -- 200 --> Map[dates = running sum of each client's day deltas from 1970-01-01,<br/>employee = employeeIds at the index,<br/>prices to cents by currency and scale]
    Map --> IsFull{full?}
    IsFull -- yes --> ReplaceAll[(AnalyticsVisitDao.replaceVisits from = null:<br/>delete every visit of the business)]
    IsFull -- no --> ReplaceFrom[(AnalyticsVisitDao.replaceVisits from = visitsFrom:<br/>delete the visits from that date on)]
    ReplaceAll --> Insert[(in the same transaction: insert the visits,<br/>replace the scheduled clients and the sync row<br/>syncToken, fetchedAt = now)]
    ReplaceFrom --> Insert
    Insert --> Done([done])
```
