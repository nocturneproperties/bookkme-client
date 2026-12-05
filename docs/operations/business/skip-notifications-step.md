[← Operations](../README.md)

# Skip notifications step

`SkipNotificationsStep()` → **local only**
· called from `DashboardViewModel` (Skip on the **Turn on notifications** setup step)

Stores that the user skipped the step, so [Observe notifications step](observe-notifications-step.md) emits
`SKIPPED` and setup can finish without notifications. The flag lives in `dashboard_setup_prefs`, which
`CommonDashboardSetupDataSource` clears on logout, so every account answers the step itself.

```mermaid
flowchart TD
    Start([invoke]) --> Save["DashboardSetupDataSource.saveNotificationsStepSkipped<br/>dashboard_setup_prefs: notifications_step_skipped = true"]
    Save --> R([Unit])
```
