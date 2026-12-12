[← Operations](../README.md)

# Get analytics viewer

`GetAnalyticsViewer(businessId)` → local only (`ObserveUserBusinessesChanges`, `UserProfileCRUD.get`) · bound by
`analyticsDomainModule()`; read by the Analytics screen to pick whose figures it shows

The owner sees the whole business. Anyone else sees only their own figures, through the employee id the business
cache holds for them; without one the scope falls back to the business, and the backend's 403 decides.

```mermaid
flowchart TD
    Start([invoke businessId]) --> Business[(ObserveUserBusinessesChanges first<br/>Room business: ownerId, employeeId)]
    Business --> Profile[(UserProfileCRUD.get: user id)]
    Profile --> Owner{ownerId == user id?}
    Owner -- yes --> Whole([AnalyticsViewer scope = Business, isOwner = true])
    Owner -- no --> Employee{employeeId cached?}
    Employee -- yes --> Own([AnalyticsViewer scope = Employee employeeId, isOwner = false])
    Employee -- no --> Fallback([AnalyticsViewer scope = Business, isOwner = false])
```
