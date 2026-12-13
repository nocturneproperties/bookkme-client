[← Operations](../README.md)

# Get analytics lost client list

`GetAnalyticsLostClientList.flow(businessId, employeeId)` → local only (combines `ObserveAnalyticsPeriod.flow`,
`GetAnalyticsViewer`, `GetAnalyticsLostClients.flow`) ·
`GetAnalyticsLostClientList.refresh(businessId, employeeId, period, force)` → the visit refresh, then the lost clients'
names · bound by `analyticsDomainModule()`; read by the Lost clients screen

The scope is the given employee's (the owner opening the list from an employee's Clients screen), else the viewer's: the
business for the owner, their own for anyone else. `flow` follows the selected period and emits every lost client of
it, from the visits and names in Room, removed clients left out and unnamed ones without a name until the refresh finds
it, so the list works offline after one load.

`refresh` refreshes the visits first and only then looks up the names, so the names follow the visits it just stored. An
access denied from the visits becomes `GetAnalyticsLostClientList.Error.AccessDenied`; any other failure is thrown as
it is, and the names are not looked up.

```mermaid
flowchart TD
    Flow([flow businessId, employeeId]) --> Scope{employeeId given?}
    Scope -- yes --> EmployeeScope[employee scope]
    Scope -- no --> Viewer[GetAnalyticsViewer scope<br/>Room business + profile]
    Flow --> Period[(ObserveAnalyticsPeriod.flow<br/>selected period, distinct)]
    EmployeeScope --> Combine{{combine per period}}
    Viewer --> Combine
    Period --> Combine
    Combine --> Lost[(GetAnalyticsLostClients.flow<br/>every lost client, named,<br/>removed left out)]
    Lost --> Emit([emit lost clients])

    Refresh([refresh businessId, employeeId, period, force]) --> RScope[scope as above]
    RScope --> Visits[GetAnalyticsClients.refresh force<br/>visits into Room]
    Visits -- AccessDenied --> Denied([throw GetAnalyticsLostClientList.Error.AccessDenied])
    Visits -- other failure --> Fail([throw the failure])
    Visits -- ok --> Names[GetAnalyticsLostClients.refresh<br/>names of the period's lost clients]
    Names --> Done([done])
```
