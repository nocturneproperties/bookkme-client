[← Local database ER diagrams](README.md)

# Key-value preferences (DataStore)

Small scalar state lives in Jetpack DataStore rather than Room. `PreferenceProvider.get(name)` opens
`<name>.preferences_pb`: in `filesDir` on Android and in `Application Support/datastore/` on iOS, both left out of
backups (see [Encryption at rest](README.md#encryption-at-rest)). A bucket name is owned by exactly one `single`-scoped class and opened once
(DataStore throws if two instances target the same file). See **Prefs buckets** in `AGENTS.md`.
On the website (JS), each bucket is the localStorage entry `<name>.preferences_pb`, plus DataStore's
`datastore_LOCAL_<name>.preferences_pb_version` counter. Open tabs pick up each other's writes live.

Two buckets are opened with `PreferenceProvider.getEncrypted(name)` instead: `authorization_prefs` (the access and
refresh tokens) and `notification_prefs` (the push token). On Android and iOS every value in them is stored as bytes
sealed with AES-256-GCM under the `preferences` key of `SecretKeyStore`, with `<bucket>/<key>` as associated data,
so a value copied to another key or bucket does not open, and written under the key name with an `_encrypted`
suffix (`access_token_encrypted`). Plain values an earlier version stored under the bare key names are not read or
migrated: an update starts these buckets empty (before 1.0.0). The other buckets stay plain. See
[Encryption at rest](README.md#encryption-at-rest). The client web app keeps both buckets in memory only
(`InMemoryPreferencesFactory`): nothing reaches localStorage, every launch signs in again from Telegram's `initData`,
and opening a bucket deletes the plain localStorage entries earlier versions left for it.

| Bucket | Owner | Keys | Purpose | Cleared on logout |
|---|---|---|---|---|
| `authorization_prefs` (encrypted) | `CommonAuthorizationDataSource` | `access_token`, `refresh_token` (String, always written together in one DataStore edit), `demo_ended` (Boolean), `authorized` (Boolean), `last_initial_data_fetch_at` (epoch ms) | Bearer tokens for Ktor's `BearerAuthProvider`. `demo_ended` is set by [Refresh token](../operations/authorization/refresh-token.md) or [End session](../operations/authorization/end-session.md) when the demo account's 14 days are over and removed in the same edit that saves new tokens. The demo's dates and kind are not here but on the `business` row ([Observe demo](../operations/authorization/observe-demo.md)). `authorized` drives `IsUserLoggedIn.asFlow()`, which the root navigation observes. `last_initial_data_fetch_at` throttles [initial app data fetch](../operations/authorization/initial-app-data-fetch.md) to once per 30 min. | ✅ `clear()`, after [Log out](../operations/authorization/log-out.md) has sent `DELETE /api/auth/session` |
| `account_deletion_prefs` | `CommonAccountDeletionDataSource` | `deletes_at` (epoch ms) | When the account deletion the person requested runs (backend 7-day grace period). Written from the `DELETE /api/auth/account` answer and by [Get account deletion](../operations/settings/get-account-deletion.md)'s refresh (`GET /api/auth/account/deletion`, removed when none is pending), removed by [Cancel account deletion](../operations/settings/cancel-account-deletion.md) after `DELETE /api/auth/account/deletion`; read by Delete account and the account deletion strip to show the pending deletion offline | ✅ `clear()` |
| `signup_legal_documents_prefs` | `CommonSignUpLegalDocumentsDataSource` | `documents` (JSON String: privacyPolicyVersion, privacyPolicyUrl, termsOfServiceVersion, termsOfServiceUrl, optional dataProcessingAgreementVersion and dataProcessingAgreementUrl) | Complete public legal-document snapshot preloaded during initial fetch and read locally by signup; survives app restarts | ❌ intentionally retained across logout: public document metadata, not user consent |
| `appointment_feature_flags_prefs` | `CommonAppointmentFeatureFlagDataSource` | `booking_subscription` (Boolean), one key per `AppointmentFeatureFlag` | [Feature flags](../feature-flags.md) of the appointments service, all written in one DataStore edit by [Get appointment feature flags](../operations/appointments/get-appointment-feature-flags.md) on every app start. A missing key means off | ❌ intentionally kept: the flags are the same for everyone, and clearing them would turn features off until the next app start |
| `device_prefs` | `CommonDeviceDataSource` | `device_uuid` (String) | Stable per-install device id sent on sign-in/sign-up and used for push token registration | ❌ intentionally kept, since it identifies the install and not the user |
| `plugin_prefs` | `CommonPluginDataSource` | `appointment_plugin_available_<businessId>` (Boolean) | Whether the appointments plugin is enabled. It is nullable, so "unknown" and "disabled" are different values. | ✅ |
| `clients_prefs` | `CommonClientsDataSource` | `last_synced_at_<businessId>` (epoch ms) | List sync marker | ✅ |
| `services_prefs` | `ServiceDataSourceImpl` | `last_synced_at_<businessId>` | List sync marker (business app and client web app) | ✅ |
| `service_groups_prefs` | `ServiceGroupDataSourceImpl` | `last_synced_at_<businessId>` | List sync marker (business app and client web app) | ✅ |
| `employees_prefs` | `EmployeeDataSourceImpl` | `last_synced_at_<businessId>` | List sync marker | ✅ |
| `employee_invitations_prefs` | `EmployeeInvitationDataSourceImpl` | `last_synced_at_<businessId>` | List sync marker | ✅ |
| `appointments_prefs` | `CommonAppointmentDataSource` | `last_synced_at_<businessId>_<yyyy-MM-dd>` | Per-day sync marker | ✅ |
| `appointment_requests_prefs` | `CommonAppointmentRequestDataSource` | `last_synced_at_<businessId>` | List sync marker (business app; the client web app opens the bucket but never writes it) | ✅ |
| `notification_prefs` (encrypted) | `CommonNotificationSettingsDataSource` | `notification_token` (String) | Latest push token the platform issued, synced again by [Update notification token](../operations/settings/update-notification-token.md) on every background data fetch, permission change and when push is switched on | ❌ intentionally kept: the token belongs to the app install, and the backend starts every login's device row without one |
| `notification_prefs` (encrypted) | `CommonNotificationSettingsDataSource` | `synced_device_uuid` (String), `synced_token` (String, absent when the token was removed), `synced_at` (Long epoch millis) | Sync marker: what the backend last confirmed for this device's token (uploaded token or none) and when. [Update notification token](../operations/settings/update-notification-token.md) skips the PUT/DELETE while the device UUID and the token it would send match it and the sync is less than 7 days old; a marker without `synced_device_uuid` or `synced_at` counts as never synced | ✅ all three keys removed in `doOnLogOut()` (`notification_token` stays), so the next login, whose device row starts without a token, syncs again |
| `dashboard_setup_prefs` | `CommonDashboardSetupDataSource` (business data) | `notifications_step_skipped` (Boolean), `setup_finished_<businessId>` (Boolean) | Setup screen state of the signed-in account: the user tapped Skip on the **Turn on notifications** step (see [Observe notifications step](../operations/business/observe-notifications-step.md)), and every setup step of the business was once done, so Home keeps showing appointments when a step opens again later, e.g. notifications turned off in the system settings (see [Observe dashboard setup status](../operations/business/observe-dashboard-setup-status.md)) | ✅ `clear()`, so every account answers the steps itself |
| `notification_permission_prefs` | `library/permissions` Android `NotificationPermissionChecker` (Android only) | `requested` (Boolean) | The app has asked for `POST_NOTIFICATIONS` before (Android 13+). Android cannot tell "never asked" from "denied for good", so a missing grant after a request reads as `DENIED` and the setup step opens the system settings | ❌ intentionally kept: it describes the app install's system permission, which logout does not reset |
| `settings_prefs` | `CommonSettingsDataSource` | `color_scheme` (Long id) | Light, dark or system theme | ❌ intentionally kept as a device preference |
| `biometry_prefs` | `library/biometry` `BiometryCore` | `biometry_opt_in` (Boolean) | Biometric unlock opt-in | ✅ set to `null` |

The `last_synced_at_*` markers were introduced for the old `cached()` pattern, where they told "synced,
and the list is truly empty" apart from "never synced". Since the `flow()`/`refresh()` migration **no use case
reads them**. `getLastSyncedAt(...)` is still on every list datasource interface, but its only callers are
tests. Every `refresh()` still writes them with `saveLastSyncedAt(...)`, so today they are write-only state.
They can be used again or removed; the empty-state behaviour itself now comes from the presentation layer's
list-loading mechanism.

Personal export status and its timestamps use the singleton `personal_data_export` Room table,
not a preferences bucket or serialized JSON. Row absence distinguishes an unknown status from a
confirmed `NONE` result. Logout clears the table. See [Settings](settings.md). Business export
statuses follow the same rule in the per-business `business_data_export` table; see [Business](business.md).
