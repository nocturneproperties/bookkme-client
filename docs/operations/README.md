# Operation activity diagrams

One Mermaid flowchart per domain use case (`feature/<name>/domain/api`, implemented in `domain/impl`),
grouped by feature. The mobile client has no routes of its own. A use case is the unit that turns a UI action
into network calls and local database or DataStore writes, so each diagram shows those
steps. Its nodes name the actual datasource methods, HTTP routes, backend error codes and domain `Error`
types.

Unlike bookk-server's operation docs, **reads are included**. On mobile, a read is rarely a plain GET: most
lists are a `flow()` observing Room plus a `refresh()` that fetches, deletes stale rows and upserts. The
diagrams show exactly which table a screen observes and what rewrites it. For the tables themselves, see
[Local database ER diagrams](../database/README.md). For the server-side behaviour behind each route, see
bookk-server `docs/operations/`.

**Business access suspended.** Every business-scoped route in the `business` and `appointments` services
answers `403` with `BUSINESS_EMPLOYEE_ACCESS_SUSPENDED` (200034) when the caller is a suspended employee of that
business. The diagrams do not repeat this branch. `Throwable.toDomain()` (`core/data/.../map/Mapper.kt`) turns
that response into `Error.BusinessAccessSuspended` instead of `Error.BusinessError`, so `onBusinessError`
blocks rethrow it untouched. `ErrorMapperImpl` maps it to `PresentationNotification.BusinessAccessSuspended`,
which the platform notification observers hand to a root-level handler (`LocalBusinessAccessSuspendedHandler`
on Android, the `BusinessAccessSuspendedHandler` environment object on iOS), the same way `Unauthorized` reaches
`BootstrapViewModel.logOut()`. The handler calls `BootstrapViewModel.onBusinessAccessSuspended()`, which shows the
"Access suspended" message and runs [Initiate business suspend](authorization/initiate-business-suspend.md), which
clears the dashboard selection and reloads every business, so the dashboard falls back to its Get started screen
where the user can pick one of the remaining businesses. The call is keyed with `LaunchBehaviour.DropLatest`, so suspensions reported
while a refresh is running are dropped.

Legend: `[(…)]` is a Room or DataStore access, `[…]` with an HTTP verb is a network call, and `([…])` is a
terminal (return, emit or throw). "local only" means the use case never touches the network.

**Not found.** HTTP 404 responses without a structured business-error body become the shared
`me.bookk.core.domain.entity.Error.NotFound`, retaining the original cause. Use cases translate that
type into their own errors where needed (appointment `NotFound`, export-download `NotReady`). A 404
carrying a structured business-error body retains its `Error.BusinessError` code and message.

