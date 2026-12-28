# Feature flags

A feature flag shows or hides a feature in the Android, iOS and client web app without a store release. An operator
turns it on or off for everyone on the server; the website doesn't read flags.

- **A feature is on only when its flag is `true`.** A flag that is `false`, missing from the answer or never stored
  means the feature is off. The apps have no other defaults.
- **A flag only shows or hides something.** The server enforces the rule itself.
- **Flags are fetched on every app start**, signed in or not, without holding up the first screen. A failed fetch keeps
  the last values, so a change reaches an app at the latest on its next start with a connection.
- **Each server service owns its flags** and has its own route. Today only appointments has flags
  (`GET /api/appointments/flags`), read by
  [`GetAppointmentFeatureFlags`](operations/appointments/get-appointment-feature-flags.md).

| Flag | Name on the server | Turns on |
|---|---|---|
| `BOOKING_SUBSCRIPTION` | `booking_subscription` | The paid subscription for online booking. Not built yet, so nothing reads it |

## Add a flag

1. The server gets the flag first, visible to the apps (`docs/agents/domain-rules.md` in bookk-server).
2. Add it to `AppointmentFeatureFlag` (appointments `domain/api`) and its server name to `flagName()`
   (`AppointmentFeatureFlagMapper.kt`, appointments `data`). The name is also its preferences key.
3. Add its row to the table above and its key to [Key-value preferences](database/preferences.md).
4. **When the flag covers a feature people already use, turn it on on the server before that app version is released**,
   on self-hosted servers too. Otherwise the update turns the feature off.

Older app versions ignore flags they don't know, so the version that reads a flag is released before or together with
the feature.

A flag of another service needs that service's own enum, `flow()`/`refresh()` use case, datasource and preferences
bucket in the feature that owns the service's data, bound as a `PublicDataFetchAction` like `GetAppointmentFeatureFlags`.

## Use a flag

- A ViewModel reads a flag through a use case of its own feature, which wraps `GetAppointmentFeatureFlags.flow()`, and
  puts the result in screen state. Screens never check flags.
- A flag that changes while a form is open must not take the form away: decide at the entry point (the row, button or
  tab that opens the feature), not inside the open form.
- The stored value may be old. When the server refuses something because the flag is off there, map its error code to a
  normal message like any other domain error.

## Remove a flag

1. Delete the enum entry, its `flagName()` branch, its table row and the use case that wraps it; the feature stays on or
   goes away with it. A leftover key in the preferences bucket is harmless.
2. Release the apps, then remove the flag on the server in a later release: an older app that still reads a missing flag
   turns the feature off.
