[← Operations](../README.md)

# Get saved businesses

`GetSavedBusinesses.flow()` / `.refresh()` → `GET /api/appointments/businesses` + [`GetBusinesses`](../business/get-businesses.md)
· called from `ClientHomeViewModel` (client web app Home in dashboard presentation, "Book again") and `SaveBusiness`

The route lists the businesses the caller saved (most recently saved first) with whether each takes appointments
now, when it was saved and the start of the caller's last `COMPLETED` appointment there (`null` when never
visited). `enabled` defaults to `false` and `lastVisitAt` to `null` when absent on the wire. The businesses
themselves are read with `GetBusinesses.refresh(ids)` (one bulk request, saved into `business`). A failed list or
business read fails the refresh before `saved_business` is written.

`saved_business` is replaced as a whole in one DAO transaction. `flow()` follows `saved_business` (by `savedAt`
descending) and, for its ids, the cached businesses; a business not cached yet has an empty name and no logo.

Each saved business carries its business's `logoPath` (`null` without a logo): the download path of
`GET /api/business/{id}/logo?version=…` for the cached `logoVersion`, built by the business data mappers from the
same typed route. The client web app's Home prefixes it with `ClientAppUrl` (the host that also serves `/api`) and
loads it in a plain image tag: the versioned URL is cached by the browser, nothing is stored in Room, and the card
falls back to the name's initials when the business has no logo or the image fails to load.

```mermaid
flowchart TD
    F([flow]) --> S[(savedBusinessDao.observeAll<br/>ORDER BY savedAt DESC)]
    S --> B[flatMapLatest GetBusinesses.flow businessIds<br/>businessDao.observeBusinesses]
    B --> C[SavedBusiness with business name and logoPath by id]
    C --> FR([emit List SavedBusiness])

    R([refresh]) --> Net[ClientBookingDataSource.getSavedBusinesses<br/>GET /api/appointments/businesses]
    Net --> Biz[GetBusinesses.refresh businessIds<br/>POST /api/business/bulk → upsert business]
    Biz -- error --> Err([throw, cache untouched])
    Biz --> SaveS[(saveSavedBusinessesInDb<br/>savedBusinessDao.replaceAll: clear + upsert, one transaction)]
    SaveS --> RR([return List SavedBusiness])
```
