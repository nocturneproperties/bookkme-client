[← Operations](../README.md)

# Get analytics overview

`GetAnalyticsOverview.flow(businessId)` → local only (combines `ObserveAnalyticsPeriod.flow`, `GetAnalyticsViewer`,
`GetAnalyticsReport.flow`, `GetAnalyticsTeam.flow`, `GetAnalyticsClients.flow`, `GetAnalyticsClientCounts.flow`) ·
`GetAnalyticsOverview.refresh(businessId, period, force)` → the report, visit and client count refreshes in parallel ·
bound by `analyticsDomainModule()`; read by the Analytics screen

`flow` resolves the viewer once and follows the selected period. For each period it emits one `AnalyticsOverview`:

- `report`: the figures of the business for the owner, of their own appointments for anyone else;
- `team`: the owner's team, `null` for anyone else;
- `clients`: the client figures of the same scope, and the period's new clients: for the owner the clients added
  online plus those added by the team (`GetAnalyticsClientCounts`), for anyone else the clients whose first visit was
  with them. The clients are synced once the visits are synced and, for the owner, the period's client counts were
  fetched;
- `isSynced`: the report, the team (when there is one) and the clients are all synced.

`refresh` resolves the viewer and runs every refresh to the end, even when one of them fails, then throws the first
failure. An access denied from any of them becomes `GetAnalyticsOverview.Error.AccessDenied`.

```mermaid
flowchart TD
    Flow([flow businessId]) --> Viewer[GetAnalyticsViewer<br/>Room business + profile]
    Flow --> Period[(ObserveAnalyticsPeriod.flow<br/>selected period, distinct)]
    Viewer --> Combine{{combine per period}}
    Period --> Combine
    Combine --> Report[(GetAnalyticsReport.flow<br/>period, viewer scope)]
    Combine --> Owner{owner?}
    Owner -- yes --> Team[(GetAnalyticsTeam.flow)]
    Owner -- yes --> Counts[(GetAnalyticsClientCounts.flow<br/>Room analytics_client_counts)]
    Owner -- no --> NoTeam[team = null, counts = null]
    Combine --> Clients[(GetAnalyticsClients.flow<br/>period, viewer scope)]
    Report --> New{owner?}
    Team --> New
    Counts --> New
    NoTeam --> New
    Clients --> New
    New -- yes --> OwnerNew[new = newOnline + newByTeam,<br/>unsynced while counts are null]
    New -- no --> EmployeeNew[new = first visits]
    OwnerNew --> Emit([emit AnalyticsOverview report, team, clients])
    EmployeeNew --> Emit

    Refresh([refresh businessId, period, force]) --> RViewer[GetAnalyticsViewer]
    RViewer --> Parallel{{in parallel, each to the end}}
    Parallel --> RReport[GetAnalyticsReport.refresh period, force]
    Parallel --> RVisits[GetAnalyticsClients.refresh force]
    Parallel --> ROwner{owner?}
    ROwner -- yes --> RCounts[GetAnalyticsClientCounts.refresh period, force]
    RReport --> Failed{any failure?}
    RVisits --> Failed
    RCounts --> Failed
    ROwner -- no --> Failed
    Failed -- none --> Done([done; flow emits the stored data])
    Failed -- AccessDenied of report, clients or counts --> Denied([throw GetAnalyticsOverview.Error.AccessDenied])
    Failed -- other --> Rethrow([rethrow the first failure])
```
