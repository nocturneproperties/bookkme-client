[← Operations](../README.md)

# Start demo

`StartDemo(acceptedDocuments, businessKind)` → `POST /api/auth/demo` (no auth)
· called from `DemoViewModel` (authorization presentation, Android and iOS)

Starts a 14-day demo account without an email or a passkey and signs this device in. The request carries the
device (`deviceUUID`, `deviceName`), the accepted version of every legal document in effect, the device's time
zone and, when the user picked one, the kind of business; `businessKind = null` leaves the field out and the
server uses `GENERAL`, and `EMPTY` asks for a business without sample services, clients or bookings. The device's refresh token is the demo's only credential, so signing out loses it.

Nothing about the demo itself is saved here. When it started, when it ends and its kind come back with the business
(`Business.demoDetails`), which the wait below caches before the user is signed in;
[Observe demo](observe-demo.md) reads the dates from there.

The server creates the sample business a moment **after** it returns the tokens, so the use case runs
[Await demo business](../business/await-demo-business.md) before `rawFetch()` (for `EMPTY` with
`hasSampleData = false`, which waits only for the business itself, not for its sample data): `rawFetch()` launches the
background fetch for the dashboard business, which would load no clients or employees if it ran first. The wait
never fails the start. If the business is still missing after it, the user is signed in anyway and Home shows the
business once a later refresh brings it.

The rest follows [Sign in](sign-in.md): `authorized` is written **last**, and it is what moves the app to the
dashboard. When `rawFetch()` fails, the tokens are saved but the user stays signed out; starting again creates a
new demo account.

A demo business (`Business.isDemo`) opens on the setup checklist with only the notifications step left, see
[Observe dashboard setup status](../business/observe-dashboard-setup-status.md).

```mermaid
flowchart TD
    Start([invoke acceptedDocuments, businessKind]) --> Dev[DeviceDataSource.getOrCreateDeviceUUID<br/>+ DeviceFacade.getDeviceName<br/>+ TimeZone.currentSystemDefault]
    Dev --> Req[AuthorizationDataSource.startDemo<br/>POST /api/auth/demo]
    Req -- business error --> C{errorCode}
    C -- 28 DEMO_UNAVAILABLE, HTTP 429 --> E1([throw Error.Unavailable])
    C -- 5 ACCOUNT_CREATION_FAILED --> E2([throw Error.AccountCreationFailed])
    C -- 100003 LEGAL_DOCUMENT_VERSION_UNKNOWN --> E3([throw Error.LegalDocumentVersionUnknown])
    C -- 100004 LEGAL_DOCUMENTS_NOT_ACCEPTED --> E4([throw Error.LegalDocumentsNotAccepted])
    C -- other --> EX([rethrow])
    Req -- other failure --> EX
    Req -- tokens --> Save[authorization_prefs: access_token, refresh_token]
    Save --> Inv[invalidateClientTokens]
    Inv --> Wait[AwaitDemoBusiness<br/>hasSampleData = businessKind != EMPTY<br/>at most 10 s, never fails]
    Wait --> Fetch[InitialAppDataFetch.rawFetch]
    Fetch -- failure --> EX
    Fetch --> Auth[authorization_prefs: authorized := true]
    Auth --> R([Unit])
```

The screen reads the documents from the cache when it opens
([Get signup legal documents](get-sign-up-legal-documents.md) `invoke`) and fetches them when none are cached
(`refresh`), for example when it is opened before the first app-start fetch is done. Reloading them after a failed load, and
after `LegalDocumentVersionUnknown` or `LegalDocumentsNotAccepted`, goes to the network (`refresh`), because the
cached versions are the ones the server has just rejected. The new documents have to be accepted again.
