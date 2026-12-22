[← Operations](../README.md)

# Get booking catalog

`GetBookingCatalog.flow(businessId)` / `.refresh(businessId)` → via [Get businesses](../business/get-businesses.md),
[Get business services](../services/get-business-services.md) and
[Get booking info](../appointments/get-booking-info.md) · called from `BookingServicesViewModel` (the client
web app's services step); bound by `bookingDomainModule()`

What a client can book at one business: its name and the services it offers, as booking's own entities
(`BookingCatalog`, `BookingServiceGroup`, `BookingService`), so booking presentation depends on no other feature's
domain. Unavailable services are left out, groups that end up empty disappear, groups are ordered by creation and
services keep the order `GetBusinessServices` gives them. `isOnlineBookingPaused` comes from the business's booking
info, so the Services step can say booking is paused before the client picks anything. `isDemo` comes from the business,
so the step can warn that a demo business may not provide its services; it is `false` while the business is not cached. `flow` combines the three
cached reads and emits a `null` name while the business is not cached and `false` while its booking info is not;
`refresh` refreshes all three in parallel and fails when any fails, except that a business that takes no appointments
(`GetBookingInfo.Error.AppointmentsNotEnabled`) reads as not paused, which the later steps report.

```mermaid
flowchart TD
    F([flow businessId]) --> FB[GetBusinesses.flow setOf businessId]
    F --> FS[GetBusinessServices.flow businessId]
    F --> FI[GetBookingInfo.flow businessId<br/>onlineBookingPaused, false while null]
    FB --> C[combine]
    FS --> C
    FI --> C
    C --> Build

    R([refresh businessId]) --> RB[GetBusinesses.refresh setOf businessId<br/>POST /api/business/bulk]
    R --> RS[GetBusinessServices.refresh businessId<br/>GET /api/business/businessId/service]
    R --> RI[GetBookingInfo.refresh businessId<br/>GET /api/appointments/booking-info/businessId]
    RB -- error --> Err([throw])
    RS -- error --> Err
    RI -- Error.AppointmentsNotEnabled --> NP[not paused]
    RI -- other error --> Err
    RB --> Await[await all three]
    RS --> Await
    RI -- onlineBookingPaused --> Await
    NP --> Await
    Await --> Build

    Build[businessName = first business name or null<br/>services where isAvailable<br/>groupBy group, sortedBy group.createdAt<br/>isOnlineBookingPaused<br/>isDemo = first business isDemo or false] --> Out([BookingCatalog])
```
