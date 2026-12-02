[← Operations](../README.md)

# Edit client

`EditClient(client)` → `PATCH /api/business/{businessId}/clients/{id}`
· called from `EditClientViewModel`

Name, last name, phone, email, description and Telegram username are trimmed first (`Client.trimmed()`), and a leading `@` is dropped from the Telegram username. The route is sent as **PATCH**, matching the bookk-server swagger. Only non-null fields are updated. Several clients may share a phone; an email already used by another client of the business is rejected with `BUSINESS_CLIENT_EXISTS` (200004), which maps to `EditClient.Error.EmailTaken`. `EditClientViewModel` shows it inline on the email field and stays on the screen; editing the email clears it. Every other failure is rethrown unchanged.

```mermaid
flowchart TD
    Start([invoke client]) --> Trim[client = client.trimmed<br/>name, lastName, phone, email, description<br/>telegramUsername without @]
    Trim --> Patch[Client.toUpdateRemote<br/>integrated: id and description only<br/>detached: personal fields, telegramUsername and description]
    Patch --> Net[ClientsDataSource.updateClient<br/>PATCH /api/business/businessId/clients/id]
    Net -- 2xx updated --> Save[(saveClientsInDb listOf updated)]
    Save --> R([return updated Client])
    Net -- 422 BUSINESS_CLIENT_EXISTS 200004 --> Taken([throw EditClient.Error.EmailTaken])
    Net -- other error --> EX([rethrow])
```

`EditClientViewModel` keeps Save disabled until a field differs from the loaded client and, for a detached client,
there is a phone, an email or both, which it notes below the phone and email fields. The backend PATCH treats a blank phone or email as "unchanged", so clearing one of
them keeps the stored value: the returned client, which is what gets cached, still has it.

Integrated clients never send name, last name, phone, email or Telegram username in the PATCH body, even if
those values are present in the domain snapshot. Those fields are owned by the linked user profile.

`telegramUsername` is field 7 of the PATCH body. The backend does not accept it yet (its `ClientUpdateModel`
has no such field and keeps the stored value), so until it does, a detached client's Telegram username is
dropped on save and the returned client, which is what gets cached, keeps the old value.
