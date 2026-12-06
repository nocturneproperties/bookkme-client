[← Operations](../README.md)

# Edit service

`EditService(service, employeeIds)` → `PUT /api/business/{businessId}/service/{id}`
· called from `EditServiceViewModel`

`employeeIds` set exactly who provides the service; `null` leaves them unchanged. An empty set takes the
service from everyone. They go in `ServiceRequestRemote.employees` (field 9, a `ServiceEmployeesRemote` wrapping `ids`,
backend [#243](https://github.com/nocturneproperties/bookkme/issues/243)); `null` sends no list. Changing anyone but
yourself needs the employees update grant, changing only yourself the employees view grant (404 otherwise), at most
500 ids (200058).

`EditServiceViewModel` prefills the providers it may change and remembers every provider it prefilled. It passes
`null` while the result equals them, otherwise the picked employees plus the prefilled providers the user may not
change, so a user with only the view grant never takes the service from someone else. After an edit with employees,
[Save service providers](../employees/save-service-providers.md) writes the new providers to the cached employees
without another request: exactly the given employees provide it.

The service name is trimmed before it is sent.

```mermaid
flowchart TD
    Start([invoke service]) --> Trim[service.name = name.trim]
    Trim --> Net[ServiceDataSource.editService<br/>PUT /api/business/businessId/service/id<br/>ServiceRequestRemote, employees = ids or none when null]
    Net -- 2xx updated --> Save[(saveServiceInDB updated)]
    Save --> Picked{employeeIds null}
    Picked -- yes --> R([return updated Service])
    Picked -- no --> Providers[(SaveServiceProviders updated, employeeIds<br/>cached employees get or lose the service)]
    Providers --> R
    Net -- business error --> Code{errorCode}
    Code -- 200007 --> E200007([throw Error.NameAlreadyExists])
    Code -- 200008 --> E200008([throw Error.InvalidName])
    Code -- 200012 --> E200012([throw Error.GroupNotFound])
    Code -- 200037 --> E200037([throw Error.InvalidPricePrecision])
    Code -- 200038 --> E200038([throw Error.InvalidBusinessCurrency])
    Code -- 200058 EMPLOYEES_TOO_MANY --> E200058([throw Error.TooManyEmployees])
    Code -- 200059 EMPLOYEE_NOT_EXISTS --> E200059([throw Error.EmployeeNotFound])
    Code -- other --> EX([rethrow])
```
