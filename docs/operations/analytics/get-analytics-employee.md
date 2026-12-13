[← Operations](../README.md)

# Get analytics employee

`GetAnalyticsEmployee.flow(businessId, employeeId)` → local only (combines `ObserveAnalyticsPeriod.flow`,
`GetAnalyticsReport.flow`, `GetAnalyticsTeam.flow`, `GetAnalyticsClients.flow`) ·
`GetAnalyticsEmployee.refresh(businessId, period, force)` → the report and visit refreshes in parallel ·
bound by `analyticsDomainModule()`; read by the owner's Employee screen (opened from Team)

`flow` follows the selected period. For each period it emits one `AnalyticsEmployeeOverview`:

- `report`: the figures of the person's own appointments (`AnalyticsScope.Employee`);
- `team`: the whole team of the period, for the person's share of the revenue and the team averages;
- `clients`: the person's client figures, with the clients whose first visit was with them as the new clients;
  synced once the visits are synced;
- `isSynced`: the report, the team and the clients are all synced.

`refresh` runs both refreshes to the end, even when one of them fails, then throws the first failure. The team reads
the same days as the report, so `GetAnalyticsReport.refresh` brings both. An access denied from either becomes
`GetAnalyticsEmployee.Error.AccessDenied`.

```mermaid
flowchart TD
    Flow([flow businessId, employeeId]) --> Period[(ObserveAnalyticsPeriod.flow<br/>selected period, distinct)]
    Period --> Combine{{combine per period}}
    Combine --> Report[(GetAnalyticsReport.flow<br/>period, employee scope)]
    Combine --> Team[(GetAnalyticsTeam.flow<br/>period, whole team)]
    Combine --> Clients[(GetAnalyticsClients.flow<br/>period, employee scope)]
    Clients --> New[new = first visits,<br/>synced when the visits are]
    Report --> Emit([emit AnalyticsEmployeeOverview report, team, clients])
    Team --> Emit
    New --> Emit

    Refresh([refresh businessId, period, force]) --> Parallel{{in parallel, each to the end}}
    Parallel --> RReport[GetAnalyticsReport.refresh period, force<br/>days of the period and the one before]
    Parallel --> RVisits[GetAnalyticsClients.refresh force]
    RReport --> Failed{any failure?}
    RVisits --> Failed
    Failed -- none --> Done([done; flow emits the stored data])
    Failed -- AccessDenied of report or clients --> Denied([throw GetAnalyticsEmployee.Error.AccessDenied])
    Failed -- other --> Rethrow([rethrow the first failure])
```