- [Analytics](#analytics)
- [Authorization](#authorization)
- [Business](#business)
- [Clients](#clients)
- [Services](#services)
- [Employees](#employees)
- [Appointments](#appointments)
- [Settings](#settings)
- [Booking](#booking)
- [Use cases composed of other use cases](#use-cases-composed-of-other-use-cases)
- [Known issues found while documenting](#known-issues-found-while-documenting)

## Analytics

The business app's Analytics screens. Analytics presentation depends only on these use cases; they wrap the
appointments, employees, clients, business, services and authorization use cases.

| Use case | Network | Diagram |
|---|---|---|
| `ObserveAnalyticsPeriod` | local only: the period picked last on an analytics screen (`InMemoryAnalyticsPeriodDataSource`, cleared on logout), else the current month; today in the business's time zone from `GetAppointmentSettings.flow` (Room `appointment_settings`) | [Observe analytics period](analytics/observe-analytics-period.md) |
| `SelectAnalyticsPeriod` | local only: keeps the picked period per business in memory | [Select analytics period](analytics/select-analytics-period.md) |
| `GetAnalyticsDays` | `flow`: Room `analytics_day` (+ bucket and service tables) and `analytics_synced_day`; `refresh`: `GET /api/appointments/analytics/{businessId}/days` for the days not final (final: fetched more than 8 days after the day, computed from `fetchedAt`), throttled to 10 minutes unless forced, fetched as one span from the first to the last such day in requests of at most 92 days; each range replaced in Room; 403 `ANALYTICS_ACCESS_DENIED` → `AccessDenied` | [Get analytics days](analytics/get-analytics-days.md) |
| `GetAnalyticsReport` | local only `flow`: `GetAnalyticsDays.flow` for the period and the one before, `GetAppointmentSettings.flow`, `GetEmployees.flow`, `GetBusinessServices.flow`, `ObserveUserBusinessesChanges` (Room); figures for the business or one person, zeros in the business's currency for a period without appointments, working time computed from the cached schedules, refreshable until every day of both periods is final; `refresh`: `GetAnalyticsDays.refresh` for both periods, `AccessDenied` mapped | [Get analytics report](analytics/get-analytics-report.md) |
| `GetAnalyticsTeam` | local only `flow`: the same Room reads without services; people sorted by revenue, listed with zeros for a period without appointments with their share and a position from when they joined; `refresh`: `GetAnalyticsDays.refresh` for both periods, `AccessDenied` mapped | [Get analytics team](analytics/get-analytics-team.md) |
| `GetAnalyticsViewer` | local only: `ObserveUserBusinessesChanges` (Room `business`) and `UserProfileCRUD`; the owner gets the business scope, anyone else their own employee id | [Get analytics viewer](analytics/get-analytics-viewer.md) |
| `GetAnalyticsVisits` | `flow`: Room `analytics_visit`, `analytics_scheduled_client`, `analytics_visit_sync`; `refresh`: `GET /api/appointments/analytics/{businessId}/visits` with the stored token as `since` (none the first time), throttled to 10 minutes unless forced; a `full` answer replaces every visit, otherwise the visits from `visitsFrom` on, with the scheduled clients and the new token in one transaction; 422 `ANALYTICS_SYNC_TOKEN_INVALID` → the full history again without a token; 403 `ANALYTICS_ACCESS_DENIED` → `AccessDenied` | [Get analytics visits](analytics/get-analytics-visits.md) |
| `GetAnalyticsClients` | local only `flow`: `GetAnalyticsVisits.flow` and `GetAppointmentSettings.flow` (time zone, Room); client figures of the period and the one before for the business or one person (first and returning visits, active, lost after 90 days without a visit unless scheduled, won back, churn, account groups, top clients, repeated no-shows), zeros before the first download; `refresh`: `GetAnalyticsVisits.refresh`, `AccessDenied` mapped | [Get analytics clients](analytics/get-analytics-clients.md) |
| `GetAnalyticsLostClients` | local only `flow`: the clients the period's lost figure counts, from `GetAnalyticsVisits.flow` and `GetAppointmentSettings.flow` (Room), by last visit, most recent first, named from `ObserveCachedClients` (Room `client`) or Room `analytics_client_name`, removed clients left out; `refresh`: `POST /api/business/{businessId}/clients/bulk` for the lost clients with no local name, at most 100 ids a request; ids left out of the answer stored as removed; 404 → no further requests, the clients stay unnamed | [Get analytics lost clients](analytics/get-analytics-lost-clients.md) |
| `GetAnalyticsClientCounts` | `flow`: Room `analytics_client_counts` for the business and period (`null` until fetched); `refresh`: `GET /api/business/{businessId}/analytics/clients?from=&to=` for the period's first and last day, throttled to 10 minutes per period unless forced, the period's row replaced in Room; 403 `BUSINESS_ANALYTICS_ACCESS_DENIED` (200061, not the owner) → `AccessDenied` | [Get analytics client counts](analytics/get-analytics-client-counts.md) |
| `GetAnalyticsOverview` | local only `flow`: the viewer, the selected period and, per period, `GetAnalyticsReport.flow`, `GetAnalyticsClients.flow` and for the owner `GetAnalyticsTeam.flow` and `GetAnalyticsClientCounts.flow` (Room) in one overview; new clients = added online + by the team for the owner, first visits for anyone else; `refresh`: `GetAnalyticsReport.refresh`, `GetAnalyticsClients.refresh` and for the owner `GetAnalyticsClientCounts.refresh` in parallel, the first failure thrown, `AccessDenied` mapped | [Get analytics overview](analytics/get-analytics-overview.md) |
| `GetAnalyticsEmployee` | local only `flow`: the selected period and, per period, `GetAnalyticsReport.flow` and `GetAnalyticsClients.flow` for one person and `GetAnalyticsTeam.flow` for the whole team (Room) in one overview; new clients = the person's first visits; `refresh`: `GetAnalyticsReport.refresh` and `GetAnalyticsClients.refresh` in parallel, the first failure thrown, `AccessDenied` mapped | [Get analytics employee](analytics/get-analytics-employee.md) |
| `GetAnalyticsClientDetails` | local only `flow`: the scope (the given employee, else the viewer's), the selected period and, per period, `GetAnalyticsReport.flow`, `GetAnalyticsClients.flow`, `GetAnalyticsLostClients.flow` (first three), Room `analytics_client_name` and `client` names, and in the business scope `GetAnalyticsClientCounts.flow` of the period and the one before; new clients = added online + by the team in the business scope, first visits otherwise; top clients and repeated no-shows named, removed left out, first three; `refresh`: `GetAnalyticsReport.refresh`, `GetAnalyticsClients.refresh` → `GetAnalyticsLostClients.refresh` → `POST /api/business/{businessId}/clients/bulk` for the unnamed top clients and no-shows, and in the business scope `GetAnalyticsClientCounts.refresh` for both periods, in parallel, the first failure thrown, `AccessDenied` mapped | [Get analytics client details](analytics/get-analytics-client-details.md) |
| `GetAnalyticsLostClientList` | local only `flow`: the scope (the given employee, else the viewer's), the selected period and, per period, every lost client from `GetAnalyticsLostClients.flow`, removed left out; `refresh`: `GetAnalyticsClients.refresh` → `GetAnalyticsLostClients.refresh`, `AccessDenied` mapped | [Get analytics lost client list](analytics/get-analytics-lost-client-list.md) |

## Authorization

| Use case | Network | Diagram |
|---|---|---|
| `ConfirmSensitiveAction` | `GET challenge + POST /api/auth/passkey/confirm_action` | [Confirm sensitive action](authorization/confirm-sensitive-action.md) |
| `StartTelegramActionConfirmation` | `POST /api/auth/telegram/confirm_action/start` (client web app) | [Start Telegram action confirmation](authorization/start-telegram-action-confirmation.md) |
| `ConfirmActionWithTelegram` | `POST /api/auth/telegram/confirm_action` with the raw `initData` → action confirmation token (client web app) | [Confirm action with Telegram](authorization/confirm-action-with-telegram.md) |
| `GetSignUpLegalDocuments` | `invoke`: persisted cache only; `refresh`: via `GetLegalDocumentVersions`, `GET /api/user/legal` | [Get signup legal documents](authorization/get-sign-up-legal-documents.md) |
| `StartSignUp` | `POST /api/auth/passkey/sign_up/challenge` (also emails the 6-digit code) | [Start sign-up](authorization/start-sign-up.md) |
| `FinishSignUp` | `POST /api/auth/sign_up` with the emailed code and accepted legal-document versions | [Finish sign-up](authorization/finish-sign-up.md) |
| `ResendSignUpCode` | via `StartSignUp`, `POST /api/auth/passkey/sign_up/challenge` with the user data kept in the sign-up session | [Resend sign-up code](authorization/resend-sign-up-code.md) |
| `StartEmailChange` | `POST /api/auth/email` (emails a 6-digit code to the new address); demo → `DemoUpgradeRequired` | [Start email change](authorization/start-email-change.md) |
| `ConfirmEmailChange` | `POST /api/auth/email/confirm`, then writes the confirmed address into the cached `user_profile` | [Confirm email change](authorization/confirm-email-change.md) |
| `ObserveSignUpRejection` | local only: in-memory sign-up session | [Observe sign-up rejection](authorization/observe-sign-up-rejection.md) |
| `SignIn` | `GET /api/auth/passkey/sign_in/challenge`, `POST /api/auth/sign_in` | [Sign in](authorization/sign-in.md) |
| `SignInWithTelegram` | `POST /api/auth/telegram/sign_in` with the raw Mini App `initData` and, for a new user, the accepted legal-document versions | [Sign in with Telegram](authorization/sign-in-with-telegram.md) |
| `SignInWithoutPasskey` | iOS debug builds only: `POST /api/debug/sign_in` with the email and the device, for the guide screenshots | [Sign in without a passkey](authorization/sign-in-without-passkey.md) |
| `StartDemo` | `POST /api/auth/demo` (no auth) with the device, accepted legal-document versions, time zone and optional kind of business; then waits for the sample business and signs in; 429 `DEMO_UNAVAILABLE` → `Unavailable` | [Start demo](authorization/start-demo.md) |
| `ObserveDemo` | local only: the end of the demo from the owned business's `demoDetails` in Room, erased 7 days later, and whether the server or the clock ended it (`demo_ended`) | [Observe demo](authorization/observe-demo.md) |
| `EndSession` | `LogOut`, or `demo_ended := true` for a demo that is over, so it can still be kept | [End session](authorization/end-session.md) |
| `StartDemoUpgrade` | `POST /api/auth/demo/upgrade/challenge` with the name and email, identified by the access token or, once the demo ended, by the stored refresh token (no auth, no retry); keeps the challenge in the in-memory sign-up session; 401 `DEMO_EXPIRED` → `DemoOver`, `NOT_A_DEMO_ACCOUNT` → `NotADemoAccount` | [Start demo upgrade](authorization/start-demo-upgrade.md) |
| `FinishDemoUpgrade` | creates the passkey, `POST /api/auth/demo/upgrade` with it and the emailed code; replaces both tokens, waits for the business to stop being a demo, then refreshes the account | [Finish demo upgrade](authorization/finish-demo-upgrade.md) |
| `StartAccountRecovery` | `POST /api/auth/recovery/start` (no auth, no retry) with the email; the server emails a 6-digit code only if support opened recovery and answers the same either way; keeps the verification in memory | [Start account recovery](authorization/start-account-recovery.md) |
| `FinishAccountRecovery` | `POST /api/auth/recovery/challenge` with the code, creates the passkey, `POST /api/auth/recovery/finish` (no auth, no retry); a retry goes on from the kept challenge and passkey; then signs in; `ACCOUNT_RECOVERY_CLOSED` → `RecoveryClosed` | [Finish account recovery](authorization/finish-account-recovery.md) |
| `InitiateBusinessSuspend` | via `SwitchDashboardBusiness(null)` (local only) and `RefreshBusinessInfo` (`GET /api/business/mine`) | [Initiate business suspend](authorization/initiate-business-suspend.md) |
| `KeepBusinessAccessCached` | local only (via `CacheBusinessAccess`) | [Keep business access cached](authorization/keep-business-access-cached.md) |
| `UnlockClientDatabase` | client web app only, a `SignInAction` run first by `rawFetch`: `GET /api/auth/cache_key`, then the key goes to the SQLite worker; any failure fails the sign-in | [Unlock client database](authorization/unlock-client-database.md) |
| `InitialAppDataFetch` | `publicFetch`: every `PublicDataFetchAction` (feature flags) on every app start, signed in or not; `timestampProtectedFetch`: every `AppStartAction` (local export file cleanup), then `GET /api/user/legal` (every 30 min, or on every start in debug builds and while the local database is in memory); private requests only when authorized; `rawFetch`: every `SignInAction` (web: the database key), then profile, then every `DataFetchAction` (business refresh, then the dashboard business's setup data), then every `BackgroundDataFetchAction` in the application scope (push token, passkeys and per-business `BusinessDataFetchAction` refreshes) | [Initial app data fetch](authorization/initial-app-data-fetch.md) |
| `LogOut` | `DELETE /api/auth/session` first (once, only while a session is stored); bound cleanup includes export status and temporary files | [Log out](authorization/log-out.md) |
| `RefreshToken` | `POST /api/auth/refresh` under the `bookkme-token-refresh` lock (web: also a Web Lock), never retried; 401 → `null` (log out), other errors rethrown with tokens kept | [Refresh token](authorization/refresh-token.md) |
| `UserProfileCRUD` | `GET` / `PATCH /api/user/me` | [User profile CRUD](authorization/user-profile-crud.md) |
| `IsUserLoggedIn`, `GetTokenInfo`, `GetSettingsColorScheme` | local only | [Is user logged in / Get token info / Get settings color scheme](authorization/is-user-logged-in.md) |

## Business

| Use case | Network | Diagram |
|---|---|---|
| `DeleteExpiredBusinessDataExportFiles` | Local only, an `AppStartAction` run on every app start by `InitialAppDataFetch.timestampProtectedFetch`: every cached `business_data_export` row → delete `business_data_exports/<businessId>/` unless READY and unexpired | [Delete expired business data export files](business/delete-expired-business-data-export-files.md) |
| `DownloadBusinessDataExport` | Local READY status of the business (else `NotReady`) → reuse JSON file per business and export; cache miss → `GET /api/business/{id}/export/download` → save through `FileProvider` → return file path for the `Share` destination; `NotFound` → `NotReady` | [Download business data export](business/download-business-data-export.md) |
| `GetBusinessDataExport` | Read-only per-business flow maps expired records to null; ViewModel refreshes on open only for a null or RUNNING first value and polls RUNNING every 10 s (max 30); `refresh` uses `GET /api/business/{id}/export` → clear that business's files unless READY and unexpired → save server response; 404 → forget row and file → `NotOwner` | [Get business data export](business/get-business-data-export.md) |
| `StartBusinessDataExport` | `POST /api/business/{id}/export`; passkey confirmation → clear that business's JSON file → status cache upsert; 404 → forget row and file → `NotOwner` | [Start business data export](business/start-business-data-export.md) |
| `CreateBusiness` | `POST /api/business`; typed backend errors | [Create business](business/create-business.md) |
| `UpdateBusiness` | `PUT /api/business/{id}`; Business Settings retention (12–120 months; cache default 36) + inline validation errors; after a schedule change `GetEmployees.refresh` (followers get the new schedule); extra working days: 200071–200074 → `ExtraWorkDayWithoutWorkHours`, `ExtraWorkDayInPast`, `DuplicateExtraWorkDay`, `ExtraWorkDaysLimitReached`; a picked logo → `PUT /api/business/{id}/logo`, stored in `business_logo` under the returned version, 200065–200068 → `LogoRejected` | [Update business](business/update-business.md) |
| `RefreshBusinessInfo` | `GET /api/business/mine`; cache retention defaults to 36 months | [Refresh business info](business/refresh-business-info.md) |
| `AwaitDemoBusiness` | `GET /api/business/mine` once a second, at most 10 s, until the dashboard business exists and, when it has sample data, its appointments plugin is enabled | [Await demo business](business/await-demo-business.md) |
| `AwaitDemoEnd` | `GET /api/business/mine` once a second, at most 10 s, until the dashboard business is no longer a demo | [Await demo end](business/await-demo-end.md) |
| `ForgetDemo` | local only: clears `isDemo`, `demoStartedAt`, `demoExpiresAt` and `demoKind` of the cached demo business | [Forget demo](business/forget-demo.md) |
| `GetBusinesses` | `POST /api/business/bulk` (ids in chunks of 100), saved into `business`; client web app only | [Get businesses](business/get-businesses.md) |
| `SwitchDashboardBusiness` | `PUT /api/business/{id}/dashboard` (best-effort) | [Switch dashboard business](business/switch-dashboard-business.md) |
| `JoinBusiness` | via `RedeemEmployeeInvitation` | [Join business](business/join-business.md) |
| `EnableAppointmentsPlugin` | `POST /api/appointments/enabled/{businessId}` | [Enable appointments plugin](business/enable-appointments-plugin.md) |
| `IsAppointmentsPluginEnabled` | `GET /api/appointments/enabled/{businessId}` | [Is appointments plugin enabled](business/is-appointments-plugin-enabled.md) |
| `CanEditBusiness` | local only (`business` table) | [Can edit business](business/can-edit-business.md) |
| `GetBusinessLink` | `flow()` observes `business_link`; `refresh()` `GET /api/business/{id}/link` → upsert; `BUSINESS_LINK_NOT_FOUND` → delete row, 404 → delete row + `NotOwner` | [Get business link](business/get-business-link.md) |
| `GetBusinessLogo` | `flow()` observes `business_logo`; `refresh()` compares `business.logoVersion` with the stored version, `GET /api/business/{id}/logo?version=…` → upsert, no logo or `BUSINESS_LOGO_NOT_FOUND` → delete row; `BusinessDataFetchAction` for the dashboard business | [Get business logo](business/get-business-logo.md) |
| `SetBusinessLink` | local name rule check → `PUT /api/business/{id}/link` → upsert `business_link`; typed errors, 404 → `NotOwner`, demo → `DemoUpgradeRequired` | [Set business link](business/set-business-link.md) |
| `ResolveBusinessLink` | local name rule check → `GET /api/business/link/{name}`, no cache; `BUSINESS_LINK_NOT_FOUND` → `NotFound` (client web app) | [Resolve business link](business/resolve-business-link.md) |
| `GetAvailableDashboardFeatures` | local only; `DATA_EXPORT` and `BUSINESS_LINK` only for the owner (`business.ownerId` = cached profile id) | [Get available dashboard features](business/get-available-dashboard-features.md) |
| `ObserveDashboardSetupStatus` | local only; saves `setup_finished_<businessId>` (`dashboard_setup_prefs`) once `Ready`, then stays `Ready` | [Observe dashboard setup status](business/observe-dashboard-setup-status.md) |
| `RefreshDashboardSetupStatus` | via `IsAppointmentsPluginEnabled.refresh`, `GetServices.refresh`, `GetNotificationSettings.refresh`, `GetBusinessLink.refresh` | [Refresh dashboard setup status](business/refresh-dashboard-setup-status.md) |
| `SetWorkHours` | via `UpdateBusiness` only (`PUT /api/business/{id}` with the new days); the owner's own employee follows the whole business schedule, so the backend copies it | [Set work hours](business/set-work-hours.md) |
| `ObserveNotificationsStep` | local only: system permission status (re-checked on app foreground), `notification_settings`, `dashboard_setup_prefs` | [Observe notifications step](business/observe-notifications-step.md) |
| `TurnOnNotifications` | system prompt if not granted (`PermissionDenied`) → `GET /api/notifications/settings` → `PUT /api/notifications/settings` (push + `business.appointments` on) when off | [Turn on notifications](business/turn-on-notifications.md) |
| `SkipNotificationsStep` | local only (`dashboard_setup_prefs`) | [Skip notifications step](business/skip-notifications-step.md) |
| `SyncPushTokenWithPermission` | via `UpdateNotificationToken` on observe and every notification permission change (PUT or DELETE this device's token, only when it differs from the last synced state) | [Sync push token with permission](business/sync-push-token-with-permission.md) |
| `ObserveDashboardBusinessChanges`, `ObserveDashboardBusinessIdChanges`, `ObserveCurrentBusinessId` (×4), `ObserveCurrentBusiness` | local only | [Observe dashboard business](business/observe-dashboard-business-changes.md) |
| `ObserveUserBusinessesChanges` | local only | [Observe user businesses](business/observe-user-businesses-changes.md) |
| `CacheBusinessAccess`, `GetCachedBusinessAccess` | local only: the dashboard business, user id and Appointments plugin state, kept in memory (`InMemoryBusinessAccessDataSource`) | [Cache business access](business/cache-business-access.md) |
| `ObservePushTarget`, `OpenPushTarget` | local only: the target of a tapped push (`PushRouter.open` → `OpenedPushHandler` → `PendingPushTarget`); opening checks the cached businesses (`BusinessUnavailable`) and switches the dashboard business through `SwitchDashboardBusiness` (mobile app) | [Open push target](business/open-push-target.md) |

## Clients

| Use case | Network | Diagram |
|---|---|---|
| `GetClientsList` | `GET /api/business/{businessId}/clients[?cursor=][&query=]` (cursor-paged `PagedSource<ClientsQuery, Client>`; `flow(search)` filters the cache on the device) | [Get clients list](clients/get-clients-list.md) (reference list steps) |
| `GetClient` | `refresh`: `GET /api/business/{businessId}/clients/{id}` (404 `BUSINESS_CLIENT_NOT_EXISTS` removes the cached row → `NotFound`); `flow` observes the row | [Get client](clients/get-client.md) |
| `CreateClient` | `POST /api/business/{businessId}/clients` | [Create client](clients/create-client.md) |
| `ImportClients` | `POST /api/business/{businessId}/clients/import` (one request per 500 entries) | [Import clients](clients/import-clients.md) |
| `GetDeviceContacts` | local only (device address book) | [Get device contacts](clients/get-device-contacts.md) |
| `EditClient` | `PATCH /api/business/{businessId}/clients/{id}`; integrated-client patch | [Edit client](clients/edit-client.md) |
| `SetClientSuspended` | `PATCH /api/business/{businessId}/clients/{id}` with only `suspended`; the returned client saved to Room | [Set client suspended](clients/set-client-suspended.md) |
| `DeleteClient` | passkey confirmation + `DELETE /api/business/{businessId}/clients/{id}` | [Delete client](clients/delete-client.md) |
| `GetClientsPermissions` | local only (`business` and `user_profile` observers; owner-only integrated deletion; appointments view grant and enabled appointments plugin) | [Get clients permissions](clients/get-clients-permissions.md) |
| `ObserveCachedClients` | local only (`client` rows of the business) | [Observe cached clients](clients/observe-cached-clients.md) |

## Services

| Use case | Network | Diagram |
|---|---|---|
| `GetServices` | `GET /api/business/{businessId}/service` through `GetBusinessServices`, for the dashboard business | [Get services](services/get-services.md) |
| `GetBusinessServices` | `GET /api/business/{businessId}/service` for any business (business app and client web app) | [Get business services](services/get-business-services.md) |
| `GetService` | local only | [Get service](services/get-service.md) |
| `CreateService` | `POST /api/business/{businessId}/service` with the picked employee ids (field 9); typed validation errors; saves the picked providers locally | [Create service](services/create-service.md) |
| `EditService` | `PUT /api/business/{businessId}/service/{id}` with the employees who provide it (field 9, none keeps them); typed validation errors; saves the new providers locally | [Edit service](services/edit-service.md) |
| `GetServiceEmployees` | local only (`flow`); `refresh` through `GetEmployees` | [Get service employees](services/get-service-employees.md) |
| `DeleteService` | `DELETE /api/business/{businessId}/service/{id}` | [Delete service](services/delete-service.md) |
| `GetServiceGroups` | `GET /api/business/{businessId}/service_group` | [Get service groups](services/get-service-groups.md) |
| `CreateServiceGroup` | `POST /api/business/{businessId}/service_group` | [Create service group](services/create-service-group.md) |
| `RenameServiceGroup` | `PUT /api/business/{businessId}/service_group/{id}`; typed name errors | [Rename service group](services/rename-service-group.md) |
| `DeleteServiceGroup` | `DELETE /api/business/{businessId}/service_group/{id}` | [Delete service group](services/delete-service-group.md) |
| `CreateQuote` | `POST /api/business/{businessId}/service/quote` | [Create quote](services/create-quote.md) |
| `GetBusinessCurrency` | local only | [Get business currency](services/get-business-currency.md) |
| `GetServicesPermissions` | local only (`business` table via `ObserveUserBusinessesChanges`) | [Get services permissions](services/get-services-permissions.md) |

## Employees

| Use case | Network | Diagram |
|---|---|---|
| `GetEmployees` | `GET /api/business/{businessId}/employee` | [Get employees](employees/get-employees.md) |
| `GetBookableEmployees` | `flow`: Room `bookable_employee` (+ services, schedule; `ClientDatabase` only), in the backend's order; `refresh`: `GET /api/business/{businessId}/employee/bookable` (client web app, any signed-in user), then replaces the business's rows | [Get bookable employees](employees/get-bookable-employees.md) |
| `GetEmployee` | `flow(id)` observes the cached employee; `refresh(businessId, id)` `GET /api/business/{businessId}/employee/{id}` → upsert the `employee` tables (404 `BUSINESS_EMPLOYEE_NOT_EXISTS` → delete the row + `NotFound`), called every time the edit screen opens | [Get employee](employees/get-employee.md) |
| `UpdateEmployee` | `PUT /api/business/{businessId}/employee/{id}` + `PUT /api/business/{businessId}/employee/{id}/permissions` (parallel; permissions skipped for the owner); label trimmed, blank → `null`, over 100 characters → `LabelTooLong` before any request; `scheduleFollowing` sent with the followed parts of the cached business schedule (`GetBusinesses.flow`), 200070 → `ScheduleFollowsBusiness`; extra working days: 200075–200078 → `ExtraWorkDayWithoutWorkHours`, `ExtraWorkDayInPast`, `DuplicateExtraWorkDay`, `ExtraWorkDaysLimitReached` | [Update employee](employees/update-employee.md) |
| `ObserveBusinessSchedule` | local only: the business's schedule (`GetBusinesses.flow`, Room `business`), `null` when not cached | [Observe business schedule](employees/observe-business-schedule.md) |
| `SetEmployeeSuspension` | `PUT /api/business/{businessId}/employee/{id}/suspension` | [Set employee suspension](employees/set-employee-suspension.md) |
| `SaveServiceProviders` | local only: gives the service to exactly the given cached employees and takes it from the rest (`employee_service_snapshot`) | [Save service providers](employees/save-service-providers.md) |
| `GetAssignableServices` | via `GetServices` | [Get assignable services](employees/get-assignable-services.md) |
| `IsBusinessOwner` | local only (`business` table via `ObserveUserBusinessesChanges`; current-user overload also `UserProfileCRUD`) | [Is business owner](employees/is-business-owner.md) |
| `CanEditEmployees` | local only (`business` table via `ObserveUserBusinessesChanges`) | [Can edit employees](employees/can-edit-employees.md) |
| `GetEmployeeInvitations` | `GET /api/business/{businessId}/employee_invitation` | [Get employee invitations](employees/get-employee-invitations.md) |
| `CreateEmployeeInvitation` | `POST /api/business/{businessId}/employee_invitation` | [Create employee invitation](employees/create-employee-invitation.md) |
| `RevokeEmployeeInvitation` | `POST /api/business/{businessId}/employee_invitation/{id}/revoke` | [Revoke employee invitation](employees/revoke-employee-invitation.md) |
| `RedeemEmployeeInvitation` | `POST /api/business/employee_invitation/redeem` | [Redeem employee invitation](employees/redeem-employee-invitation.md) |

## Appointments

| Use case | Network | Diagram |
|---|---|---|
| `GetAppointmentsForBusiness` | `GET /api/appointments/list/{businessId}?date=[&employeeId=]` | [Get appointments for business](appointments/get-appointments-for-business.md) |
| `GetAppointment` | `flow(id)` observes Room (`null` while absent); `refresh(id)` fetches and caches `GET /api/appointments/{id}`; shared `NotFound` → use-case `NotFound` | [Get appointment](appointments/get-appointment.md) |
| `GetAppointmentHistory` | `GET /api/appointments/history/{businessId}[?cursor=][&query=][&clientId=][&employeeId=][&status=…][&from=][&to=][&reference=]` (cursor-paged `PagedSource<AppointmentHistoryQuery, Appointment>`, cached in `appointment` within each unfiltered page's dates; `flow(query)` applies the filter in the Room query and the search on the device; a seven-digit search is sent and matched as the booking reference) | [Get appointment history](appointments/get-appointment-history.md) |
| `CreateAppointment` | fresh service quote + `POST /api/appointments/instant`; refresh on mismatch; UI reconciles selected services from cache | [Create appointment](appointments/create-appointment.md) |
| `UpdateAppointment` | `PUT /api/appointments/{id}` from Reschedule and the Edit appointment screen; UI reloads after conflict or closed edit window | [Update appointment](appointments/update-appointment.md) |
| `CancelAppointment` | `POST /api/appointments/{id}/cancel` from the Edit appointment screen; UI reloads after closed edit window | [Cancel appointment](appointments/cancel-appointment.md) |
| `CompleteAppointment` | `POST /api/appointments/{id}/complete`; UI reloads after closed edit window | [Complete appointment](appointments/complete-appointment.md) |
| `MarkAppointmentNoShow` | `POST /api/appointments/{id}/no-show`; UI reloads after closed edit window | [Mark appointment as no-show](appointments/mark-appointment-no-show.md) |
| `GetAssignedAppointmentRequests` | `GET /api/appointments/request/history/{businessId}?employeeId=&status=PENDING&order=SOONEST_FIRST[&cursor=]` (cursor-paged: `refresh` replaces the cache with the first page, `loadMore(cursor)` appends; the screen's `ListPager` holds the cursor); each request is stored with the appointments blocking it (`conflicts`); an `appointment.request_created` push received while the app is open calls `refresh` after a 1 s debounce (mobile app) | [Get assigned appointment requests](appointments/get-assigned-appointment-requests.md) |
| `GetAppointmentRequest` | `flow(id)` observes one request in Room (`null` while absent); `refresh(id)` fetches and caches `GET /api/appointments/request/{id}`; 404 → `NotFound` | [Get appointment request](appointments/get-appointment-request.md) |
| `UpdateAppointmentRequest` | `PUT /api/appointments/request/{id}`, saves the changed request to Room, still pending; the Request screen approves it next | [Update appointment request](appointments/update-appointment-request.md) |
| `CreateAppointmentRequest` | `POST /api/appointments/request` (`ONLINE_BOOKING_PAUSED` → `OnlineBookingPaused`, `BOOKING_TOO_FAR_AHEAD` → `TooFarAhead`, `BOOKING_TOO_SOON` → `TooSoon`, `BUSINESS_CLIENT_SUSPENDED` → `ClientSuspended`) | [Create appointment request](appointments/create-appointment-request.md) |
| `ApproveAppointmentRequest` | `POST /api/appointments` (422 `BookingServerError`: `TimeNotAllowed` / `EmployeeTimeNotAllowed` carry the day's `workingHours`); then marks the stored requests the new appointment blocks | [Approve appointment request](appointments/approve-appointment-request.md) |
| `DeclineAppointmentRequest` | `POST /api/appointments/request/{id}/decline` | [Decline appointment request](appointments/decline-appointment-request.md) |
| `ObservePushedScheduleDay` | local only: the `AppointmentDay` target of a tapped day summary push in `PendingPushTarget` for the current business, consumed as `SCHEDULE` once the schedule shows the day, removed when the dashboard has consumed it too (mobile app) | [Observe pushed schedule day](appointments/observe-pushed-schedule-day.md) |
| `DismissAppointmentRequestNotification` | local only: removes the request's push (`appointment_request:<requestId>`) when a data-only `appointment.request_resolved` push arrives, routed by `PushRouter` to `AppointmentRequestResolvedPushHandler` (mobile app) | [Dismiss appointment request notification](appointments/dismiss-appointment-request-notification.md) |
| `GetClientAppointmentRequest` | local only: one of the client's requests by id, any status (Room `appointment_request`), with the `businessName` the backend sent; no client route reads one request (client web app) | [Get client appointment request](appointments/get-client-appointment-request.md) |
| `GetClientAppointment` | local only: one of the client's appointments by id, any status (Room `appointment`), with the `businessName` the backend sent; no client route reads one appointment (client web app) | [Get client appointment](appointments/get-client-appointment.md) |
| `WithdrawAppointmentRequest` | `POST /api/appointments/request/{id}/withdraw`, then sets the cached request to `CANCELLED` (best effort); 404 → `NotFound`, 300008 → `AlreadyApproved`, 300007 → `AlreadyDeclined` (client web app) | [Withdraw appointment request](appointments/withdraw-appointment-request.md) |
| `GetAppointmentFeatureFlags` | `GET /api/appointments/flags` (public, no `Authorization`; a `PublicDataFetchAction` run on every app start, signed in or not); `flow` emits the flags stored as on in `appointment_feature_flags_prefs` | [Get appointment feature flags](appointments/get-appointment-feature-flags.md) |
| `GetAppointmentSettings` | `GET /api/appointments/settings/{businessId}` | [Get appointment settings](appointments/get-appointment-settings.md) |
| `UpdateAppointmentSettings` | `PUT /api/appointments/settings/{businessId}` (`CLIENT_REMINDERS_INVALID` → `ClientRemindersInvalid`, `MIN_BOOKING_NOTICE_INVALID` → `MinBookingNoticeInvalid`) | [Update appointment settings](appointments/update-appointment-settings.md) |
| `ResumeOnlineBooking` | `GET /api/appointments/settings/{businessId}`, then, while paused, `PUT /api/appointments/settings/{businessId}` with `onlineBookingPaused = false`; the result saved to Room (Home's Resume) | [Resume online booking](appointments/resume-online-booking.md) |
| `GetAppointmentOptions` | composes `GetServices.refresh` | [Get appointment options](appointments/get-appointment-options.md) |
| `GetClientSnapshot` | local only: the picked client from Room through `GetClient` | [Get client snapshot](appointments/get-client-snapshot.md) |
| `ObserveBusinessEmployees` | local only: the dashboard business's employees from Room through `GetEmployees.flow` | [Observe business employees](appointments/observe-business-employees.md) |
| `ObserveAppointmentOptions` | local only | [Observe appointment options](appointments/observe-appointment-options.md) |
| `GetUpcomingBookings` | `GET /api/appointments/upcoming` (each booking with its `businessName`); deletes missing cached bookings only within the dates the 2 + 2 response covers (client web app) | [Get upcoming bookings](appointments/get-upcoming-bookings.md) |
| `GetClientBookings` | `GET /api/appointments/mine` and `GET /api/appointments/request/mine` (each cursor-paged, merged into one page cut at the last date of a list with more pages; `UPCOMING` by `period=UPCOMING` and active statuses, `PAST` by finished statuses); each booking carries its `businessName`; each page replaces the cached dates it covers (client web app) | [Get client bookings](appointments/get-client-bookings.md) |
| `GetSavedBusinesses` | `GET /api/appointments/businesses` + `GetBusinesses.refresh` (client web app) | [Get saved businesses](appointments/get-saved-businesses.md) |
| `SaveBusiness` | `POST /api/appointments/businesses/{businessId}`, then refreshes the saved list (client web app) | [Save business](appointments/save-business.md) |
| `GetFreeSlots` | `POST /api/appointments/slots` (network only, not cached: free slots go stale quickly; client web app; `ONLINE_BOOKING_PAUSED` → `OnlineBookingPaused`) | [Get free slots](appointments/get-free-slots.md) |
| `GetBookingInfo` | `flow`: Room `booking_info` (`ClientDatabase`); `refresh`: `GET /api/appointments/booking-info/{businessId}`, upserted and returned (note, `onlineBookingPaused`, `maxBookingDaysAhead` and `minBookingNoticeMinutes`), row deleted and `Error.AppointmentsNotEnabled` on 404 (client web app) | [Get booking info](appointments/get-booking-info.md) |

## Settings

| Use case | Network | Diagram |
|---|---|---|
| `DeleteExpiredPersonalDataExportFile` | Local only, an `AppStartAction` run on every app start by `InitialAppDataFetch.timestampProtectedFetch`: cached `personal_data_export` row → delete `personal_data_exports/` unless READY and unexpired | [Delete expired personal data export file](settings/delete-expired-personal-data-export-file.md) |
| `DownloadPersonalDataExport` | Local READY status (else `NotReady`) → reuse JSON file per export; cache miss → `GET /api/user/export/download` → save through `FileProvider` → return file path for the `Share` destination; `NotFound` → `NotReady` | [Download personal data export](settings/download-personal-data-export.md) |
| `GetPersonalDataExport` | Read-only flow maps expired records to null; ViewModel refreshes on open only for a null or RUNNING first value and polls RUNNING every 10 s (max 30); `refresh` always uses `GET /api/user/export` → clear personal files unless READY and unexpired → save server response | [Get personal data export](settings/get-personal-data-export.md) |
| `StartPersonalDataExport` | Mobile: `POST /api/user/export`; passkey confirmation → clear all personal export JSON files → status cache upsert. Client web app: sends a Telegram chat confirmation only | [Start personal data export](settings/start-personal-data-export.md) |
| `CompleteTelegramConfirmation` | Client web app only: `ConfirmActionWithTelegram` token → `DELETE /api/auth/account` (schedules the deletion, session kept), or `POST /api/user/export` → clear export files → status cache upsert | [Complete Telegram confirmation](settings/complete-telegram-confirmation.md) |
| `AcceptLegalDocuments` | `POST /api/user/me/legal`; explicit pending-version acceptance in Settings → Privacy | [Accept legal documents](settings/accept-legal-documents.md) |
| `GetLegalDocumentStatuses` | `flow`: Room statuses; `refresh`: `GET /api/user/me/legal` → transactional Room replacement; Privacy screen review and post-acceptance refresh; dashboard "Action required" row status | [Get legal document statuses](settings/get-legal-document-statuses.md) |
| `GetLegalDocumentVersions` | `GET /api/user/legal`, limited to the app's `LegalDocumentAudience` (the client web app drops the data processing agreement) | [Get legal document versions](settings/get-legal-document-versions.md) |
| `GetSettings` | local-first; `flow`: stored profile and colour scheme only, observed by the Settings tab | [Get settings](settings/get-settings.md) |
| `EditProfile` | `PATCH /api/user/me` with the name and optional phone (blank clears it), the stored email unchanged; contact-conflict and email-verification errors | [Edit profile](settings/edit-profile.md) |
| `GetColorScheme`, `UpdateColorScheme` | local only | [Get / update color scheme](settings/get-color-scheme.md) |
| `GetCrashReportingEnabled`, `UpdateCrashReportingEnabled` | local only, through the platform `CrashReporter` (Firebase Crashlytics); every change deletes unsent reports | [Get / update crash reporting](settings/get-crash-reporting-enabled.md) |
| `ObserveWorksInBusiness` | local only: whether a cached business has the user as employee, through `ObserveUserBusinessesChanges` (mobile app); always `false` in the client web app | [Observe works in business](settings/observe-works-in-business.md) |
| `GetNotificationSettings` | `GET /api/notifications/settings` | [Get notification settings](settings/get-notification-settings.md) |
| `UpdateNotificationSettings` | `PUT /api/notifications/settings` | [Update notification settings](settings/update-notification-settings.md) |
| `UpdateNotificationToken` | `PUT /api/notifications/{deviceUuid}/token` while the notification permission is granted, `DELETE /api/notifications/{deviceUuid}/token` otherwise; skipped while `notification_prefs` marks that state as synced for this device less than 7 days ago | [Update notification token](settings/update-notification-token.md) |
| `GetAvailablePasskeys`, `DeletePasskey` | `GET /api/auth/passkey` (then tells the passkey provider the accepted passkeys), `DELETE /api/auth/passkey/{id}` | [Delete passkey / Get available passkeys](settings/delete-passkey.md) |
| `LogOutAccount` | `LogOut` for a log-out the user confirmed in Settings, also when a demo is over | [Log out account](settings/log-out-account.md) |
| `ObserveDemoAccount` | local only: the end and erase dates of a demo account | [Observe demo account](settings/observe-demo-account.md) |
| `CreateNewPasskey` | `GET /api/auth/passkey/add/challenge`, `POST /api/auth/passkey/add/finish`; typed backend errors | [Create new passkey](settings/create-new-passkey.md) |
| `GetAccountDeletion` | `flow`: `account_deletion_prefs`; `refresh`: `GET /api/auth/account/deletion` → saved, removed when none is pending | [Get account deletion](settings/get-account-deletion.md) |
| `RequestAccountDeletion` | Mobile: passkey action confirmation + `DELETE /api/auth/account` (schedules the deletion 7 days ahead) → `account_deletion_prefs` date; typed backend errors (18 → `DeletionOnHold`). Client web app: sends a Telegram chat confirmation only | [Request account deletion](settings/request-account-deletion.md) |
| `CancelAccountDeletion` | `DELETE /api/auth/account/deletion` → `account_deletion_prefs` date removed | [Cancel account deletion](settings/cancel-account-deletion.md) |

## Booking

The client web app's booking flow. Booking presentation depends only on these use cases; they wrap the business and
services (and the employees') use cases and keep what the client approved per business in memory.

| Use case | Network | Diagram |
|---|---|---|
| `GetBookingCatalog` | via `GetBusinesses` (`POST /api/business/bulk`), `GetBusinessServices` (`GET /api/business/{businessId}/service`) and `GetBookingInfo` (`GET /api/appointments/booking-info/{businessId}`, for `isOnlineBookingPaused`; no appointments reads as not paused), refreshed in parallel; available services only | [Get booking catalog](booking/get-booking-catalog.md) |
| `GetBookingPreparation` | local only: in-memory approved services per business (`InMemoryBookingPreparationDataSource`, cleared on logout) matched against `GetBusinessServices.flow`, each with the price it was approved at beside its current one | [Get booking preparation](booking/get-booking-preparation.md) |
| `SetBookingServices` | local only: replaces the business's in-memory services with the ones approved on Continue, each with the price it was shown at (forgets the specialist) | [Set booking services](booking/set-booking-services.md) |
| `GetBookingSpecialists` | `flow`: `GetBookableEmployees.flow` (Room `bookable_employee`) combined with the in-memory approved services (`InMemoryBookingPreparationDataSource`), keeping those who do every approved service; `refresh`: `GetBookableEmployees.refresh` (`GET /api/business/{businessId}/employee/bookable`, saved to Room), filtered the same way | [Get booking specialists](booking/get-booking-specialists.md) |
| `SetBookingSpecialist` | local only: saves the picked specialist in the business's in-memory booking preparation (forgets a time picked for another specialist) | [Set booking specialist](booking/set-booking-specialist.md) |
| `GetBookingTimetable` | `flow`: local only: business name, time zone, closed days and the extra working days that open them (`GetBusinesses.flow`, Room `business`), the picked specialist (`GetBookableEmployees.flow`, Room `bookable_employee`) and the booking limit (`GetBookingInfo.flow`, Room `booking_info`, 730 days when not cached); `refresh`: `GetBusinesses.refresh` (`POST /api/business/bulk`) and `GetBookableEmployees.refresh` (`GET /api/business/{businessId}/employee/bookable`) in parallel, `Error.BusinessNotFound` when no business returns | [Get booking timetable](booking/get-booking-timetable.md) |
| `GetBookingSlots` | via `GetFreeSlots` (`POST /api/appointments/slots`) for the approved services and specialist (`Error.SelectionInvalid` when either is missing or the backend rejects the services); times in the passed timetable's time zone, business-closed days marked from it; `OnlineBookingPaused` after refreshing the business's booking info through `GetBookingInfo.refresh` (failure dropped) | [Get booking slots](booking/get-booking-slots.md) |
| `SetBookingSlot` | local only: saves the picked time's start in the business's in-memory booking preparation | [Set booking slot](booking/set-booking-slot.md) |
| `GetBusinessMessage` | via `GetBookingInfo`: `flow` the business's cached note to clients (trimmed, `null` when blank or not cached), `refresh` `GET /api/appointments/booking-info/{businessId}` saved to Room (`Error.BookingUnavailable` on 404) | [Get business message](booking/get-business-message.md) |
| `SendBookingRequest` | via `CreateQuote` (`POST /api/business/{businessId}/service/quote`, each service once per unit, checked against the shown prices and durations before use) and `CreateAppointmentRequest` (`POST /api/appointments/request`) for the services, specialist and time `GetBookingPreparation` shows (`ServicesChanged` when a picked service is no longer offered); errors folded into `TimeUnavailable`, `PendingRequestsLimitReached`, `PricesChanged`, `ServicesChanged`, `SpecialistUnavailable`, `OfferExpired`, `ServicesInvalid`, `BookingUnavailable`, `DemoAccount`, `ClientSuspended`, `OnlineBookingPaused`, `TooFarAhead` and `TooSoon` (refreshing the business's booking info through `GetBookingInfo.refresh` first, failure dropped; `TooSoon` then forgets the picked time), `PricesChanged` and `ServicesChanged` refreshing the business's services through `GetBusinessServices.refresh` (`GET /api/business/{businessId}/service`, saved to Room) first (`SelectionIncomplete` when anything is missing); clears the business's in-memory booking preparation on success, then refreshes the client's upcoming bookings through `GetUpcomingBookings.refresh` (`GET /api/appointments/upcoming`, saved to Room, failure dropped) so Home shows the pending request | [Send booking request](booking/send-booking-request.md) |
| `GetSentBooking` | local only: finds the sent request (business, specialist, start) among `GetUpcomingBookings.flow` (Room `appointment`/`appointment_request`), its time, specialist, services by group, total and status; `null` until cached | [Get sent booking](booking/get-sent-booking.md) |
| `GetBookingRequestDetails` | local only: one request by id, any status, via `GetClientAppointmentRequest` (Room `appointment_request`): business, specialist, times, the client's note, services with their prices, total, status (waiting, confirmed, declined, closed) and booking reference; `null` while not cached | [Get booking request details](booking/get-booking-request-details.md) |
| `GetBookingAppointmentDetails` | local only: one appointment by id, any status, via `GetClientAppointment` (Room `appointment`): the same summary with the client's `clientNote`, status (confirmed, completed, cancelled, missed) and booking reference; `null` while not cached | [Get booking appointment details](booking/get-booking-appointment-details.md) |
| `GetBookingBusiness` | via `GetBusinesses`: `flow` the cached business of a booking (Room `business`): name, description, logo, address, location and filled in contacts, `null` while not cached; `refresh` `POST /api/business/bulk` saves it | [Get booking business](booking/get-booking-business.md) |
| `GetBookings` | via `GetClientBookings` (`GET /api/appointments/mine`, `GET /api/appointments/request/mine`, Room `appointment`/`appointment_request`): the client's upcoming or past bookings as `BookingOverview`s (summary and request or appointment status), paged with one cursor | [Get bookings](booking/get-bookings.md) |
| `WithdrawBookingRequest` | via `WithdrawAppointmentRequest` (`POST /api/appointments/request/{id}/withdraw`, cached request set to `CANCELLED`); an already answered request folds into `AlreadyConfirmed` or `NoLongerPending` after refreshing the upcoming bookings through `GetUpcomingBookings.refresh` (`GET /api/appointments/upcoming`, failure dropped) | [Withdraw booking request](booking/withdraw-booking-request.md) |

## Use cases composed of other use cases

| Use case | Calls |
|---|---|
| [Finish sign-up](authorization/finish-sign-up.md), [Sign in](authorization/sign-in.md), [Sign in with Telegram](authorization/sign-in-with-telegram.md) | `InitialAppDataFetch.rawFetch` |
| [Sign in without a passkey](authorization/sign-in-without-passkey.md) | `IsUserLoggedIn`, `InitialAppDataFetch.rawFetch` |
| [Start demo](authorization/start-demo.md) | `AwaitDemoBusiness` (cross-feature), `InitialAppDataFetch.rawFetch` |
| [Observe demo](authorization/observe-demo.md) | `ObserveUserBusinessesChanges` (cross-feature), `UserProfileCRUD.observe` |
| [Start demo upgrade](authorization/start-demo-upgrade.md) | `ForgetDemo` (cross-feature, only for `NotADemoAccount`) |
| [Finish demo upgrade](authorization/finish-demo-upgrade.md) | `ForgetDemo` and `AwaitDemoEnd` (cross-feature), `InitialAppDataFetch.rawFetch` |
| [Finish account recovery](authorization/finish-account-recovery.md) | `InitialAppDataFetch.rawFetch` |
| [End session](authorization/end-session.md) | `ObserveDemo`, `LogOut` |
| [Refresh token](authorization/refresh-token.md) | `GetTokenInfo` |
| [Log out account](settings/log-out-account.md) | `LogOut` (cross-feature wrapper) |
| [Observe demo account](settings/observe-demo-account.md) | `ObserveDemo` (cross-feature wrapper) |
| [Resend sign-up code](authorization/resend-sign-up-code.md) | `StartSignUp` |
| [Observe analytics period](analytics/observe-analytics-period.md) | `GetAppointmentSettings.flow` (cross-feature, time zone only) |
| [Get analytics days](analytics/get-analytics-days.md) | `refresh`: `GetAppointmentSettings.flow` (cross-feature, time zone only) |
| [Get analytics report](analytics/get-analytics-report.md) | `flow`: `GetAnalyticsDays.flow`, `GetAppointmentSettings.flow`, `GetEmployees.flow`, `GetBusinessServices.flow`, `ObserveUserBusinessesChanges` (cross-feature); `refresh`: `GetAnalyticsDays.refresh` |
| [Get analytics team](analytics/get-analytics-team.md) | `flow`: `GetAnalyticsDays.flow`, `GetAppointmentSettings.flow`, `GetEmployees.flow`, `ObserveUserBusinessesChanges` (cross-feature); `refresh`: `GetAnalyticsDays.refresh` |
| [Get analytics viewer](analytics/get-analytics-viewer.md) | `ObserveUserBusinessesChanges`, `UserProfileCRUD` (cross-feature) |
| [Get analytics clients](analytics/get-analytics-clients.md) | `flow`: `GetAnalyticsVisits.flow`, `GetAppointmentSettings.flow` (cross-feature, time zone only); `refresh`: `GetAnalyticsVisits.refresh` |
| [Get analytics lost clients](analytics/get-analytics-lost-clients.md) | `flow`, `refresh`: `GetAnalyticsVisits.flow`, `GetAppointmentSettings.flow`, `ObserveCachedClients` (cross-feature) |
| [Get analytics overview](analytics/get-analytics-overview.md) | `flow`: `ObserveAnalyticsPeriod.flow`, `GetAnalyticsViewer`, `GetAnalyticsReport.flow`, `GetAnalyticsTeam.flow`, `GetAnalyticsClients.flow`, `GetAnalyticsClientCounts.flow`; `refresh`: `GetAnalyticsViewer`, `GetAnalyticsReport.refresh`, `GetAnalyticsClients.refresh`, `GetAnalyticsClientCounts.refresh` |
| [Get analytics employee](analytics/get-analytics-employee.md) | `flow`: `ObserveAnalyticsPeriod.flow`, `GetAnalyticsReport.flow`, `GetAnalyticsTeam.flow`, `GetAnalyticsClients.flow`; `refresh`: `GetAnalyticsReport.refresh`, `GetAnalyticsClients.refresh` |
| [Get analytics client details](analytics/get-analytics-client-details.md) | `flow`: `ObserveAnalyticsPeriod.flow`, `GetAnalyticsViewer`, `GetAnalyticsReport.flow`, `GetAnalyticsClients.flow`, `GetAnalyticsClientCounts.flow`, `GetAnalyticsLostClients.flow`, `ObserveCachedClients` (cross-feature); `refresh`: `GetAnalyticsViewer`, `GetAnalyticsReport.refresh`, `GetAnalyticsClients.refresh`, `GetAnalyticsLostClients.refresh`, `GetAnalyticsClientCounts.refresh` |
| [Get analytics lost client list](analytics/get-analytics-lost-client-list.md) | `flow`: `ObserveAnalyticsPeriod.flow`, `GetAnalyticsViewer`, `GetAnalyticsLostClients.flow`; `refresh`: `GetAnalyticsViewer`, `GetAnalyticsClients.refresh`, `GetAnalyticsLostClients.refresh` |
| [Get signup legal documents](authorization/get-sign-up-legal-documents.md) | `refresh`: `GetLegalDocumentVersions` (cross-feature wrapper); `invoke`: local cache only |
| [Initiate business suspend](authorization/initiate-business-suspend.md) | `SwitchDashboardBusiness`, `RefreshBusinessInfo` (cross-feature wrapper) |
| [Keep business access cached](authorization/keep-business-access-cached.md) | `CacheBusinessAccess` (cross-feature wrapper) |
| [Cache business access](business/cache-business-access.md) | `ObserveDashboardBusinessChanges`, `IsAppointmentsPluginEnabled.flow`, `UserProfileCRUD.observe` |
| [Initial app data fetch](authorization/initial-app-data-fetch.md) | `GetSignUpLegalDocuments.refresh` before the authorization check, `UserProfileCRUD`; every other feature through the `core:domain` fetch triggers (`PublicDataFetchAction`, `AppStartAction`, `SignInAction`, `DataFetchAction`, `BackgroundDataFetchAction`), bound like `LogOutAction`: `GetAppointmentFeatureFlags`, `UnlockClientDatabase` (web), `DeleteExpiredPersonalDataExportFile`, `DeleteExpiredBusinessDataExportFiles`, `DashboardSetupDataFetch` → `RefreshBusinessInfo` + `RefreshDashboardSetupStatus`, `UpdateNotificationToken`, `GetAvailablePasskeys` (mobile), `DashboardBusinessDataFetch` → `BusinessDataFetchAction`: `GetServiceGroups`, `GetClientsList`, `GetEmployees`, `GetAppointmentSettings` |
| [Create business](business/create-business.md) | `RefreshBusinessInfo.refreshAndSelect`, `SwitchDashboardBusiness` |
| [Open push target](business/open-push-target.md) | `SwitchDashboardBusiness` |
| [Redeem employee invitation](employees/redeem-employee-invitation.md) | `RefreshBusinessInfo.refreshAndSelect`, `SwitchDashboardBusiness` |
| [Join business](business/join-business.md) | `RedeemEmployeeInvitation` (cross-feature wrapper) |
| [Refresh business info](business/refresh-business-info.md) | `IsAppointmentsPluginEnabled.refresh` per business |
| [Await demo business](business/await-demo-business.md) | `RefreshBusinessInfo`, `ObserveDashboardBusinessChanges`, `IsAppointmentsPluginEnabled.flow` |
| [Await demo end](business/await-demo-end.md) | `RefreshBusinessInfo`, `ObserveDashboardBusinessChanges` |
| [Get available dashboard features](business/get-available-dashboard-features.md) | `ObserveDashboardBusinessChanges`, `IsAppointmentsPluginEnabled.flow`, `UserProfileCRUD.observe` |
| [Download business data export](business/download-business-data-export.md) | `GetBusinessDataExport.flow` |
| [Observe dashboard setup status](business/observe-dashboard-setup-status.md) | `BusinessDataSource.observeUserBusinessInfoInDb` (business + selection snapshot), `IsAppointmentsPluginEnabled.flow`, `GetServices.flow` (cross-feature), `ObserveNotificationsStep`, `GetBusinessLink.flow`, `UserProfileCRUD.observe` (cross-feature), `DashboardSetupDataSource.observeSetupFinished` |
| [Refresh dashboard setup status](business/refresh-dashboard-setup-status.md) | `IsAppointmentsPluginEnabled.refresh`, `GetServices.refresh`, `GetNotificationSettings.refresh` (cross-feature), `GetBusinessLink.refresh` |
| [Set work hours](business/set-work-hours.md) | `UpdateBusiness` |
| [Update business](business/update-business.md) | `GetEmployees.refresh` (employees feature, cross-feature wrapper) |
| [Observe notifications step](business/observe-notifications-step.md) | `GetNotificationSettings.flow` (settings feature) |
| [Turn on notifications](business/turn-on-notifications.md) | `GetNotificationSettings.refresh`, `UpdateNotificationSettings` (settings feature) |
| [Sync push token with permission](business/sync-push-token-with-permission.md) | `UpdateNotificationToken` (settings feature) |
| [Get appointment options](appointments/get-appointment-options.md) | `GetServices.refresh` |
| [Get client snapshot](appointments/get-client-snapshot.md) | `GetClient` (clients feature, cross-feature wrapper) |
| [Observe business employees](appointments/observe-business-employees.md) | `GetEmployees.flow` (employees feature, cross-feature wrapper) |
| [Observe appointment options](appointments/observe-appointment-options.md) | `GetServices.flow` |
| [Save business](appointments/save-business.md) | `GetSavedBusinesses.refresh` |
| [Get saved businesses](appointments/get-saved-businesses.md) | `GetBusinesses.flow`, `GetBusinesses.refresh` (cross-feature, business) |
| [Get services](services/get-services.md) | `ObserveDashboardBusinessChanges`, `GetBusinessServices` |
| [Get assignable services](employees/get-assignable-services.md) | `GetServices` (cross-feature wrapper) |
| [Is business owner](employees/is-business-owner.md) | `ObserveUserBusinessesChanges` (cross-feature wrapper) |
| [Create appointment](appointments/create-appointment.md) | `CreateQuote`, `GetServices.refresh` on mismatch, `ObserveUserBusinessesChanges` for the default employee |
| [Can edit employees](employees/can-edit-employees.md) | `ObserveUserBusinessesChanges`, `GetCachedBusinessAccess` for `snapshot()` (cross-feature wrapper) |
| [Observe works in business](settings/observe-works-in-business.md) | `ObserveUserBusinessesChanges` (cross-feature wrapper) |
| [Get clients permissions](clients/get-clients-permissions.md) | `ObserveUserBusinessesChanges`, `IsAppointmentsPluginEnabled.flow`, `UserProfileCRUD.observe`, `GetCachedBusinessAccess` for `snapshot()` (cross-feature wrapper) |
| [Get services permissions](services/get-services-permissions.md) | `ObserveUserBusinessesChanges`, `GetCachedBusinessAccess` for `snapshot()` (cross-feature wrapper) |
| [Get service employees](services/get-service-employees.md) | `ObserveUserBusinessesChanges` (business), `GetEmployees.flow`/`refresh` (employees) (cross-feature wrapper) |
| [Create service](services/create-service.md), [Edit service](services/edit-service.md) | `SaveServiceProviders` (employees) |
| [Update employee](employees/update-employee.md) | `IsBusinessOwner`, `GetBusinesses.flow` (business, cross-feature) |
| [Observe business schedule](employees/observe-business-schedule.md) | `GetBusinesses.flow` (business, cross-feature wrapper) |
| [Is business owner](employees/is-business-owner.md), [Get settings](settings/get-settings.md), [Edit profile](settings/edit-profile.md), [Get notification settings](settings/get-notification-settings.md) | `UserProfileCRUD` |
| [Create new passkey](settings/create-new-passkey.md) | `GetAvailablePasskeys` |
| [Get booking catalog](booking/get-booking-catalog.md) | `GetBusinesses.flow`/`refresh` (business), `GetBusinessServices.flow`/`refresh` (services), `GetBookingInfo.flow`/`refresh` (appointments) (cross-feature wrapper) |
| [Get booking preparation](booking/get-booking-preparation.md) | `GetBusinessServices.flow` (cross-feature) |
| [Get booking specialists](booking/get-booking-specialists.md) | `GetBookableEmployees` (employees) (cross-feature wrapper) |
| [Get booking timetable](booking/get-booking-timetable.md) | `GetBusinesses.flow`/`refresh` (business), `GetBookableEmployees.flow`/`refresh` (employees), `GetBookingInfo.flow` (appointments) (cross-feature) |
| [Get booking slots](booking/get-booking-slots.md) | `GetFreeSlots` and `GetBookingInfo.refresh` (appointments) (cross-feature wrapper) |
| [Approve appointment request](appointments/approve-appointment-request.md) | `GetAppointmentSettings.flow` |
| [Send booking request](booking/send-booking-request.md) | `GetBookingPreparation`, `CreateQuote` and `GetBusinessServices.refresh` (services), `CreateAppointmentRequest`, `GetBookingInfo.refresh` and `GetUpcomingBookings.refresh` (appointments) (cross-feature wrapper) |
| [Get business message](booking/get-business-message.md) | `GetBookingInfo` (appointments) (cross-feature wrapper) |
| [Get sent booking](booking/get-sent-booking.md) | `GetUpcomingBookings.flow` (appointments) (cross-feature wrapper) |
| [Get booking business](booking/get-booking-business.md) | `GetBusinesses.flow`/`refresh` (business) (cross-feature wrapper) |
| [Get booking request details](booking/get-booking-request-details.md) | `GetClientAppointmentRequest.flow` (appointments) (cross-feature wrapper) |
| [Get booking appointment details](booking/get-booking-appointment-details.md) | `GetClientAppointment.flow` (appointments) (cross-feature wrapper) |
| [Get bookings](booking/get-bookings.md) | `GetClientBookings.flow`/`refresh`/`loadMore` (appointments) (cross-feature wrapper) |
| [Withdraw booking request](booking/withdraw-booking-request.md) | `WithdrawAppointmentRequest` and `GetUpcomingBookings.refresh` (appointments) (cross-feature wrapper) |
| every `Get*.flow()` list | `ObserveDashboardBusinessChanges` |
| [Request account deletion](settings/request-account-deletion.md) | `UserProfileCRUD`, `ConfirmSensitiveAction`; client web app: `UserProfileCRUD`, `StartTelegramActionConfirmation` |
| [Complete Telegram confirmation](settings/complete-telegram-confirmation.md) | `ConfirmActionWithTelegram` |
| [Delete client](clients/delete-client.md) | `ConfirmSensitiveAction` |
| [Start personal data export](settings/start-personal-data-export.md) | `UserProfileCRUD`, `ConfirmSensitiveAction`; client web app: `UserProfileCRUD`, `StartTelegramActionConfirmation` |
| [Start business data export](business/start-business-data-export.md) | `ConfirmSensitiveAction` |

## Known issues found while documenting

These are recorded here and in the linked diagrams and are currently accepted as expected behaviour.

| Where | Issue |
|---|---|
| [Refresh business info](business/refresh-business-info.md) | Deleting a business the user has left does not remove its appointment rows, which reference the business only logically. |
| [Redeem employee invitation](employees/redeem-employee-invitation.md) | A refresh or switch failure after a successful redeem surfaces as an error, even though the user has joined. |
| [preferences](../database/preferences.md) | `last_synced_at_*` markers are written by every list refresh but never read. |
| Unused use cases | `EditService` and `IsUserLoggedIn()` (non-flow) have no production caller. |
