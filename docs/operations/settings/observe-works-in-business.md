[← Operations](../README.md)

# Observe works in business

`ObserveWorksInBusiness()` → local only · called from `NotificationSettingsViewModel`

Decides whether the notification settings show the **At work** section. The settings feature wraps the business
feature's `ObserveUserBusinessesChanges` so its presentation does not depend on the business domain. A cached
business counts when it carries the user's `employeeId`; the owner has one too. The client web app binds
`ClientObserveWorksInBusinessImpl`, which always emits `false`: people who book have no section at work there.

```mermaid
flowchart TD
    Start([invoke]) --> App{app}
    App -- mobile --> Obs[ObserveUserBusinessesChanges<br/>business table]
    Obs --> Any{any business with employeeId?}
    Any --> Distinct[distinctUntilChanged]
    Distinct --> Emit([emit Boolean])
    App -- client web app --> False([emit false])
```
