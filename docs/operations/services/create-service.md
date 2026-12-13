[← Operations](../README.md)

# Create service

`CreateService(service, employeeIds)` → `POST /api/business/{businessId}/service`
· called from `AddServiceViewModel`

`employeeIds` are the employees picked in Add service's "Provided by" picker, which starts with the user's own
employee (empty when nobody is picked). They go in `ServiceRequestRemote.employees` (field 9, a `ServiceEmployeesRemote`
wrapping `ids`, backend [#243](https://github.com/nocturneproperties/bookkme/issues/243)); an empty set sends no list,
so nobody is given the service. Giving it to others needs the employees update grant, giving it only to yourself the
employees view grant; the picker of [Get service employees](get-service-employees.md) offers no one else, and a
missing grant answers 404. At most 500 ids (200058). The response carries no employees, but a successful create means exactly
the picked employees provide it, so [Save service providers](../employees/save-service-providers.md) writes that to the
cached employees without another request.

The service name is trimmed before it is sent. A business with its limit of services (300 unless the backend
raises it) answers `BUSINESS_SERVICES_LIMIT_REACHED` (200047).

```mermaid
flowchart TD
    Start([invoke service]) --> Trim[service.name = name.trim]
    Trim --> Net[ServiceDataSource.createService<br/>POST /api/business/businessId/service<br/>ServiceRequestRemote, employees = ids or none when empty]
    Net -- 2xx created --> Save[(saveServiceInDB created, upsert)]
    Save --> Picked{employeeIds empty}
    Picked -- yes --> R([return created Service])
    Picked -- no --> Providers[(SaveServiceProviders created, employeeIds<br/>cached employees get the service)]
    Providers --> R
    Net -- business error --> Code{errorCode}
    Code -- 200007 --> E200007([throw Error.NameAlreadyExists])
    Code -- 200008 --> E200008([throw Error.InvalidName])
    Code -- 200012 --> E200012([throw Error.GroupNotFound])
    Code -- 200037 --> E200037([throw Error.InvalidPricePrecision])
    Code -- 200038 --> E200038([throw Error.InvalidBusinessCurrency])
    Code -- 200047 SERVICES_LIMIT_REACHED --> E200047([throw Error.ServicesLimitReached])
    Code -- 200058 EMPLOYEES_TOO_MANY --> E200058([throw Error.TooManyEmployees])
    Code -- 200059 EMPLOYEE_NOT_EXISTS --> E200059([throw Error.EmployeeNotFound])
    Code -- other --> EX([rethrow])
```

The local upsert assumes the service's group is already in `service_group`. If it is not, the
`service.groupId` foreign key fails and the create **looks failed even though it succeeded on the server**.
`AddServiceViewModel` only takes groups picked in its group picker, which lists the cached groups of
[Get service groups](get-service-groups.md), including any made there with [Create service group](create-service-group.md),
which saves it to `service_group`.
