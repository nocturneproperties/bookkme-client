[← Operations](../README.md)

# Get client

`GetClient.flow(id)` / `GetClient(id)` → **local only**
`GetClient.refresh(businessId, id)` → `GET /api/business/{businessId}/clients/{id}`
· `flow` and `refresh` are called from `ClientDetailsViewModel`, `invoke` from `EditClientViewModel`

`flow(id)` observes the cached row and emits `null` while it is missing, so the details screen redraws
after `refresh`, [Edit client](edit-client.md) or [Set client suspended](set-client-suspended.md) saves the server result. Client details opens from
the clients list, client creation and appointment details, and the client it shows may not be cached
(the list caches the newest page and search results), so the screen calls `refresh` with the current
dashboard business (`ObserveCurrentBusinessId`) when it opens and on pull to refresh. It shows the client
only while it belongs to the current business, and leaves the screen when the business changes. A client that no longer exists in the business (`BUSINESS_CLIENT_NOT_EXISTS`,
200006) is removed from Room and reported as `GetClient.Error.NotFound`; the screen then says the client
was deleted. Every other failure is rethrown unchanged and the cached row stays. `invoke(id)` reads the
row once, and `getById` is non-nullable, so an id that is not cached throws.

```mermaid
flowchart TD
    F([flow id]) --> Obs[(clientsDao.observeById id)]
    Obs -- row --> FR([emit Client])
    Obs -- no row --> FN([emit null])
    Ref([refresh businessId, id]) --> Net[ClientsDataSource.fetchClient<br/>GET /api/business/businessId/clients/id]
    Net -- 2xx client --> Save[(saveClientsInDb listOf client)]
    Save --> RR([return])
    Net -- 404 BUSINESS_CLIENT_NOT_EXISTS 200006 --> Del[(deleteClientInDb id)]
    Del --> NF([throw GetClient.Error.NotFound])
    Net -- other error --> EX1([rethrow])
    Start([invoke id]) --> DB[(clientsDao.getById id)]
    DB -- found --> R([return Client])
    DB -- missing --> EX([throw])
```
