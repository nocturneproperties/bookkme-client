[← Operations](../README.md)

# Cache business access

| Use case | Returns | Callers |
|---|---|---|
| `CacheBusinessAccess()` | `Flow<BusinessAccess?>`, saving each value in memory | [Keep business access cached](../authorization/keep-business-access-cached.md) (`BootstrapViewModel`) |
| `GetCachedBusinessAccess()` | `BusinessAccess?`: the last saved value, read synchronously | `BusinessSettingsViewModel`, `BusinessPluginsViewModel` and the `snapshot()` of [Observe dashboard business](observe-dashboard-business-changes.md) (`ObserveCurrentBusiness`), [Get services permissions](../services/get-services-permissions.md), [Get clients permissions](../clients/get-clients-permissions.md) and [Can edit employees](../employees/can-edit-employees.md) |

Both are **local only**. `BusinessAccess` holds the dashboard `Business` (its `permissions`, `ownerId` and
`employeeId`), the signed-in user's id and whether the Appointments plugin is on, which is everything a screen
needs to decide which app bar actions and buttons to show. `CacheBusinessAccess` follows the dashboard business and,
for it, `IsAppointmentsPluginEnabled.flow` and `UserProfileCRUD.observe`, and writes every combined value to
`InMemoryBusinessAccessDataSource` (`null` while there is no dashboard business; an unknown plugin state counts as
off). The root `BootstrapViewModel` collects it for the app's lifetime, so the value is in memory before a screen
opens.

ViewModels read it in `setup()`/`init` to render their permission-gated actions and buttons at once instead of
after their own asynchronous permission check, which stays and corrects the screen when it differs. Before the
first value is saved (a screen opened in the first milliseconds of a start) the reads return `null` and the
screens keep their previous defaults. The value is never persisted: logout clears it, and the client web app binds
the same in-memory datasource without ever filling it.

```mermaid
flowchart TD
    Start([CacheBusinessAccess]) --> Dash[(ObserveDashboardBusinessChanges<br/>dashboard_business joined to business)]
    Dash -- null --> SaveNull[InMemoryBusinessAccessDataSource.save null]
    Dash -- business --> Combine[(IsAppointmentsPluginEnabled.flow business.id<br/>UserProfileCRUD.observe)]
    Combine --> Access[BusinessAccess business, profile.id, plugin == true]
    Access --> Save[InMemoryBusinessAccessDataSource.save access]
    Save --> Emit([emit access])
    SaveNull --> EmitNull([emit null])
    Read([GetCachedBusinessAccess]) --> Get[InMemoryBusinessAccessDataSource.get]
    Get --> Value([BusinessAccess or null])
```
