[← Operations](../README.md)

# Get employee

`GetEmployee(businessId, id)` → cached employee, or `GET /api/business/{businessId}/employee/{id}` when it is not cached
· called from `EditEmployeeViewModel` with the current dashboard business

Returns the cached employee (with schedule, services and permissions) by id. The employee list keeps the cache
filled for users who can view employees, but the edit screen also opens from appointment details, so an employee
who joined since the last list refresh may not be cached yet. Only then the employee is fetched and saved.
A cached employee is returned as is, without a network call. An employee that does not exist in the business
(`BUSINESS_EMPLOYEE_NOT_EXISTS`, 200024) throws `Error.NotFound`; the edit screen then says the employee was
removed and goes back. Every other failure is rethrown unchanged.

```mermaid
flowchart TD
    Start([invoke businessId, id]) --> Db[(EmployeeDataSource.getEmployeeFromDb<br/>employeeDao.getEmployee id → EmployeeLocal)]
    Db -- found --> R([return Employee])
    Db -- null --> Net[EmployeeDataSource.fetchEmployee<br/>GET /api/business/businessId/employee/id]
    Net -- 2xx employee --> Save[(saveEmployeesInDb listOf employee<br/>upsertAllWithChildren)]
    Save --> R2([return Employee])
    Net -- 404 BUSINESS_EMPLOYEE_NOT_EXISTS 200024 --> NF([throw Error.NotFound])
    Net -- other error --> EX([rethrow])
```
