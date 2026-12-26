[← Operations](../README.md)

# Set client suspended

`SetClientSuspended(businessId, id, suspended)` → `PATCH /api/business/{businessId}/clients/{id}`
· called from `ClientDetailsViewModel` when the **Suspend** checkbox is tapped

Suspends a client from booking online (`suspended = true`) or lets them book again (`suspended = false`), for clients
with and without an account. It shares the route with [Edit client](edit-client.md), but the body holds only the
client's `id` (field 1) and `suspended` (field 8), so no other detail can change. The backend sets the time: suspending
a client who is already suspended keeps the first `suspendedAt`, and `false` clears it. The returned client is
upserted into Room, and the details screen shows the new state from there.

A suspended client's booking request is refused with `BUSINESS_CLIENT_SUSPENDED` (200079), see
[Create appointment request](../appointments/create-appointment-request.md). Staff can still add appointments for them;
requests already sent and booked appointments stay.

The route needs the `clients.update` permission, so the checkbox is hidden without it. There are no typed errors: every
failure is rethrown unchanged, nothing is written, and the checkbox goes back to the saved value.

```mermaid
flowchart TD
    Start([invoke businessId, id, suspended]) --> Net[ClientsDataSource.setClientSuspended<br/>PATCH /api/business/businessId/clients/id<br/>body ClientUpdateRemote id, suspended]
    Net -- 2xx client --> Save[(saveClientsInDb listOf client)]
    Save --> R([return Client])
    Net -- error --> EX([rethrow])
```
