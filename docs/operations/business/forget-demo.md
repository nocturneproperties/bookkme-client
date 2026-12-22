[← Operations](../README.md)

# Forget demo

`ForgetDemo()` → **local only**
· called from [Start demo upgrade](../authorization/start-demo-upgrade.md) and
[Finish demo upgrade](../authorization/finish-demo-upgrade.md)

Makes the cached demo business a regular one as soon as the server has said that the account is not a demo (any more).
[Observe demo](../authorization/observe-demo.md) then emits `null`, so the app stops offering to keep the account.

It writes to Room instead of refreshing the business, because the session may already be over at that moment: a
refresh would fail and the demo's dates would stay. The next [Refresh business info](refresh-business-info.md)
overwrites the row with what the server has.

```mermaid
flowchart TD
    Start([invoke]) --> W[("BusinessDataSource.clearDemoInDb<br/>business where isDemo: isDemo := 0,<br/>demoStartedAt, demoExpiresAt, demoKind := NULL")]
    W --> R([Unit])
```
