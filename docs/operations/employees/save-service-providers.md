[← Operations](../README.md)

# Save service providers

`SaveServiceProviders(service, employeeIds)` → local only · called from [Create service](../services/create-service.md)
(when employees were picked) and [Edit service](../services/edit-service.md) (when `employeeIds` is not `null`) after
the backend saved the service

The service response carries no employees, but after a successful save the backend's providers are exactly
`employeeIds`. So instead of refetching the employees, this writes that result to the cached employees of
`service.businessId`: each listed employee gets the saved copy of the service (replacing an older copy), every other
employee loses it. Only the employees whose services change are saved; nothing is written when none change.
Employees that are not cached yet are left to the next [Get employees](get-employees.md) `refresh()`.

```mermaid
flowchart TD
    Start([invoke service, employeeIds]) --> Read[(EmployeeDataSource.observeEmployeesDBChanges businessId .first<br/>Room employee + children)]
    Read --> Each[for each employee:<br/>services without service.id,<br/>plus service when id in employeeIds]
    Each --> Changed{any employee changed}
    Changed -- no --> Done([return])
    Changed -- yes --> Save[(EmployeeDataSource.saveEmployeesInDb changed<br/>upsertAllWithChildren: employee_service_snapshot replaced)]
    Save --> Done
```
