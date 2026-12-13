[← Operations](../README.md)

# Get analytics client details

`GetAnalyticsClientDetails.flow(businessId, employeeId)` → local only (combines `ObserveAnalyticsPeriod.flow`,
`GetAnalyticsViewer`, `GetAnalyticsReport.flow`, `GetAnalyticsClients.flow`, `GetAnalyticsClientCounts.flow`,
`GetAnalyticsLostClients.flow`, the analytics client names) ·
`GetAnalyticsClientDetails.refresh(businessId, employeeId, period, force)` → the report, visit, name and client count
refreshes in parallel · bound by `analyticsDomainModule()`; read by the Clients screen

The scope is the given employee's (the owner opening Clients from an employee's screen), else the viewer's: the business
for the owner, their own for anyone else. `flow` follows the selected period. For each period it emits one
`AnalyticsClientDetails`:

- `report`: the appointment figures of the scope (busiest hours, how far ahead clients book);
- `figures`: the client figures of the scope, for the period and the one before;
- `newClients` / `previousNewClients`: in the business scope the clients added online plus those added by the team
  (`GetAnalyticsClientCounts` of the period and the one before), otherwise the clients whose first visit was in the
  period; `0` while the counts were never fetched;
- `businessCounts`: the period's client counts in the business scope (zeros until fetched), `null` otherwise;
- `lostClients`: the first three lost clients of the period (`GetAnalyticsLostClients`, removed clients left out);
- `topClients` / `repeatedNoShows`: the first three of each, named from the client cache or Room
  `analytics_client_name`, removed clients left out, unnamed until their name is fetched;
- `isSynced`: the report and the visits are synced and, in the business scope, the counts of both periods were fetched.

`refresh` runs three branches to the end, even when one of them fails, then throws the first failure. The visits branch
refreshes the visits, then the lost clients' names, then fetches `POST /api/business/{businessId}/clients/bulk` for the
top clients and repeated no-shows that have no local name. An access denied from the report, the visits or the counts
becomes `GetAnalyticsClientDetails.Error.AccessDenied`.

```mermaid
flowchart TD
    Flow([flow businessId, employeeId]) --> Scope{employeeId given?}
    Scope -- yes --> EmployeeScope[employee scope]
    Scope -- no --> Viewer[GetAnalyticsViewer scope<br/>Room business + profile]
    Flow --> Period[(ObserveAnalyticsPeriod.flow<br/>selected period, distinct)]
    EmployeeScope --> Combine{{combine per period}}
    Viewer --> Combine
    Period --> Combine
    Combine --> Report[(GetAnalyticsReport.flow<br/>period, scope)]
    Combine --> Clients[(GetAnalyticsClients.flow<br/>period, scope)]
    Combine --> Lost[(GetAnalyticsLostClients.flow<br/>first three)]
    Combine --> Names[(Room analytics_client_name<br/>+ ObserveCachedClients)]
    Combine --> Business{business scope?}
    Business -- yes --> Counts[(GetAnalyticsClientCounts.flow<br/>period and the one before)]
    Business -- no --> NoCounts[counts = null]
    Counts --> New[new = newOnline + newByTeam per period,<br/>unsynced while either is null]
    NoCounts --> FirstVisits[new = first visits per period]
    Clients --> Listed[top clients, repeated no-shows:<br/>named, removed left out, first three]
    Names --> Listed
    Report --> Emit([emit AnalyticsClientDetails])
    Lost --> Emit
    Listed --> Emit
    New --> Emit
    FirstVisits --> Emit

    Refresh([refresh businessId, employeeId, period, force]) --> RScope[scope as above]
    RScope --> Parallel{{in parallel, each to the end}}
    Parallel --> RReport[GetAnalyticsReport.refresh period, force]
    Parallel --> RVisits[GetAnalyticsClients.refresh force]
    RVisits --> RLost[GetAnalyticsLostClients.refresh query]
    RLost --> RNames[POST /api/business/businessId/clients/bulk<br/>top clients and no-shows without a local name]
    Parallel --> RBusiness{business scope?}
    RBusiness -- yes --> RCounts[GetAnalyticsClientCounts.refresh<br/>period and the one before]
    RReport --> Failed{any failure?}
    RNames --> Failed
    RCounts --> Failed
    RBusiness -- no --> Failed
    Failed -- none --> Done([done; flow emits the stored data])
    Failed -- AccessDenied of report, visits or counts --> Denied([throw GetAnalyticsClientDetails.Error.AccessDenied])
    Failed -- other --> Rethrow([rethrow the first failure])
```
