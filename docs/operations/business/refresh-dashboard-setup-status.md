[← Operations](../README.md)

# Refresh dashboard setup status

`RefreshDashboardSetupStatus(businessId)` → `GET /api/appointments/enabled/{id}`, plus the service list,
notification settings and booking link fetches of the composed use cases
· called from `DashboardViewModel` and [Initial app data fetch](../authorization/initial-app-data-fetch.md)

Re-fetches everything [Observe dashboard setup status](observe-dashboard-setup-status.md) reads,
so the onboarding checklist reflects the server and not a stale or never-synced cache. Every
[Initial app data fetch](../authorization/initial-app-data-fetch.md) runs it for the dashboard business in its
`DataFetchAction` step (`DashboardSetupDataFetch`, right after [Refresh business info](refresh-business-info.md)).
Sign-in awaits that step, so the dashboard opens without a flash of the onboarding screen for a business that
is already set up. Switching to another business does not run it. `DashboardViewModel` also calls it in two ways:

- **Automatically**, silently: once each time the dashboard business id it sees in `SetupRequired` or
  `AwaitingSetup` changes (a separate subscription to the setup status, `distinctUntilChanged` on the id).
  Failures are ignored.
- **On pull to refresh** on the Home onboarding screens, after [Refresh business info](refresh-business-info.md),
  so a user waiting on Setup required or Awaiting setup can pick up changes made by someone else. Failures are
  shown.

The notification settings feed the notifications step: whether the push channel and booking notifications at
work are on. The system permission is read live, not refreshed here. The booking link is refreshed for every user, not
only the owner: anyone who can view the business may read it, and an employee needs it cached for setup to count
as finished. The work hours flag (`business.isScheduleSet`) comes with the business itself, so
[Refresh business info](refresh-business-info.md) keeps it fresh.

The four refreshes run at the same time (`coroutineScope` with one `async` each), so sign-in waits for the slowest request, not for all four in a row. Each one is wrapped in its own `runSuspendCatching`, so a failure never cancels the others. After all four have finished, the first failure in the order below is rethrown.

Service groups and clients are not refreshed here: no setup step reads them. Add service refreshes the groups
itself, and the background part of [Initial app data fetch](../authorization/initial-app-data-fetch.md) keeps both
fresh for the dashboard business.

```mermaid
flowchart TD
    Start([invoke businessId]) --> Fork[coroutineScope: start all four at once]
    Fork --> Plug[async runSuspendCatching IsAppointmentsPluginEnabled.refresh businessId<br/>GET /api/appointments/enabled/id<br/>plugin_prefs]
    Fork --> Services[async runSuspendCatching GetServices.refresh businessId<br/>service, service_group]
    Fork --> Notif[async runSuspendCatching GetNotificationSettings.refresh<br/>GET /api/notifications/settings<br/>notification_settings]
    Fork --> Link[async runSuspendCatching GetBusinessLink.refresh businessId<br/>GET /api/business/id/link<br/>business_link]
    Plug --> Await[awaitAll]
    Services --> Await
    Notif --> Await
    Link --> Await
    Await --> Failed{any failure?}
    Failed -- no --> R([Unit])
    Failed -- yes --> EX([rethrow first failure: plugin, services, notifications, link])
```
