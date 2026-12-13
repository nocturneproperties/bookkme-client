[← Local database ER diagrams](README.md)

# Services

Service groups and the services inside them. The entities and DAOs live in `:database:schema`, and both
`BusinessDatabase` and `ClientDatabase` (since version 4, for the Mini App's services step) hold the tables.
`service` is written by `ServiceDataSourceImpl` and `service_group` by `ServiceGroupDataSourceImpl`.
[Get business services](../operations/services/get-business-services.md) (which [Get services](../operations/services/get-services.md)
delegates to) also upserts the groups embedded in each service, so the `service.groupId` foreign key is always satisfied, even
when groups were never fetched on their own.

```mermaid
erDiagram
    BUSINESS ||--o{ SERVICE_GROUP : "defines (CASCADE)"
    BUSINESS ||--o{ SERVICE : "offers (CASCADE)"
    SERVICE_GROUP ||--o{ SERVICE : "groups (CASCADE)"

    BUSINESS {
        uuid id PK
    }

    SERVICE_GROUP {
        uuid id PK
        uuid businessId FK "indexed"
        string name
        instant createdAt "sort key for lists"
    }

    SERVICE {
        uuid id PK
        uuid businessId FK "indexed"
        uuid groupId FK "indexed"
        string name
        duration duration
        string priceCurrency "ISO 4217"
        long priceValue "minor units"
        bool isAvailable
        instant createdAt "sort key for lists"
    }
```

`ServiceLocal` reads a service row together with its group (`@Relation parentColumn = groupId`).

- Written by: [Get services](../operations/services/get-services.md) and [Get service groups](../operations/services/get-service-groups.md)
  `refresh()`, [Create service](../operations/services/create-service.md), [Edit service](../operations/services/edit-service.md),
  [Delete service](../operations/services/delete-service.md), [Create service group](../operations/services/create-service-group.md),
  [Rename service group](../operations/services/rename-service-group.md) (upsert, so cached services read the new name through `ServiceLocal`)
  and [Delete service group](../operations/services/delete-service-group.md) (the local delete cascades to the group's services).
- Sync markers: `services_prefs` and `service_groups_prefs` / `last_synced_at_<businessId>`.
- Cleared on logout: yes, both tables.
