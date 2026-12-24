[← Operations](../README.md)

# Await demo business

`AwaitDemoBusiness(hasSampleData)` → `GET /api/business/mine` until the sample business is there
· called from [Start demo](../authorization/start-demo.md)

The server fills a new demo account in two steps after it returns the tokens: it creates the sample business,
then turns its appointments on and books its week. The use case refreshes the businesses once a second, adopting
the server's dashboard selection, until the dashboard business exists **and** its appointments plugin is enabled.

A demo started empty (`hasSampleData = false`) has no second step worth waiting for, so the use case returns as soon as
the dashboard business exists, usually on the first request.

It gives up after 10 seconds, a request that hangs included, and returns normally. A refresh that fails is
ignored and tried again a second later.

```mermaid
flowchart TD
    Start([invoke]) --> Limit[withTimeoutOrNull 10 s]
    Limit --> Refresh[runSuspendCatching RefreshBusinessInfo<br/>applyDashboardIdFromRemote = true<br/>GET /api/business/mine, failures ignored]
    Refresh --> Has{ObserveDashboardBusinessChanges.first<br/>a dashboard business?}
    Has -- no --> Delay[delay 1 s]
    Has -- yes, hasSampleData = false --> R
    Has -- yes, hasSampleData = true --> Plugin{IsAppointmentsPluginEnabled.flow.first == true?<br/>plugin_prefs}
    Plugin -- no --> Delay
    Delay --> Refresh
    Plugin -- yes --> R([Unit])
    Limit -- 10 s passed --> R
```
