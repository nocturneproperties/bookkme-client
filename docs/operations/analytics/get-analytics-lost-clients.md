[← Operations](../README.md)

# Get analytics lost clients

`GetAnalyticsLostClients.flow(query)` → local only: `GetAnalyticsVisits.flow` (Room), the business's time zone from
`GetAppointmentSettings.flow` and the names from `ObserveCachedClients` (Room `client`) and Room
`analytics_client_name` · `GetAnalyticsLostClients.refresh(query)` →
`POST /api/business/{businessId}/clients/bulk` for the lost clients without a name · bound by `analyticsDomainModule()`

The query is the business, the period and the scope (the whole business or one employee's visits). The list holds
the clients the period's **Lost** figure counts ([Get analytics clients](get-analytics-clients.md)): lost on the 91st
day after a completed visit with no completed visit in between, on a day of the period up to today, and, when it was
their last visit, only without a scheduled appointment. Each client is listed once, with the visit they lapsed after
as the last visit (the latest such visit when they lapsed twice in the period) and their completed visits up to it,
ordered by that visit, most recent first, then by id. The list is computed on the device and not paged.

`flow` emits the whole list with the names known so far (`null` while unknown), without removed clients. A name comes
from the cached client list first, then from `analytics_client_name`. `refresh` asks only for the lost clients with
neither, in requests of at most 100 ids, so a name is fetched once. The answer holds the current clients of the
business; an id it leaves out is a deleted or erased client, stored as removed: left out of the list, still counted in
every figure. A 404 means the caller can no longer view the business's clients: no further request is sent and those
clients stay without names; the next `refresh` asks again.

```mermaid
flowchart TD
    Flow([flow query]) --> Combine{{combine}}
    Combine --> Lost[lost clients:<br/>GetAnalyticsVisits.flow + time zone<br/>AnalyticsClientCalculation.lostClients period]
    Combine --> Names[names: Room analytics_client_name,<br/>overridden by ObserveCachedClients businessId]
    Lost --> Name[each client: Named → name,<br/>Removed → left out, unknown → name null]
    Names --> Name
    Name --> Emit([emit List AnalyticsLostClient])

    Refresh([refresh query]) --> Read[lost clients and names, first emission]
    Read --> Missing[ids without a name or removed mark,<br/>in chunks of at most 100]
    Missing -- none left --> Done([done])
    Missing --> Bulk[AnalyticsClientNameDataSource.fetchClientNames<br/>POST /api/business/businessId/clients/bulk, body ids]
    Bulk -- 2xx clients --> Save[(replaceNames: answered → name,<br/>left out → removed, one transaction)]
    Save --> Missing
    Bulk -- 404 Error.NotFound --> Done
    Bulk -- other error --> Rethrow([rethrow])
```
