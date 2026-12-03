[← Operations](../README.md)

# Get employee

`GetEmployee.flow(id)` → the cached employee (`employeeDao.observeEmployee`), no network call ·
`GetEmployee.refresh(businessId, id)` → `GET /api/business/{businessId}/employee/{id}`, saved to the `employee` tables
· called from `EditEmployeeViewModel` with the current dashboard business

The edit screen renders only what `flow(id)` emits (`null` while the employee is not cached yet) and calls
`refresh` every time it is created, so it shows the cached employee at once and then the latest one, also when it
was opened from a tapped "employee joined" push for an employee no list has cached yet. A refreshed employee replaces
the form only while it has no unsaved changes. An employee that does not exist in the business
(`BUSINESS_EMPLOYEE_NOT_EXISTS`, 200024) is removed from the cache and `refresh` throws `Error.NotFound`; the edit
screen then says the employee was removed and goes back. Every other failure is rethrown unchanged and the cached
employee stays on screen.

```mermaid
flowchart TD
    Flow([flow id]) --> Db[(EmployeeDataSource.observeEmployeeInDb<br/>employeeDao.observeEmployee id → EmployeeLocal?)]
    Db --> Emit([emit Employee?])
    Start([refresh businessId, id]) --> Net[EmployeeDataSource.fetchEmployee<br/>GET /api/business/businessId/employee/id]
    Net -- 2xx employee --> Save[(saveEmployeesInDb listOf employee<br/>upsertAllWithChildren)]
    Save --> R([Unit])
    Net -- 404 BUSINESS_EMPLOYEE_NOT_EXISTS 200024 --> Delete[(deleteEmployeesInDb listOf id)]
    Delete --> NF([throw Error.NotFound])
    Net -- other error --> EX([rethrow])
```
