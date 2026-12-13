[← Operations](../README.md)

# Observe cached clients

`ObserveCachedClients(businessId)` → **local only** · called by analytics'
[Get analytics lost clients](../analytics/get-analytics-lost-clients.md) to name clients without a request

Emits the business's clients cached in Room (`client`: the newest page of the clients list, search results and the
clients opened one by one), newest first, again whenever the cache changes. It never asks the server.

```mermaid
flowchart TD
    Start([invoke businessId]) --> Obs[(ClientsDataSource.observeClientsDBChanges businessId<br/>clientsDao.observeClients)]
    Obs --> Emit([emit List Client])
```
