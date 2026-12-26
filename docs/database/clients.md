[← Local database ER diagrams](README.md)

# Clients

A business's client list. Written by `CommonClientsDataSource`.

```mermaid
erDiagram
    BUSINESS ||--o{ CLIENT : "has (CASCADE)"

    BUSINESS {
        uuid id PK
    }

    CLIENT {
        uuid id PK
        string name
        string lastName
        string phone "nullable"
        string email "nullable"
        uuid businessId FK "indexed"
        uuid userId "nullable; logical FK -> backend user.profile.id (Integrated client)"
        string description "nullable; owner's private note"
        instant createdAt "nullable; server's creation time, the list order (null for rows cached before v29)"
        string telegramUsername "nullable; without @, synced from the linked user's profile (null for rows cached before v32)"
        instant suspendedAt "nullable; when staff suspended the client from booking online, null when they are not (null for rows cached before v52)"
    }
```

- Written by: [Get clients list](../operations/clients/get-clients-list.md) `refresh()` without a search (stale-id
  delete and upsert of the first page), `refresh()` with a search and `loadMore()` (upsert only),
  [Create client](../operations/clients/create-client.md), [Edit client](../operations/clients/edit-client.md),
  [Set client suspended](../operations/clients/set-client-suspended.md)
  and [Get client](../operations/clients/get-client.md) `refresh()` (upsert one; a client the backend no longer
  has, `BUSINESS_CLIENT_NOT_EXISTS`, is removed with `deleteWithAppointmentCaches`), and
  [Delete client](../operations/clients/delete-client.md) (`deleteWithAppointmentCaches`).
- Read by: `GetClientsList.flow(search)` (observes by the dashboard business id, `order by createdAt desc, id desc`,
  then filters by the search on the device) and [Get client](../operations/clients/get-client.md)
  (`flow` observes one row with `observeById`, which emits `null` while it is missing; `invoke` uses `getById`,
  which is **not** nullable, so an unknown id throws).
- Sync marker: `clients_prefs` / `last_synced_at_<businessId>`.
- Cleared on logout: yes.

Confirmed remote deletion uses `ClientsDao.deleteWithAppointmentCaches(clientId)` in one Room transaction:
first evict appointments and requests with that `clientId` (their service/adjustment children cascade),
then delete the client. This is explicit invalidation, not a client → appointment foreign key.
`deleteByIds` for list reconciliation and logout paths retain their existing semantics.
