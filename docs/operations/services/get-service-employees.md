[← Operations](../README.md)

# Get service employees

`GetServiceEmployees.flow(businessId)` → local only · `GetServiceEmployees.refresh(businessId)` → `GetEmployees.refresh`
(`GET /api/business/{businessId}/employee`) · called from `AddServiceViewModel` and `EditServiceViewModel` (the
"Provided by" picker)

A wrapper in the services domain so `feature/services/presentation` does not depend on the employees domain. It
maps each cached `Employee` of the business to a `ServiceEmployee` (`id`, `fullName`, `label`, `serviceIds` of the
services they provide, `isCurrentUser` for the user's own employee `business.employeeId`, `isPickable`).

The grants follow backend [#243](https://github.com/nocturneproperties/bookkme/issues/243) and come from the cached
`business` row of the current user:

| Employees grant | Listed | Pickable |
|---|---|---|
| `update` | every employee of the business | everyone |
| `view`, and the user is an employee | every employee of the business | only the user's own employee |
| otherwise | nobody (picker hidden) | — |

The pickers offer only `isPickable` employees. Add service starts with the `isCurrentUser` employee picked; Edit
service starts with the pickable providers and keeps the others when saving.

```mermaid
flowchart TD
    Start([flow businessId]) --> Biz[(ObserveUserBusinessesChanges<br/>business with id == businessId)]
    Biz --> Access{employees grant}
    Access -- update --> All[(GetEmployees.flow<br/>filter employee.businessId == businessId)]
    Access -- view and employeeId set --> All
    Access -- otherwise --> None([emit empty list])
    All --> Map[map to ServiceEmployee<br/>isCurrentUser = id == business.employeeId<br/>isPickable = update or isCurrentUser]
    Map --> Emit([emit List ServiceEmployee])

    RStart([refresh businessId]) --> RBiz[(ObserveUserBusinessesChanges.first)]
    RBiz --> RAccess{employees grant}
    RAccess -- update, or view and employeeId set --> RAll[GetEmployees.refresh businessId<br/>GET /api/business/businessId/employee]
    RAccess -- otherwise --> RNone([nothing to refresh])
```
