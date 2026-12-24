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
plugin preference, the business's services in Room, its cached booking link (`business_link`), the cached
user profile, or the [notifications step](observe-notifications-step.md) change. This includes right after
[Create business](create-business.md) or [Join business](join-business.md), because both switch the dashboard
business.

A business is `Ready` only when all five onboarding steps it tracks are done: the appointments plugin is
enabled, the business has at least one service, its work hours were saved (`Business.isScheduleSet`, the
backend's `scheduleSet`: a new business starts with default Monday to Friday 9:00–17:00 hours, so having hours
is not enough), it has a booking link (a `business_link` row, see [Get business link](get-business-link.md)), and
the user has answered the notifications step (`DONE` or `SKIPPED`, see [Observe notifications step](observe-notifications-step.md)). Clients are not a step:
they normally arrive through the booking link, and the Select client screen adds one where it is needed, so setup
completes without any client. The plugin flag counts as enabled
only when it is exactly `true`. `null` ("not fetched yet") is treated as disabled. An empty service list counts
as "not done": the values come from Room only, so they are kept fresh by
[Refresh dashboard setup status](refresh-dashboard-setup-status.md).

A demo business (`Business.isDemo`, the backend's `demo`) comes with its sample data, so the four steps about the
business count as done, whatever is in Room: the server leaves `scheduleSet` false for it, and its services and
link may not be cached yet right after the start. Only the notifications step is left, and `SetupRequired.isDemo`
lets Home say that one step is left. `SetupRequired.hasSampleData` (from the kind in `Business.demoDetails`)
lets it add the note that services, work hours and a booking link were set up beforehand: a demo started as `EMPTY`
has no services, so Home leaves the note out. Turning notifications on or skipping them makes it `Ready`,
which is saved as for any other business, so the checklist does not come back when the demo becomes a regular
account.

Once a business has been `Ready`, it stays `Ready` for the signed-in account: the use case saves
`setup_finished_<businessId>` in `dashboard_setup_prefs` (`DashboardSetupDataSource.saveSetupFinished`) and, while
that flag is set, emits `Ready` without reading the steps. So a step that opens again later (notifications turned
off in the system settings, the last service deleted) does not take Home back to the checklist. The flag is per
business, so a new business gets its own setup, and logout clears it.

Until then, the user's permission for each unfinished step decides what Home shows:

| Step | Permission |
|---|---|
| Add a service (and, from Add service, its group) | `permissions.services.view` and `permissions.services.update` |
| Enable the appointments plugin | `permissions.business.update` (the Plugins screen checks it through `CanEditBusiness`) |
| Set your work hours | `permissions.business.update` |
| Choose your booking link | owner only: `business.ownerId` equals the cached profile id (`UserProfileCRUD.observe`) |
| Turn on notifications | none: it is per user, so every user, employees included, answers it |

- **At least one unfinished step the user can complete** → `SetupRequired`. It carries the progress of each step
  (`isAppointmentsEnabled`, `hasServices`, `hasWorkHours`, `hasBookingLink`, `notificationsStep`) and the four
  permissions (`canEnableAppointments`, `canManageServices`, `canSetWorkHours`, `canSetBookingLink`), so Home can
  render the checklist with the steps the user cannot complete disabled. Home lists the steps in this order: enable
  the appointments plugin (opens Plugins, which goes back to the checklist once the plugin is on), add a
  service (opens Add service, where a group can be created inline), set your work hours (opens the onboarding Work hours
  screen with only the weekly hours; saving goes through [Set work hours](set-work-hours.md), which also copies
  them to the user's own employee schedule, and goes back), choose your booking link
  (opens the link editor, which goes back once a link is saved), turn on notifications.
  Service groups are not a step of their own: a service always has one. An employee who has not answered the notifications step therefore sees the
  checklist, with that step open and the others disabled, before the waiting screen.
- **Only steps someone else has to complete** → `AwaitingSetup`, until all five are done.

Users without `permissions.services.view` never get the service list synced, so the service step always looks
unfinished to them. `business.update` only covers the business record, so this is common: someone who may edit
the business and turn on plugins often cannot view services. Both `SetupRequired` and `AwaitingSetup` carry
`missingViewPermissions` (only `SERVICES`; the clients view permission no longer matters for setup):

- On the checklist, the service row says the permission is missing instead of its usual hint, and stays
  disabled.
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
    Fin -- no --> Comb["combine<br/>IsAppointmentsPluginEnabled.flow business.id (plugin_prefs)<br/>GetServices.flow (service)<br/>ObserveNotificationsStep<br/>GetBusinessLink.flow business.id (business_link)<br/>UserProfileCRUD.observe (profile)"]
    Comb --> Done{"business.isDemo, or plugin == true,<br/>services non-empty, business.isScheduleSet<br/>and link cached;<br/>notifications step DONE or SKIPPED"}
    Done -- yes --> Save["DashboardSetupDataSource.saveSetupFinished business.id<br/>(dashboard_setup_prefs)"]
    Save --> R([emit Ready])
    Done -- no --> Can{"any unfinished step the user can complete?<br/>plugin: business.update<br/>service: services view + update<br/>work hours: business.update<br/>booking link: owner<br/>notifications: anyone"}
    Can -- yes --> SR(["emit SetupRequired business.id,<br/>step progress, canEnableAppointments,<br/>canManageServices, canSetWorkHours,<br/>canSetBookingLink,<br/>missingViewPermissions, notificationsStep,<br/>isDemo, hasSampleData"])
    Can -- no --> AS(["emit AwaitingSetup business.id, business.name,<br/>missingViewPermissions (services view)"])
```
