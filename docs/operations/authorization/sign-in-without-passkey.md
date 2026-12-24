[← Operations](../README.md)

# Sign in without a passkey (debug builds only)

`SignInWithoutPasskey(email)` → `POST /api/debug/sign_in` (no auth)
· called from `signInWithoutPasskey` in `:feature:authorization:debug`, which `iOSApp.swift` calls at launch under
`#if DEBUG` when the environment has `BOOKKME_CAPTURE_EMAIL`

Signs this device in to an existing account by its email alone, so the guide screenshots
(`apps/site/tools/guide-screenshots`) can open the app in a prepared account without a passkey, a code or a tap. The
server creates an account for an unknown email only when the request accepts the legal documents, which this one never
does.

**It is not in release builds.** The use case, its datasource and its Koin module live in `:feature:authorization:debug`,
which `shared/build.gradle.kts` links into the iOS framework only when the variant is a debug one, and the Swift call is
compiled only in the Debug configuration. The route itself exists only in the backend's debug service, which runs in
development.

The rest follows [Sign in](sign-in.md): `authorized` is written **last**, and it is what moves the app to the dashboard.
A device that is already signed in keeps its session, whatever the email. Nothing presents a failure: it ends the app, so
a capture stops at once instead of waiting for a dashboard that never opens.

```mermaid
flowchart TD
    Start([invoke email]) --> In{IsUserLoggedIn?<br/>authorization_prefs: authorized}
    In -- yes --> R([Unit])
    In -- no --> Dev[DeviceDataSource.getOrCreateDeviceUUID<br/>+ DeviceFacade.getDeviceName]
    Dev --> Req[DebugSignInDataSource.signIn<br/>POST /api/debug/sign_in]
    Req -- any failure --> EX([rethrow])
    Req -- tokens --> Save[authorization_prefs: access_token, refresh_token]
    Save --> Inv[invalidateClientTokens]
    Inv --> Fetch[InitialAppDataFetch.rawFetch]
    Fetch -- failure --> EX
    Fetch --> Auth[authorization_prefs: authorized := true]
    Auth --> R
```
