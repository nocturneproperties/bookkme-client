[← Operations](../README.md)

# Create service group

`CreateServiceGroup(group)` → `POST /api/business/{businessId}/service_group`
· called from `ServiceGroupCreation`, the name dialog behind the add action of `ServiceGroupListViewModel`, on the
group list and in Add service's group picker. The created group appears in the list through
[Get service groups](get-service-groups.md)' Room flow.

The group name is trimmed before it is sent. A business with its limit of service groups (50 unless the
backend raises it) answers `BUSINESS_SERVICE_GROUPS_LIMIT_REACHED` (200048).

```mermaid
flowchart TD
    Start([invoke group]) --> Trim[group.name = name.trim]
    Trim --> Net[ServiceGroupDataSource.createServiceGroup<br/>POST /api/business/businessId/service_group]
    Net -- 2xx created --> Save[(saveGroupInDB created)]
    Save --> R([return created ServiceGroup])
    Net -- business error --> Code{errorCode}
    Code -- 200010 BUSINESS_SERVICE_GROUP_EXISTS --> E1([throw Error.NameExists])
    Code -- 200011 BUSINESS_SERVICE_GROUP_VALIDATION_ERROR --> E2([throw Error.InvalidName])
    Code -- 200048 BUSINESS_SERVICE_GROUPS_LIMIT_REACHED --> E3([throw Error.GroupsLimitReached])
    Code -- other --> EX([rethrow])
```
