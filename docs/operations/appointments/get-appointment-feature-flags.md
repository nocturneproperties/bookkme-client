[← Operations](../README.md)

# Get appointment feature flags

`GetAppointmentFeatureFlags.flow()` / `.refresh()` → `GET /api/appointments/flags`
· `refresh` runs as a `PublicDataFetchAction` from [Initial app data fetch](../authorization/initial-app-data-fetch.md)
on every start of the Android, iOS and client web app, signed in or not. `flow` is read by use cases of the feature a
flag shows or hides; nothing reads it yet. How to add, use and remove a flag: [Feature flags](../../feature-flags.md).

Both return the set of `AppointmentFeatureFlag`s that are **on**. A flag that is off, missing from the answer or never
stored is not in the set, so there is no "unknown" state. The route is public and the same for everyone, so it is
called with the `HttpClientType.NO_AUTH` client.

```mermaid
flowchart TD
    F([flow]) --> Obs[(appointment_feature_flags_prefs<br/>one Boolean per known flag)] --> FR([emit the flags stored as true<br/>nothing stored: empty set])

    S([doOnPublicDataFetch]) --> R([refresh])
    R --> Net[AppointmentFeatureFlagDataSource.getEnabledFlags<br/>GET /api/appointments/flags, no Authorization header]
    Net --> Known[keep the enabled flags the app knows<br/>unknown names are skipped]
    Known --> Save[(saveEnabledFlags, one DataStore edit<br/>every known flag := true or false)]
    Save --> RR([return the enabled flags])
    Net -- error --> EX([rethrow, stored flags unchanged<br/>swallowed by publicFetch])
```

The bucket is not cleared on logout: flags are not personal data, and clearing them would turn features off until the
next app start.
