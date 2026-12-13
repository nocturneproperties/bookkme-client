[← Operations](../README.md)

# Rename service group

`RenameServiceGroup(group, name)` → `PUT /api/business/{businessId}/service_group/{id}`
· called from `ServiceGroupListViewModel`, the name dialog behind **Rename** in a group's context menu (Android: the
row's more menu, iOS: long press), on the group list and in Add service's group picker. Offered only with the
`Services` → `Edit` permission.

The name is trimmed before it is sent. The backend takes only the name from the body; the group's services stay
in it, and appointments already booked keep the group name they were booked under. The returned group is upserted
into `service_group`, so the group list and every cached service (read with its group through `ServiceLocal`) show
the new name through their Room flows. A `404` (group deleted meanwhile, or no permission) is rethrown as is.

```mermaid
flowchart TD
    Start([invoke group, name]) --> Trim[group.copy name = name.trim]
    Trim --> Net[ServiceGroupDataSource.updateServiceGroup<br/>PUT /api/business/businessId/service_group/id]
    Net -- 2xx renamed --> Save[(saveGroupInDB renamed)]
    Save --> R([return renamed ServiceGroup])
    Net -- business error --> Code{errorCode}
    Code -- 200010 BUSINESS_SERVICE_GROUP_EXISTS --> E1([throw Error.NameExists])
    Code -- 200011 BUSINESS_SERVICE_GROUP_VALIDATION_ERROR --> E2([throw Error.InvalidName])
    Code -- other --> EX([rethrow])
    Net -- other error --> EX
```
