[← Operations](../README.md)

# Observe demo

`ObserveDemo()` → `Flow<Demo?>`, **local only**
· called from `BootstrapViewModel`, `DemoEndedViewModel`, [End session](end-session.md) and
[Observe demo account](../settings/observe-demo-account.md)

Tells whether this device is signed in to a demo account and when it is over. The dates come from the server: a demo
business carries `demoDetails` (start, end and kind), cached with the business in Room by
[Refresh business info](../business/refresh-business-info.md). `endsAt` is its `expiresAt`, and `erasedAt` is 7 days
later, the time the server still lets the account be kept.

Only a business the user **owns** counts (`Business.ownerId` equals the cached profile id): an employee of a demo
business is not on a demo. A demo account owns one business, so there is at most one match.

`hasEnded` stays on the device (`authorization_prefs.demo_ended`), because it is about this device's session and not
about the business: it turns true when a refresh was refused with `DEMO_EXPIRED` ([Refresh token](refresh-token.md))
or when [End session](end-session.md) found the demo over. After that nothing can be fetched, and the dates are read
from the business still in Room.

`null` means a regular account, nobody signed in, or a demo business whose details the server does not know yet. Such
a demo keeps working and is logged out at its end.

`BootstrapViewModel` shows the "demo ended" screen instead of the dashboard while `hasEnded` is true. Both apps show the
keep-account form above that root (`RootNavigation` on Android, `BootstrapView` on iOS), so a demo that ends or is kept
meanwhile changes only what is behind the form. The form closes when the user goes back, when the account is kept, and
when the root becomes Login.

```mermaid
flowchart TD
    Start([invoke]) --> Biz[("ObserveUserBusinessesChanges<br/>business.ownerId, demoStartedAt,<br/>demoExpiresAt, demoKind")]
    Start --> Prof[("UserProfileCRUD.observe<br/>user_profile.id")]
    Start --> Ended[isDemoEndedFlow<br/>authorization_prefs.demo_ended]
    Biz & Prof & Ended --> C{owned business with demoDetails?}
    C -- no --> N([emit null])
    C -- yes --> D[endsAt = expiresAt<br/>erasedAt = expiresAt + 7 days]
    D --> R([emit Demo endsAt, erasedAt, hasEnded, distinct])
```
