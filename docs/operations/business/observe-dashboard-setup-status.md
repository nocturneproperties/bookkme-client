[← Operations](../README.md)

# Observe dashboard setup status

`ObserveDashboardSetupStatus()` → `Flow<DashboardSetupStatus>`, **local only**
· called from `DashboardViewModel`

Decides what the Home tab shows. When no dashboard business is selected, it emits `NoBusiness` if the user has
no businesses (Home offers create / join) or `BusinessNotSelected` with every business in Room (Home lets the
user pick one, or create / join another).

The selection and the business list come from **one** Room query
(`BusinessDataSource.observeUserBusinessInfoInDb`, `businessDao.observeAllBusinessesWithDashboardFlag`: every
`business` row with an `isDashboard` flag from `dashboard_business`). A single query yields a consistent snapshot
per transaction. With two separate flows (the selected id and the business list), the list could re-emit before
the id after [Refresh business info](refresh-business-info.md) wrote both at once, which showed
`BusinessNotSelected` for a frame after creating or joining a business. It re-emits whenever that snapshot, the
plugin preference, the business's services or clients in Room, or the
[notifications step](observe-notifications-step.md) change. This includes right after
[Create business](create-business.md) or [Join business](join-business.md), because both switch the dashboard
business.

A business is `Ready` only when all four onboarding steps are done: the appointments plugin is enabled, the
business has at least one service and one client, and the user has answered the
notifications step (`DONE` or `SKIPPED`, see [Observe notifications step](observe-notifications-step.md)). The plugin flag counts as enabled
only when it is exactly `true`. `null` ("not fetched yet") is treated as disabled. Empty lists count as "not
done": the values come from Room only, so they are kept fresh by
[Refresh dashboard setup status](refresh-dashboard-setup-status.md).

Once a business has been `Ready`, it stays `Ready` for the signed-in account: the use case saves
`setup_finished_<businessId>` in `dashboard_setup_prefs` (`DashboardSetupDataSource.saveSetupFinished`) and, while
that flag is set, emits `Ready` without reading the steps. So a step that opens again later (notifications turned
off in the system settings, the last service deleted) does not take Home back to the checklist. The flag is per
business, so a new business gets its own setup, and logout clears it.

Until then, the user's permission for each unfinished step decides what Home shows:

| Step | Permission |
|---|---|
| Add a service (and, from Add service, its group) | `permissions.services.view` and `permissions.services.update` |
| Create a client | `permissions.clients.view` and `permissions.clients.update` |
| Enable the appointments plugin | `permissions.business.update` (the Plugins screen checks it through `CanEditBusiness`) |
| Turn on notifications | none: it is per user, so every user, employees included, answers it |

- **At least one unfinished step the user can complete** → `SetupRequired`. It carries the progress of each step
  (`isAppointmentsEnabled`, `hasServices`, `hasClients`, `notificationsStep`) and the three
  permissions (`canEnableAppointments`, `canManageServices`, `canManageClients`), so Home can render the
  checklist with the steps the user cannot complete disabled. Home lists the steps in this order: add a
  service (opens Add service, where a group can be created inline), create a client, enable the appointments
  plugin (opens Plugins, which goes back to the checklist once the plugin is on), turn on notifications.
  Service groups are not a step of their own: a service always has one. An employee who has not answered the notifications step therefore sees the
  checklist, with that step open and the others disabled, before the waiting screen.
- **Only steps someone else has to complete** → `AwaitingSetup`, until all four are done.

Users without `permissions.clients.view` or `permissions.services.view` never get those lists synced, so the
steps for that resource always look unfinished to them. `business.update` only covers the business record, so
this is common: someone who may edit the business and turn on plugins often cannot view services or clients.
Both `SetupRequired` and `AwaitingSetup` carry `missingViewPermissions` (`CLIENTS`, `SERVICES`):

- On the checklist, the affected rows say which view permission is missing instead of their usual hint, and
  stay disabled.
- On the waiting screen, Home tells the user which view permission to ask the owner for instead of the regular
  "once the owner finishes setting it up" message.

```mermaid
flowchart TD
    Start([invoke]) --> Snap[("BusinessDataSource.observeUserBusinessInfoInDb<br/>one query: business rows + isDashboard flag<br/>(business, dashboard_business)")]
    Snap --> Sel{a row flagged isDashboard?}
    Sel -- "no, no rows" --> NB([emit NoBusiness])
    Sel -- "no, some rows" --> NS([emit BusinessNotSelected businesses])
    Sel -- yes --> Fin{"DashboardSetupDataSource.observeSetupFinished business.id<br/>(dashboard_setup_prefs)"}
    Fin -- "finished before" --> R0([emit Ready])
    Fin -- no --> Comb["combine<br/>IsAppointmentsPluginEnabled.flow business.id (plugin_prefs)<br/>GetServices.flow (service)<br/>GetClientsList.flow (client)<br/>ObserveNotificationsStep"]
    Comb --> Done{"plugin == true, services<br/>and clients non-empty,<br/>notifications step DONE or SKIPPED"}
    Done -- yes --> Save["DashboardSetupDataSource.saveSetupFinished business.id<br/>(dashboard_setup_prefs)"]
    Save --> R([emit Ready])
    Done -- no --> Can{"any unfinished step the user can complete?<br/>plugin: business.update<br/>service: services view + update<br/>client: clients view + update<br/>notifications: anyone"}
    Can -- yes --> SR(["emit SetupRequired business.id,<br/>step progress, canEnableAppointments,<br/>canManageServices, canManageClients,<br/>missingViewPermissions, notificationsStep"])
    Can -- no --> AS(["emit AwaitingSetup business.id, business.name,<br/>missingViewPermissions (services / clients view)"])
```
