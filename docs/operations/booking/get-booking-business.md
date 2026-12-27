[← Operations](../README.md)

# Get booking business

`GetBookingBusiness.flow(businessId)` / `GetBookingBusiness.refresh(businessId)` → business's [Get
businesses](../business/get-businesses.md) for one id (Room `business`; `POST /api/business/bulk`)
· called by `BookingRequestDetailsViewModel` and `BookingAppointmentDetailsViewModel`, which show the business in its own
card above the booking, and by `BookingSentViewModel`, which shows the same card under the sent request; bound by
`bookingDomainModule()`

`flow()` emits the cached business as a `BookingBusiness`: name, trimmed description and address, logo path, location
and the contacts that are filled in (trimmed), in the order phone, Instagram, Telegram, Viber, WhatsApp. It emits `null`
while the business is not cached; the details screens then show the name kept on the booking, Request sent shows no card. `refresh()` updates the cached row.
The screens call it once, when the booking is first shown (Request sent when it opens), and only log a failure: the cached card stays.

```mermaid
flowchart TD
    subgraph Flow [flow businessId]
        F1[GetBusinesses.flow setOf businessId<br/>Room business] --> F2{business cached?}
        F2 -- no --> F3([emit null])
        F2 -- yes --> F4[name, description, logoPath, address, location,<br/>contacts with a non-blank value]
        F4 --> F5([emit BookingBusiness, distinct until changed])
    end
    subgraph Refresh [refresh businessId]
        R1[GetBusinesses.refresh setOf businessId<br/>POST /api/business/bulk, saved to Room] -- ok --> R2([return Unit])
        R1 -- any error --> R3([rethrow])
    end
```
