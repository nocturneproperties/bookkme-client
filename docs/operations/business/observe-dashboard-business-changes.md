[← Operations](../README.md)

# Observe dashboard business (and its id)

The flows that every other feature uses to scope its data to the selected business. All of them are
**local only**.

| Use case | Returns | Callers |
|---|---|---|
| `ObserveDashboardBusinessIdChanges()` (business) | `Flow<Uuid?>`: raw `dashboard_business.businessId` | none at the moment |
| `ObserveDashboardBusinessChanges()` (business) | `Flow<Business?>`: the id joined to its `business` row | `BusinessSettingsViewModel`, every `Get*.flow()` list, [Get available dashboard features](get-available-dashboard-features.md), `DashboardBusinessDataFetch` ([background data fetch](../authorization/initial-app-data-fetch.md)) |
| `ObserveCurrentBusinessId()` (one copy each in appointments, clients, employees, services) | `Flow<Uuid?>`: `ObserveDashboardBusinessChanges().map { it?.id }` | list screens in those features |
| `ObserveCurrentBusiness()` (appointments) | `Flow<CurrentBusiness?>`: the business id with the caller's own `employeeId` (`null` while they are not an active employee) `canViewAppointments` (`permissions.appointments.view`) and `canViewEmployees` (`permissions.employees.view`) | `AppointmentListViewModel`, which filters the list by that employee and shows a no-permission message instead of loading, and hides the new-appointment action, when `canViewAppointments` is false; `AppointmentDetailsViewModel`, which lets the Employee row open the employee only when `canViewEmployees` is true. Its `snapshot()` maps the dashboard business from [Cache business access](cache-business-access.md) synchronously (`null` before it is cached): `AppointmentListViewModel` hides the new-appointment action and `AppointmentEditViewModel` shows the employee picker from it in `setup()` |

`ObserveCurrentBusinessId` is copied per feature so that each feature's `presentation` only depends on its own
`domain/api`. It maps from the **joined business row**, not the raw id. The selection has a foreign key to `business`, so
the id never points at an uncached business: it is written together with the row by [Refresh business
info](refresh-business-info.md), and cleared by cascade when the row is deleted.

```mermaid
flowchart TD
    Id[(dashboard_business.businessId)] --> A([ObserveDashboardBusinessIdChanges: emit Uuid?])
    Id --> Flat{id null?}
    Flat -- yes --> NB([emit null])
    Flat -- no --> Row[(businessDao.observeBusiness id)]
    Row --> B([ObserveDashboardBusinessChanges: emit Business?])
    B --> Map[map it?.id]
    Map --> C([ObserveCurrentBusinessId: emit Uuid?])
    B --> MapEmp[map CurrentBusiness id, employeeId,<br/>canViewAppointments = permissions.appointments.view,<br/>canViewEmployees = permissions.employees.view]
    MapEmp --> D([ObserveCurrentBusiness: emit CurrentBusiness?])
```
