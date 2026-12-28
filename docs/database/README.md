# Local database ER diagrams

There are two on-device Room databases, one per audience. Each app opens exactly one of them:

| Database | Module | File | Platforms | Tables |
|---|---|---|---|---|
| `BusinessDatabase` | `:database:business` | `bookkme.db`, encrypted with SQLCipher (see [Encryption at rest](#encryption-at-rest)); Android: in `getDatabasePath()`; iOS: in `Application Support/databases/` | Android, iOS | account tables + every business table below |
| `ClientDatabase` | `:database:client` | `bookk_me_client.db`, encrypted with SQLite3 Multiple Ciphers (see [Encryption at rest](#encryption-at-rest)) | Web, the client web app (SQLite WASM worker, see `apps/client/README.md`) | account tables + `business` (with schedules, `dashboard_business`, `business_data_export`) + `service_group` and `service` + every `appointment*` table + `saved_business` + `booking_info` + `bookable_employee` and its child tables |

Every entity, relation, DAO and type converter lives in `:database:schema` (packages `me.bookk.database.entity`,
`relation`, `dao`, `converter`), whichever databases hold the table; the database modules hold only the
`@Database` class, its builders and migrations. Each database has one DAO interface with one Koin module binding its DAOs: `BusinessDaos`
(`businessDaoModule()`) for `BusinessDatabase` and `ClientDaos` (`clientDaoModule()`) for `ClientDatabase`. Both
declare the account DAOs (`profileDao`, `notificationSettingsDao`, `legalDocumentStatusDao`, `personalDataExportDao`),
`businessDao`, `businessDataExportDao`, `serviceDao`, `serviceGroupDao` and the appointment DAOs (`appointmentDao`,
`appointmentRequestDao`, `appointmentSettingsDao`); only `BusinessDaos` has `businessLinkDao`, `businessLogoDao`, `clientDao`, `employeeDao`, `employeeInvitationDao`, `analyticsDayDao`, `analyticsVisitDao`, `analyticsClientNameDao` and `analyticsClientCountsDao`, and only `ClientDaos` has `savedBusinessDao`, `bookingInfoDao` and `bookableEmployeeDao`. `business_link`, `business_logo`, `client`, the `employee*` tables and the `analytics_*` tables are therefore in `BusinessDatabase` only, and `saved_business` (the client's saved businesses) and `booking_info` (the businesses' notes to clients), both written by `appointments/data`, and the `bookable_employee*` tables (the people a client can book, written by `employees/data`) in `ClientDatabase` only.
Each database lists the entities it holds in its own `@Database`, implements its interface
and includes its module, so each database file holds its own copy of the tables, and foreign keys and
cascades stay inside that database. `BusinessDatabase` implements `BusinessDaos`; `ClientDatabase` implements `ClientDaos`. Data modules depend on `:database:schema` alone and get
DAOs from Koin, so `authorization/data`, `settings/data`, `business/data`, `appointments/data`, `services/data` and `employees/data` run on both
apps (the web installs only `employees/data`'s `clientEmployeesDataModule()`); `clients/data` is mobile-only. Changing a shared entity changes the schema of every database
that lists it, so each one needs its own version bump and migration.

Room generates the DAO implementations (for example `UserProfileDao_Impl` in the DAO package) inside
each database module. So no target may depend on both `:database:business` and `:database:client`, or the
generated classes collide.

Both databases are a **read cache** of what the backend holds: every row gets there after a successful network
call, and nothing is queued offline and pushed later. Screens observe the tables through `Flow` DAO queries,
so a write to the database is what redraws the screen.

The database modules hold no domain types. Each feature's data module owns the tables it writes and does the
entity ↔ domain mapping itself (`feature/<name>/data/src/commonMain/.../mapping/`). The diagrams below are
grouped by the feature whose datasource **writes** the table. They describe `BusinessDatabase`. `ClientDatabase`
holds the account tables from [Authorization](authorization.md) and [Settings](settings.md) and the
[Business](business.md) and [Appointments](appointments.md) tables, with the same columns.

- [Authorization](authorization.md): `user_profile`
- [Business](business.md): `business`, its schedule tables, `dashboard_business` (the selected business), `business_data_export`, `business_link` and `business_logo`
- [Clients](clients.md): `client`
- [Services](services.md): `service`, `service_group`
- [Employees](employees.md): `employee` and its schedule and service snapshot tables, `employee_invitation`; `bookable_employee` and its child tables (`ClientDatabase` only)
- [Appointments](appointments.md): `appointment`, `appointment_request`, `appointment_settings` and their child tables; `saved_business` (`ClientDatabase` only)
- [Analytics](analytics.md): `analytics_day`, its bucket and service tables, `analytics_synced_day`, `analytics_visit`, `analytics_scheduled_client`, `analytics_visit_sync`, `analytics_client_name`, `analytics_client_counts` (`BusinessDatabase` only)
- [Settings](settings.md): `notification_settings`, `notification_settings_channel`, `legal_document_status`, `personal_data_export`
- [Whole-database overview](overview.md): real foreign keys compared with logical references
- [Key-value preferences (DataStore)](preferences.md): every `PreferenceProvider` bucket, its keys, and whether logout clears it

## Conventions

- **Storage and other tabs (`ClientDatabase`).** `DatabaseStorage` (`:database:schema`, bound by both database
  modules) reports whether the main database is a file (`pragma_database_list`); the web worker falls back to an
  in-memory database when it gets no OPFS storage or no database key, and `InitialAppDataFetch` then fetches on every start. Room
  tracks changes with `TEMP` triggers on its own connection, so it never sees a commit another tab makes to the
  shared OPFS file. The worker posts `changed` on the `bookkme-db-changes` `BroadcastChannel` once a transaction
  that changed rows is committed (`sqlite3_total_changes` moved), not after every statement that merely is not
  read-only: Room's own invalidation refresh runs `BEGIN IMMEDIATE … END` without changing anything, and the tab
  hears its own announcements, so announcing those would re-trigger the check forever. `CrossTabInvalidation` (`:database:client` `jsMain`, started when the database is created) runs
  `ExternalChangeInvalidator`: when `PRAGMA data_version` moved (another connection committed), it sets
  `room_table_modification_log.invalidated = 1` and calls `invalidationTracker.refreshAsync()`, so every observed
  `flow()` re-queries. `ExternalChangeInvalidatorTest` (two Room instances on one file) pins Room's internal table
  name.
- **Version and migrations.** Each database has its own version and migration history. Room exports each version's schema JSON into the module's `schemas/` folder through its `copyRoomSchemas` task, which declares no outputs and overwrites every file it copies; the database convention (`KMMDatabaseConventionPlugin`) lets it run only when an exported schema differs from the kept one, because that folder is also an input of Room's KSP task and a rewrite on every build would make continuous builds (`kobwebStart -t`) rebuild forever. `BusinessDatabase` is
  at `version = 53`; it kept the schema history of the former single `AppDatabase` (same file, same schema), so
  the split needed no migration; the additive 27 → 28 auto-migration adds `appointment.clientNote`, and the additive 28 → 29 auto-migration adds `client.createdAt` (the order of the paged client list), and the additive 29 → 30 auto-migration adds `appointment.businessName` and `appointment_request.businessName`, and the additive 30 → 31 auto-migration adds `employee.label`, and the additive 31 → 32 auto-migration adds `client.telegramUsername`, and the additive 32 → 33 auto-migration adds `business.isScheduleSet`, and the 33 → 34 auto-migration (`AppointmentReminderMigration`) splits `notification_settings.appointmentEnabled` into the five personal and business switches and adds `appointment_settings_client_reminder`, clearing cached appointment settings, and the additive 34 → 35 auto-migration adds `groupName` to the three appointment and request service snapshot tables, and the additive 35 → 36 auto-migration adds the four `analytics_*` day tables, and the additive 36 → 37 auto-migration adds `analytics_visit`, `analytics_scheduled_client` and `analytics_visit_sync`, and the additive 37 → 38 auto-migration adds `analytics_client_name`, and the additive 38 → 39 auto-migration adds `analytics_client_counts`, and the additive 39 → 40 auto-migration adds `user_profile.isTelegramAttached`, and the additive 40 → 41 auto-migration adds `appointment_settings.onlineBookingPaused`, and the additive 41 → 42 auto-migration adds `appointment_settings.maxBookingDaysAhead` (existing rows 730), and the additive 42 → 43 auto-migration adds `employee.followsBusinessSchedule`, and the manual 43 → 44 migration (`EmployeeScheduleFollowingMigration`) replaces it with `employee.scheduleFollowing` (`OWN`, or `WORKING_WEEK` where the flag was set), and the additive 44 → 45 auto-migration adds `business_extra_work_day` and `employee_extra_work_day`, and the additive 45 → 46 auto-migration adds `appointment.reference` and `appointment_request.reference` (the booking reference), and the additive 46 → 47 auto-migration adds `business.logoVersion` and `business_logo`, and the additive 47 → 48 auto-migration adds `business.isDemo`, and the additive 48 → 49 auto-migration adds `business.demoStartedAt`, `business.demoExpiresAt` and `business.demoKind`, and the additive 49 → 50 auto-migration adds `appointment_request_service_snapshot.count` (how many times a service was requested), and the additive 50 → 51 auto-migration adds `appointment_request_conflict` (which appointments block a pending request), and the additive 51 → 52 auto-migration adds `client.suspendedAt` (when the client was suspended from booking online), and the additive 52 → 53 auto-migration adds `appointment_settings.minBookingNoticeMinutes` (existing rows 0). `ClientDatabase` is at `version = 22`: 1 held the account tables, the additive 1 → 2 auto-migration adds the business and appointment tables, the additive 2 → 3 auto-migration adds `saved_business`, and the additive 3 → 4 auto-migration adds `service_group` and `service` for the Mini App's services step, and the additive 4 → 5 auto-migration adds `bookable_employee` and its four child tables for the specialist step, and the additive 5 → 6 auto-migration adds `booking_info` (the business's note to clients) for the Review step, and the additive 6 → 7 auto-migration adds `appointment.clientNote` (the client's note on a confirmed booking) for Booking details, and the additive 7 → 8 auto-migration adds `appointment.businessName` and `appointment_request.businessName` for the bookings lists, and the additive 8 → 9 auto-migration adds `bookable_employee.label` for the specialist step, and the additive 9 → 10 auto-migration adds `business.isScheduleSet` (the shared business table changed), and the 10 → 11 auto-migration makes the same notification switch and client reminder change as `BusinessDatabase` 34, and the additive 11 → 12 auto-migration adds the same service snapshot `groupName` columns as `BusinessDatabase` 35, and the additive 12 → 13 auto-migration adds the same `user_profile.isTelegramAttached` as `BusinessDatabase` 40, and the additive 13 → 14 auto-migration adds the same `appointment_settings.onlineBookingPaused` as `BusinessDatabase` 41 and `booking_info.onlineBookingPaused`, and the additive 14 → 15 auto-migration adds the same `appointment_settings.maxBookingDaysAhead` as `BusinessDatabase` 42 and `booking_info.maxBookingDaysAhead` (existing rows 730), and the additive 15 → 16 auto-migration adds `business_extra_work_day` and `bookable_employee_extra_work_day`, and the additive 16 → 17 auto-migration adds the same `appointment.reference` and `appointment_request.reference` as `BusinessDatabase` 46, and the additive 17 → 18 auto-migration adds `business.logoVersion` (the shared business table changed; `business_logo` is not in this database), and the additive 18 → 19 auto-migration adds `business.isDemo` as `BusinessDatabase` 48, and the additive 19 → 20 auto-migration adds the same `business.demoStartedAt`, `business.demoExpiresAt` and `business.demoKind` as `BusinessDatabase` 49, and the additive 20 → 21 auto-migration adds the same `appointment_request_service_snapshot.count` as `BusinessDatabase` 50, and the additive 21 → 22 auto-migration adds the same `appointment_settings.minBookingNoticeMinutes` as `BusinessDatabase` 53 and `booking_info.minBookingNoticeMinutes` (existing rows 0). Moving `service`/`service_group` into `:database:schema` changed no table of `BusinessDatabase`, which stayed at 27. Moving entities into `:database:schema` changed no table, so `BusinessDatabase` stayed at 26.
  In `BusinessDatabase`, every step from 1 to 22 is a Room `AutoMigration`. Only 11 → 12 needs a spec (`DeleteEmployeeInvitationEmail` drops `employee_invitation.email`).
  The manual 22 → 23 migration (`DefaultBusinessRetention`) makes business retention non-null,
  backfills missing values with 36 months and preserves custom periods and dependent rows.
  The additive 23 → 24 auto-migration adds the `legal_document_status` table.
  The additive 24 → 25 auto-migration adds the singleton `personal_data_export` table.
  The additive 25 → 26 auto-migration adds the per-business `business_data_export` table.
  The additive 26 → 27 auto-migration adds the per-business `business_link` table.
  Both builders set `fallbackToDestructiveMigration(true)` and `fallbackToDestructiveMigrationOnDowngrade(true)`.
  If a migration is missing, the cache is wiped instead of the app crashing, which is safe only because every
  table can be refetched.
- **Type converters.** `Uuid` → `TEXT`, `Instant` → epoch millis `INTEGER`, `Duration` → `INTEGER`.
  Enums (`status`, `dayOfWeek`, `channel`) are stored as their `name` string. `LocalDate` and `LocalTime`
  values (`start`/`end`/`from`/`to`) are stored as ISO strings.
- **Aggregates are a parent row plus child tables.** A domain aggregate with collections (business schedule,
  employee schedule, appointment services, settings channels) is stored as the parent entity plus one child
  table per collection. Each child table has a composite primary key and a `CASCADE` foreign key to the parent,
  and a `*Local` relation class (`@Embedded` + `@Relation`) reads it back. Writes go through a DAO
  `@Transaction open suspend fun upsertWithChildren(...)` / `upsertAllWithChildren(...)`, which upserts the
  parent, **deletes that parent's existing children**, and re-inserts the new ones. This prevents stale children
  from outliving an edit.
- **Snapshots, not joins.** Appointments, appointment requests and employees embed denormalized copies of the
  services, client and employee they refer to (`*_service_snapshot` tables and the `client*`/`employee*`
  columns). A snapshot records what the backend returned at booking time, so renaming a service does not
  rewrite past appointments.
- **Denormalized permissions.** `business` and `appointment_settings` store the *current user's* permission
  grants as flat `*Permission{View,Update,Delete}` boolean columns. The backend computes them per request (see
  bookk-server `docs/object-permissions.md`). They are refreshed with the row and are not a shared fact about
  the business.
- **List refresh deletes stale rows by id.** Every `refresh()` that caches a list follows the same
  steps: fetch → `get<X>IdsInDb(businessId)` → delete ids the server no longer returned (in chunks of
  `DELETE_CHUNK_SIZE`) → upsert the fresh list → `saveLastSyncedAt`. Only the delete and upsert
  steps touch the table, so observers never see an empty list partway through. See e.g. [Get clients
  list](../operations/clients/get-clients-list.md).
- **Sync markers live in preferences, not tables.** Each list `refresh()` records a
  `last_synced_at_<businessId>` key in the owning datasource's DataStore bucket. Those timestamps are currently write-only.
  See [preferences](preferences.md). Legal-document statuses need no sync marker and observe Room directly.

## Encryption at rest

`BusinessDatabase` is encrypted with SQLCipher 4 on both platforms, and the token preference buckets with AES-GCM
(see Preferences below). The client web app encrypts `ClientDatabase` with SQLite3 Multiple Ciphers (see Client web
app below) and keeps its token buckets in memory only (see Preferences).

- **Android**: Zetetic's `net.zetetic:sqlcipher-android` (`libsqlcipher.so`, its own R8 rules) and its Room driver
  `SQLCipherDriver`, which keeps its own connection pool and keys every pooled connection itself. The bundled SQLite
  is only a host-test dependency (`androidHostTest`, for the DAO and migration tests), so the app ships one SQLite.
- **iOS**: Zetetic's `SQLCipher.xcframework` (`build-src/.../sqlite/SqlCipher.kt` pins the version and its checksum;
  the app embeds the same version through the `SQLCipher.swift` Swift package) under Google's `NativeSQLiteDriver`.
  Gradle downloads it once per machine into `~/.gradle/caches/bookkme/sqlcipher/<version>-<sha256>`, shared by every
  module and build and kept across `clean`. The `convention.sqlite` plugin (`SqliteConventionPlugin`, applied by
  `:database:business`, `:shared` and `:client`) wires both SQLite downloads from a module's Kotlin targets: an iOS
  target links SQLCipher (`downloadSqlCipher`), a JS target serves SQLite3 Multiple Ciphers (`downloadSqlite3mc`,
  `copySqliteWasm`). `VerifiedArchiveCache` (`build-src/.../sqlite/`, behind the `DownloadVerifiedArchiveTask` that
  both downloads use) installs one build at a
  time (a Gradle build service in a build, a file lock across Gradle processes), verifies the checksum and the
  required files (here the slice binaries) before it publishes the folder, and reinstalls a folder missing any of them.
  `:shared` and the iOS test binaries link `-framework SQLCipher` from there, and no iOS module links the bundled
  SQLite (its unrenamed `sqlite3_*` symbols would take precedence over SQLCipher's). `PragmaKeySQLiteDriver` runs
  `PRAGMA key = "x'<hex>'"` on every connection.

Both platforms use the same SQLCipher version (Gradle catalog `sqlcipher-android`, `SqlCipher.VERSION` and the Xcode
package pin) and pass the key as a raw key (`x'<hex>'`), so no passphrase derivation runs on open.

SQLCipher turns on `secure_delete` for every keyed connection (`sqlite3BtreeSecureDelete` when its codec attaches),
so the rows logout and account deletion clear are overwritten with zeros instead of staying in free pages. The app
sets no pragma for it; `SqlCipherDatabaseTest` (iOS simulator) checks that every connection reports it.

`EncryptedSQLiteDriver` (`:database:business`, commonMain) owns the key; a `CipherPlatform` per platform
(`SqlCipherPlatform` on Android, `NativeCipherPlatform` on iOS) makes the driver for it, reports whether that driver
pools its own connections, and recognises a wrong key (SQLite error 26, "file is not a database"):

- The key is one random 256-bit key per install, the `business_database` item of `SecretKeyStore` (`:library:encryption`).
  Each app supplies the store through `EncryptionModuleFactory`, created by its `StateFactoryCreator`
  (`AndroidEncryptionModuleFactory`, `IOSEncryptionModuleFactory`), like the credentials library.
  - Android: the key is wrapped with AES-256-GCM by a key of its own in the Android Keystore (alias
    `bookkme.keystore.business_database`, no user authentication, so background work can use it) and stored as
    `no_backup/keystore/business_database.key` (IV, wrapped key, tag), which Auto Backup and device transfer never copy.
    The raw key is never written to a file.
  - iOS: a Keychain generic password (service `bookkme.keystore`, account = the key name), stored by the Swift
    `IOSSecretKeyStore` (`apps/iosApp/iosApp/Library/Encryption/`), with
    `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`: not in backups or iCloud Keychain, and readable by background
    work after the first unlock.
- On the first open of the process it reads the key once and makes the driver; every connection Room opens goes
  through that driver. It then opens one connection and runs `PRAGMA cipher_version`: an empty answer means the SQLite
  library does not encrypt, and opening fails with `DatabaseNotEncryptedException`. There is no plain fallback.
- A missing key, one of the wrong size, or a stored key that can no longer be unwrapped counts as lost. On Android
  that means the Keystore key is gone, invalid (`InvalidKeyException`, `KeyPermanentlyInvalidatedException` included)
  or unrecoverable, the key file is too short to hold the GCM nonce and tag, the GCM tag check fails, or (Android 13
  and later) the Keystore reports a `ProviderException` whose `KeyStoreException` is not transient. A new key is
  created and the database files (`-wal`, `-shm`, `-journal` included) are deleted. An existing file the key does not
  open (a wrong-key error from `SELECT count(*) FROM sqlite_master`, for example a plain database) is deleted too. Any
  other error fails the open and deletes nothing. A key that cannot be read right now (iOS before the first unlock,
  any other Keystore error on Android, a transient one included) fails the open with
  `DatabaseKeyUnavailableException` and deletes nothing, so a later open tries again. On Android the first failed
  read of each process start is counted in `business_database.failed_starts` beside the key file; on the third start
  in a row the key counts as lost (this covers errors Android 9–12 cannot mark as transient, such as a broken
  Keystore entry's `ProviderException`). A successful read or a new key clears the count.
- These cases are sent to Crashlytics as non-fatals through `CrashReporter.recordNonFatal`, only for users who turned
  crash reports on: `DatabaseKeyUnavailableException` once per process however often the open is retried,
  `DatabaseKeyLostException` when a new key replaces one while a database file exists (a first launch has no file and
  reports nothing), and `DatabaseFileUnreadableException`, with the wrong-key error as its cause, when a file the
  stored key does not open is deleted. They hold class names, platform error codes and stacks, no personal data.
- The database is a cache, so a deleted one is fetched again: a signed-in user without a `user_profile` row makes
  the initial data fetch run regardless of its throttle (see
  [Initial app data fetch](../operations/authorization/initial-app-data-fetch.md)). The `last_synced_at_*`
  preference markers are only written, never read, so they need no reset.

Preferences (`library/cache`):

- `PreferenceProvider.getEncrypted(name)` opens a bucket whose values are all encrypted: `authorization_prefs` and
  `notification_prefs` (see [Key-value preferences](preferences.md)). Each value is encoded to bytes, sealed with
  AES-256-GCM (random 96-bit nonce, 128-bit tag, stored as nonce, ciphertext, tag) with `<bucket>/<key>` as
  associated data, and written to DataStore as a byte array under the key name with an `_encrypted` suffix
  (`access_token_encrypted`). The cipher is the `AuthenticatedCipher` of `:library:encryption`: `AesGcmCipher`
  (javax.crypto) on Android, the Swift `IOSAuthenticatedCipher` (CryptoKit) on iOS.
- The key is a second random 256-bit key, the `preferences` item of `SecretKeyStore` (Android:
  `no_backup/keystore/preferences.key`, wrapped by the Keystore alias `bookkme.keystore.preferences`; iOS: Keychain
  account `preferences`), read once per process by `KeystorePreferenceCipher`.
- Values an earlier version stored in plain text under the bare key names are neither read nor migrated (allowed
  before 1.0.0): after the update the person is signed out, and the push token is missing until Firebase reports
  it again. `clear()` on logout removes the leftover plain values of `authorization_prefs`.
- A missing key, or one of the wrong size, is replaced by a new one. Values sealed under the old key no longer open
  and read as absent: the person is signed out (`authorized` reads as false), and the push token is missing until
  Firebase reports it again (on iOS at every launch, on Android only when `FCMService.onRegistered` runs).
  A key that cannot be read right now fails the read or write with `PreferencesKeyUnavailableException` and
  deletes nothing.
- On the web nothing is written: `getEncrypted` returns `InMemoryPreferencesFactory`'s bucket (`:library:cache:impl`
  `jsMain`, `PreferencesImpl` over an in-memory DataStore), because a browser has no key store that a copy of the
  profile would not carry along. The tokens live as long as the page: every launch of the Mini App starts signed out
  and Telegram signs the person in again silently from `initData`. Opening the bucket also deletes the localStorage
  entries earlier versions wrote for it in plain text (`<bucket>.preferences_pb` and
  `datastore_LOCAL_<bucket>.preferences_pb_version`). A browser session outside Telegram (no `initData`) needs a
  backend-held session instead; see the browser sessions ticket.

Client web app (`ClientDatabase`, `apps/client/README.md`):

- The SQLite worker (`apps/client/.../public/sqlite/sqlite-worker.js`) runs SQLite3 Multiple Ciphers 2.8.0 (SQLite
  3.54.1, MIT) instead of the npm `@sqlite.org/sqlite-wasm`. The client build downloads its WASM release with the same
  `DownloadVerifiedArchiveTask` (`build-src/.../sqlite/Sqlite3mc.kt` pins the URL and the SHA-256 of the zip, the
  value of the release's sigstore-signed `SHA256SUMS`) into `~/.gradle/caches/bookkme/sqlite3mc/<version>-<sha256>`,
  and `copySqliteWasm` serves `sqlite3.mjs` (as `sqlite3.js`), `sqlite3.wasm` and `sqlite3-opfs-async-proxy.js`.
- The worker opens the file through the encrypting wrapper of the storage it picked (`multipleciphers-opfs` for
  `OpfsDb`'s VFS, `multipleciphers-bookkme-sahpool` for the SAH pool; SQLite3 Multiple Ciphers creates the wrapper
  on open), runs `PRAGMA key = 'raw:hex:<64 hex>'` (a raw key, so no passphrase derivation; cipher ChaCha20-Poly1305,
  the library's default), sets the 10 s `busy_timeout` that `OpfsDb` would set and checks the key with
  `SELECT count(*) FROM sqlite_master`.
- The key comes from the server and is never stored in the browser. The server keeps one random 256-bit key per
  device (the account plus `device_prefs.device_uuid`) and deletes it when the device signs out, after 30 days
  without a sign-in and with the account. After every sign-in, before anything is cached,
  [Unlock client database](../operations/authorization/unlock-client-database.md) fetches it
  (`GET /api/auth/cache_key`) and posts it to the worker (`{databaseKey: <64 hex>}`); until then the worker opens no
  database and holds Room's requests in its queue. The raw key exists only in the worker's memory and in the
  response. Tabs share it, since they share the device. A failed key request fails the sign-in, so the web app opens
  only signed in and online, and the cache cannot be read offline.
- A file the key does not open (`SQLITE_NOTADB`: the plain database of earlier versions, or a key the server
  replaced after the device signed out) is deleted with its `-journal`/`-wal` files and opened
  again empty: it is a cache, fetched again by the initial data fetch. Without OPFS the worker uses the in-memory
  database, never a plain file. The in-memory database (also the fallback of a second tab on the SAH pool) is not
  encrypted.
- Checked by hand in Chrome on a cross-origin-isolated origin (`OpfsDb`) and on one that is not (SAH pool): the file
  holds no `SQLite format 3` header and no row text, a planted plain database and a cleared key both end in an empty
  encrypted database, a second tab on `OpfsDb` reads the first tab's rows with the same key and moves its
  `data_version`, and a second tab on the SAH pool gets the in-memory database.
- Checked by hand in Chrome (#293) on both storage paths, with the worker served from a scratch page: requests wait
  until a key arrives, a malformed key keeps the database closed, the same key reads the rows after a restart,
  and another key gives an empty database.
- Limits: a full copy of the browser profile no longer opens the database, because the key is not in it, and once
  the server deletes the key a stolen copy stays unreadable. Script running on the origin while the person is signed
  in can still ask the server for the key, like any other signed-in request.

Location and the plain database of earlier versions:

- Android: `bookkme.db` in `getDatabasePath()`. The first start of this version deletes the old plain `bookk_me.db`
  (`Context.deleteDatabase`, which takes its `-wal`/`-shm`/`-journal` files) and its `.lck` file.
- iOS: `Application Support/databases/bookkme.db`, excluded from iCloud and Finder backups
  (`NSURLIsExcludedFromBackupKey`). The first start of this version deletes the old plain `Documents/bookk_me.db`
  and its `-wal`/`-shm`/`-journal`/`.lck` files.

Backups and device transfer copy nothing, so a restored or transferred install starts empty and signed out (the keys
never leave the device either):

- Android: `android:allowBackup="false"` turns off cloud backup up to Android 11, and
  `res/xml/data_extraction_rules.xml` excludes every domain from both `cloud-backup` and `device-transfer` on
  Android 12 and later, where `allowBackup` no longer stops a device-to-device transfer.
- iOS: preference files are in `Application Support/datastore/`, which `IosFileProvider` excludes from backup like the
  database directory. Opening a bucket deletes the file an earlier version kept in `Documents/` without reading it
  (allowed before 1.0.0), so the person starts signed out, with a new device id and the default theme.

Export files (`caches/personal_data_exports/`, `caches/business_data_exports/`) stay plain JSON, since the person
downloads them to share. On iOS `IosFileProvider.writeText` gives each one `NSFileProtectionComplete`, so it cannot be
read while the phone is locked; on Android only the app reads its cache directory. The simulator has no data
protection and reports no protection class, so this is checked by hand on an iPhone: with the phone locked, copying
the export out of the container fails (`EPERM`) while a preference file still copies.

## What logout clears

`LogOut` ([diagram](../operations/authorization/log-out.md)) calls `doOnLogOut()` on every `LogOutAction`
bound in Koin. Each call is wrapped in its own `runCatching`, so one failure doesn't block the rest. The database file
and its key stay; the cleared rows are overwritten (`secure_delete`, see [Encryption at rest](#encryption-at-rest)).

| Table(s) | Cleared by | Cleared on logout? |
|---|---|---|
| `user_profile` | `CommonUserProfileDataSource` | ✅ `profileDao.clear()` |
| `account_deletion_prefs` (pending deletion date) | `CommonAccountDeletionDataSource` | ✅ `clear()` |
| `signup_legal_documents_prefs` (public legal metadata) | No `LogOutAction` binding for `CommonSignUpLegalDocumentsDataSource` | ❌ intentionally retained for cache-only signup |
| `appointment_feature_flags_prefs` (feature flags) | No `LogOutAction` binding for `CommonAppointmentFeatureFlagDataSource` | ❌ intentionally kept, not personal data and the same for everyone |
| `dashboard_setup_prefs` (notifications setup step skipped, setup finished per business) | `CommonDashboardSetupDataSource` | ✅ `clear()` |
| `notification_permission_prefs` (Android: notification permission asked before) | No `LogOutAction`: owned by the `library/permissions` checker | ❌ intentionally kept, it describes the install's system permission |
| In-memory sign-up session (user data, challenge, attestation, rejection; never persisted) | `InMemorySignUpSessionDataSource` | ✅ `clear()` |
| In-memory account recovery session (verification, challenge, attestation; never persisted) | `InMemoryAccountRecoverySessionDataSource` | ✅ `clear()` |
| In-memory pending push target (the target of the last tapped push until the dashboard opens it; never persisted; mobile app) | `PendingPushTarget` (bound by `notificationsModule()`, see [Open push target](../operations/business/open-push-target.md)) | ✅ set to none |
| In-memory business access (the dashboard business, signed-in user id and Appointments plugin state that screens read to show their actions at once; never persisted) | `InMemoryBusinessAccessDataSource` (see [Cache business access](../operations/business/cache-business-access.md)) | ✅ set to none |
| In-memory analytics period (the period picked on the business app's Analytics screens, per business; never persisted) | `InMemoryAnalyticsPeriodDataSource` | ✅ every business's period |
| In-memory booking preparation (the client web app's approved services, specialist and time per business; never persisted; a business's preparation is also cleared once its booking request is sent) | `InMemoryBookingPreparationDataSource` | ✅ every business's services, specialist and time |
| `bookable_employee` (+ 5 child tables; `ClientDatabase` only) | `CommonBookableEmployeeDataSource` (bound by `clientEmployeesDataModule()`, client web app only) | ✅ `bookableEmployeeDao.clear()` (cascades to the child tables) |
| `client` | `CommonClientsDataSource` | ✅; confirmed deletion also evicts associated appointment/request snapshots |
| `service` (both databases) | `ServiceDataSourceImpl` | ✅ |
| `service_group` (both databases) | `ServiceGroupDataSourceImpl` | ✅ (also cascades to `service`) |
| `employee` (+ 5 child tables) | `EmployeeDataSourceImpl` | ✅ |
| `employee_invitation` | `EmployeeInvitationDataSourceImpl` | ✅ |
| `appointment` (+ service snapshot, adjustment services) | `CommonAppointmentDataSource` | ✅ `appointmentDao.clear()`, including single-appointment refresh results and `clientUserId`; children cascade |
| `appointment_request` (+ snapshot) | `CommonAppointmentRequestDataSource` (also bound by `clientAppointmentsDataModule()` in the client web app, which uses it only to send and withdraw booking requests) | ✅ including `clientUserId` |
| `appointment_request_conflict` (`BusinessDatabase` only) | `CommonBookingConflictDataSource` | ✅ `appointmentRequestConflictDao.clear()` |
| `business` (+ 4 schedule tables, `dashboard_business`) | `CommonBusinessDataSource` | ✅ `clearDashboardBusiness()` then `businessDao.clear()` (including retention, default 36 months), which also cascades to any client/employee/service rows still left |
| `appointment_settings` (+ 4 child tables) | `CommonAppointmentSettingsDataSource` | ✅ `appointmentSettingsDao.clear()` |
| `legal_document_status` | `CommonLegalDocumentsDataSource` | ✅ `legalDocumentStatusDao.clear()` |
| `personal_data_export` and cached JSON (`caches/personal_data_exports/`, outside Room) | `CommonDataExportDataSource` | ✅ `personalDataExportDao.clear()` and personal export directory removed through `FileProvider.deleteRecursively()`; the directory is also cleared when a new file is saved, on export start and on refreshes returning a non-downloadable status; other export directories are unaffected |
| `business_data_export` and cached JSON (`caches/business_data_exports/`, outside Room) | `CommonDataExportDataSource` (business data module) | ✅ `businessDataExportDao.clear()` and the whole business export directory removed through `FileProvider.deleteRecursively()`; a business's directory is also cleared when a new file is saved, on export start, on refreshes returning a non-downloadable status and when the backend reports the caller no longer owns the business (its row is deleted too); personal export files are unaffected |
| `notification_settings` (+ channels) | `CommonNotificationSettingsDataSource` | ✅ `notificationSettingsDao.clear()` |
| `notification_prefs` push token sync marker (`synced_device_uuid`, `synced_token`, `synced_at`) | `CommonNotificationSettingsDataSource` | ✅ all three keys removed; `notification_token` is kept |
| `business_link` | `CommonBusinessLinkDataSource` | ✅ `businessLinkDao.clear()`; a business's row is also deleted when the backend reports it has no link or the caller no longer owns it |
| `business_logo` (`BusinessDatabase` only) | `CommonBusinessLogoDataSource` | ✅ `businessLogoDao.clear()`, and by cascade from `businessDao.clear()`; a business's row is also deleted when the business has no logo any more |
| `analytics_day` (+ `analytics_day_bucket`, `analytics_day_service`) and `analytics_synced_day` (`BusinessDatabase` only) | `CommonAnalyticsDayDataSource` | ✅ `analyticsDayDao.clear()` (children cascade) |
| `analytics_visit`, `analytics_scheduled_client` and `analytics_visit_sync` (`BusinessDatabase` only) | `CommonAnalyticsVisitDataSource` | ✅ `analyticsVisitDao.clear()` |
| `analytics_client_name` (`BusinessDatabase` only) | `CommonAnalyticsClientNameDataSource` | ✅ `analyticsClientNameDao.clear()` |
| `analytics_client_counts` (`BusinessDatabase` only) | `CommonAnalyticsClientCountsDataSource` | ✅ `analyticsClientCountsDao.clear()` |
| `saved_business` and `booking_info` (`ClientDatabase` only) and, on the web, `appointment`/`appointment_request` | `CommonClientBookingDataSource` (bound by `clientAppointmentsDataModule()`, client web app only) | ✅ `appointmentDao.clear()`, `appointmentRequestDao.clear()`, `savedBusinessDao.clear()`, `bookingInfoDao.clear()` |

Every table is cleared on logout by the data source that writes it, which is bound as a `LogOutAction` in its
feature's data module. Shared tables (account, business and appointment tables) are cleared through the shared
DAOs, so the same data sources clear them in whichever database the app installed. On the web, `ClientDatabase`
has the business and appointment tables. The client web app installs only `clientAppointmentsDataModule()`, whose
`CommonClientBookingDataSource` writes the client's upcoming and past bookings into `appointment`/`appointment_request` and the businesses' notes to clients into
`booking_info`, and clears them and `saved_business` on logout, and whose `CommonAppointmentRequestDataSource` only sends booking requests
(writing nothing) and clears `appointment_request` and `appointment_requests_prefs` on logout, and `clientBusinessDataModule()`, whose `CommonBusinessDataSource`
writes the businesses the client booked with or saved ([Get businesses](../operations/business/get-businesses.md))
into `business` and clears the business tables on logout, and the full `servicesDataModule()`, whose `ServiceDataSourceImpl`/`ServiceGroupDataSourceImpl` write the services of a business the client opens ([Get business services](../operations/services/get-business-services.md), called by booking's `GetBookingCatalog` and `GetBookingPreparation`) into `service`/`service_group` and clear them and their `services_prefs`/`service_groups_prefs` markers on logout. It does not install the full business modules, whose
`RefreshBusinessInfo` would delete every business missing from `/business/mine`. While signed in, [Refresh business info](../operations/business/refresh-business-info.md)
deletes businesses the user no longer has, together with their cascaded rows.
