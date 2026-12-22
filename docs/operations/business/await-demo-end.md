[← Operations](../README.md)

# Await demo end

`AwaitDemoEnd()` → `GET /api/business/mine` until the dashboard business is no longer a demo
· called from [Finish demo upgrade](../authorization/finish-demo-upgrade.md)

The server clears `Business.demo` a moment **after** it returns the tokens of a kept demo account, so a single refresh
can still bring a demo business. The use case refreshes the businesses once a second until `Business.isDemo` is false
or there is no dashboard business.

It gives up after 10 seconds, a request that hangs included, and returns normally; the next refresh of the businesses
corrects the flag. A refresh that fails is ignored and tried again a second later.

```mermaid
flowchart TD
    Start([invoke]) --> Limit[withTimeoutOrNull 10 s]
    Limit --> Refresh[runSuspendCatching RefreshBusinessInfo<br/>GET /api/business/mine, failures ignored]
    Refresh --> Demo{ObserveDashboardBusinessChanges.first<br/>isDemo == true?}
    Demo -- yes --> Delay[delay 1 s]
    Delay --> Refresh
    Demo -- no, or no business --> R([Unit])
    Limit -- 10 s passed --> R
```
