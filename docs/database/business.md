[← Local database ER diagrams](README.md)

# Business

Every business the user owns or works at, including the requesting user's permission grants for each one.
Written by `CommonBusinessDataSource`. The currently selected ("dashboard") business is the single row of
`dashboard_business`. It has a `CASCADE` foreign key to `business`, so it can only point at a cached business
and disappears when that business is deleted.

`business` is the root of most foreign keys in the database. Deleting a business row cascades to its
schedule tables, its `business_logo` and to `client`, `employee`, `employee_invitation`, `service` and `service_group`
(see [overview](overview.md)).

The entities and DAOs on this page live in `:database:schema`, and both `BusinessDatabase` and
`ClientDatabase` hold a copy (see [README](README.md)), except `business_link` and `business_logo`, which are in
`BusinessDatabase` only. `ClientDatabase` has no `client`, `employee`, `employee_invitation`, `service` or `service_group` table yet.

```mermaid
erDiagram
    BUSINESS ||--o{ BUSINESS_DAY_SCHEDULE : "has (CASCADE)"
    BUSINESS ||--o{ BUSINESS_WORKING_TIME : "has (CASCADE)"
    BUSINESS ||--o{ BUSINESS_DAY_OFF : "has (CASCADE)"
    BUSINESS ||--o{ BUSINESS_EXTRA_WORK_DAY : "has (CASCADE)"
    BUSINESS ||--o| DASHBOARD_BUSINESS : "selected as (CASCADE)"
    BUSINESS ||--o| BUSINESS_LOGO : "shown as (CASCADE)"

    BUSINESS {
        uuid id PK "logical FK -> backend business.id"
        string name
        string description
        string address
        double locationLat "nullable"
        double locationLng "nullable"
        string currencyCode "ISO 4217; read by GetBusinessCurrency"
        string phone "nullable"
        string insta "nullable"
        string viber "nullable"
        string whatsApp "nullable"
        string telegram "nullable"
        string timeZone
        bool businessPermissionView "current user's grant; default 0"
        bool businessPermissionUpdate
        bool businessPermissionDelete
        bool employeesPermissionView
        bool employeesPermissionUpdate
        bool employeesPermissionDelete
        bool clientsPermissionView
        bool clientsPermissionUpdate
        bool clientsPermissionDelete
        bool servicesPermissionView
        bool servicesPermissionUpdate
        bool servicesPermissionDelete
        bool appointmentsPermissionView
        bool appointmentsPermissionUpdate
        bool appointmentsPermissionDelete
        uuid ownerId "nullable; user id of the business owner"
        uuid employeeId "nullable; current user's own employee record id, null while not an active employee"
        uuid clientId "nullable; current user's own client record id"
        int clientDataRetentionMonths "NOT NULL; default 36 months; range 12-120"
        bool isScheduleSet "NOT NULL DEFAULT 0; backend scheduleSet: true once the work hours were saved"
        string logoVersion "nullable; backend logo.version, null when the business has no logo"
        bool isDemo "NOT NULL DEFAULT 0; backend demo: the sample business of a demo account"
        instant demoStartedAt "nullable; backend demoDetails.startedAt"
        instant demoExpiresAt "nullable; backend demoDetails.expiresAt"
        string demoKind "nullable; backend demoDetails.kind, DemoBusinessKind name"
    }

    BUSINESS_DAY_SCHEDULE {
        uuid businessId PK,FK
        string dayOfWeek PK "DayOfWeek.name"
        bool isActive
    }

    BUSINESS_WORKING_TIME {
        uuid businessId PK,FK
        string dayOfWeek PK
        string from PK "LocalTime ISO"
        string to PK "LocalTime ISO"
    }

    BUSINESS_DAY_OFF {
        uuid businessId PK,FK
        string start PK "LocalDate ISO"
        string end PK "LocalDate ISO"
    }

    BUSINESS_EXTRA_WORK_DAY {
        uuid businessId PK,FK "indexed"
        string date PK "LocalDate ISO"
        string from PK "LocalTime ISO"
        string to PK "LocalTime ISO"
    }

    DASHBOARD_BUSINESS {
        int slot PK "always 0; at most one row"
        uuid businessId FK "indexed"
    }

    BUSINESS_DATA_EXPORT {
        uuid businessId PK "logical reference to business.id; no FK"
        string status "DataExportStatus.name"
        int requestedAt "nullable epoch milliseconds"
        int expiresAt "nullable epoch milliseconds"
        int availableAgainAt "nullable epoch milliseconds"
    }

    BUSINESS_LINK {
        uuid businessId PK "logical reference to business.id; no FK"
        string name "normalized link name, opened as bookkme.com/name"
    }

    BUSINESS_LOGO {
        uuid businessId PK,FK
        string version "logo version the image was stored for"
        blob image "PNG or JPEG bytes, square, at most 256 px and 200 KB"
    }
```

- Written by: [Refresh business info](../operations/business/refresh-business-info.md) (`upsertAllWithChildren`
  for the whole list) and [Update business](../operations/business/update-business.md) (`upsertWithChildren` for one).
  In the client web app, [Get businesses](../operations/business/get-businesses.md) upserts the businesses the client
  booked with or saved (`upsertAllWithChildren`, nothing deleted); there `RefreshBusinessInfo` is not installed.
- Read by: [Observe dashboard business changes](../operations/business/observe-dashboard-business-changes.md)
  (which many features use to scope their lists), [Observe user businesses
  changes](../operations/business/observe-user-businesses-changes.md), [Update business](../operations/business/update-business.md)
  (reads the current row before merging the edit), [Get business currency](../operations/services/get-business-currency.md)
  and [Is business owner](../operations/employees/is-business-owner.md) (compares `ownerId` with an employee's `userId`).
  `employeeId` is read by [Observe dashboard business](../operations/business/observe-dashboard-business-changes.md)
  (`ObserveCurrentBusiness` in appointments, which scopes the appointment list to the caller) and by
  [Create appointment](../operations/appointments/create-appointment.md). `clientId` is stored but not read yet.
- Cleared on logout: yes (`businessDao.clear()`).
- Deleted by: [Refresh business info](../operations/business/refresh-business-info.md) removes local businesses
  missing from `GET /api/business/mine` (`businessDao.deleteByIds`), cascading to their clients, employees,
  invitations, service groups and services.
- `dashboard_business` is written by [Switch dashboard business](../operations/business/switch-dashboard-business.md)
  (`setDashboardBusiness`: upsert, or delete for `null`) and by [Refresh business
  info](../operations/business/refresh-business-info.md) with `applyDashboardIdFromRemote = true` or
  `refreshAndSelect` (`upsertAllWithChildrenAndDashboard`, which writes the list and the selection in one
  transaction). It is read by [Observe dashboard business changes](../operations/business/observe-dashboard-business-changes.md)
  (`observeDashboardBusinessId`, `distinctUntilChanged`) and, joined to every `business` row as an `isDashboard`
  flag in one query (`observeAllBusinessesWithDashboardFlag`), by [Observe dashboard setup
  status](../operations/business/observe-dashboard-setup-status.md). Cleared on logout (`clearDashboardBusiness()`, and by
  cascade from `businessDao.clear()`).
- Migration notes: 15 → 16 added the nullable `business.ownerId` column (auto-migration). Rows cached before
  the migration keep `NULL` until the next [Refresh business info](../operations/business/refresh-business-info.md).
  18 → 19 added the nullable `business.employeeId` and `business.clientId` columns (auto-migration), with the same
  `NULL`-until-refresh behaviour: until then the appointment list is empty and creating an appointment fails with
  `NotAnEmployee`. 19 → 20 added the `dashboard_business` table (auto-migration) and moved the selection there
  from the `business_prefs` DataStore bucket. The old value is not migrated: after the update the selection is
  empty until the user picks a business (or signs in again, which applies the server's selection).

`business_extra_work_day` holds the extra working days of the schedule (`WorkingSchedule.extraWorkDays`): one row per
time range of a date the business works outside its weekly hours or inside a day off, so a date with two ranges has
two rows and the mapper groups them by `date`. Like the other schedule tables it is rewritten with the business
(`upsertWithChildren` deletes the business's rows before inserting the fetched ones). Version 45 (`ClientDatabase` 16)
added it via auto-migration; rows cached before read no extra days until the next
[Refresh business info](../operations/business/refresh-business-info.md). It is read with the schedule by
[Get booking timetable](../operations/booking/get-booking-timetable.md) and [Observe business
schedule](../operations/employees/observe-business-schedule.md).

Version 33 (`ClientDatabase` 10) added `business.isScheduleSet` (`NOT NULL DEFAULT 0`) via auto-migration. It
mirrors the backend's `Business.scheduleSet`: a new business starts with Monday to Friday 9:00–17:00 hours, and the
flag turns true the first time a `PUT /api/business/{id}` carries a schedule. Rows cached before the migration read
`false` until the next [Refresh business info](../operations/business/refresh-business-info.md). It drives the work
hours step of [Observe dashboard setup status](../operations/business/observe-dashboard-setup-status.md).

Version 48 (`ClientDatabase` 19) added `business.isDemo` (`NOT NULL DEFAULT 0`) via auto-migration. It mirrors the
backend's `Business.demo` (proto 15), true for the sample business of an account started with
[Start demo](../operations/authorization/start-demo.md). On the setup
checklist only the notifications step is open for a demo business.

Version 49 (`ClientDatabase` 20) added the nullable `business.demoStartedAt`, `business.demoExpiresAt` and
`business.demoKind` via auto-migration. They mirror the backend's `Business.demoDetails` (proto 18) and are read as one
`Business.DemoDetails`, null unless all three are set: for a regular business, for a demo that was kept, and for rows
cached before the migration until the next [Refresh business info](../operations/business/refresh-business-info.md).
[Observe demo](../operations/authorization/observe-demo.md) takes the end of the demo from them, and
[Forget demo](../operations/business/forget-demo.md) clears them with `isDemo` once the account is kept.

Version 22 added nullable `business.clientDataRetentionMonths` via auto-migration 21 → 22.
Version 23 makes the column `NOT NULL DEFAULT 36`. The manual `DefaultBusinessRetention` migration
22 → 23 copies each existing period into a temporary non-null column, substitutes 36 for null,
then drops the old column and renames the replacement. It keeps the business table and its dependent
rows intact. The database default lives in one constant, `DEFAULT_CLIENT_DATA_RETENTION_MONTHS`
(`BusinessEntity.kt`), used by the column default, the entity's Kotlin default and the migration SQL.
The domain `Business` and `BusinessRemote` default to `ClientDataRetention.DEFAULT_MONTHS`; the
database module cannot see the domain, so `BusinessRetentionTest` pins both constants to the same value;
remote-to-domain and domain-to-local mapping copy the value directly. Existing custom periods are preserved. The mobile database is
the source of truth for this setting, so saving it with other business fields is intentional.
`CommonBusinessDataSource.doOnLogOut` clears the entire business row including this field.

## Business data export

The owner-only business data export status lives in `business_data_export`, one row per business,
owned by `CommonDataExportDataSource` in the business data module. Schema 26 adds the table with
`AutoMigration(25, 26)`; existing tables and rows are preserved. The row has no foreign key to `business`:
the export cache must not depend on the order in which businesses are refreshed, and it is removed
explicitly instead (lost ownership and logout).

- `BusinessDataExportDao.observe(businessId)` emits the nullable row of one business.
  [Get business data export](../operations/business/get-business-data-export.md) maps a record whose known
  expiry is at or before now to null without writing. A missing row also emits null.
- `refresh(businessId)` and successful [Start business data export](../operations/business/start-business-data-export.md)
  calls fetch from the network, then upsert the business's row through the separate `saveInDb()` call. The
  observer alone renders status. Network failures preserve the cached row.
- A 404 from the status or start endpoint means the caller does not own the business; the use case deletes
  the row (`BusinessDataExportDao.delete`) and the business's file before throwing `NotOwner`.
- [Delete expired business data export files](../operations/business/delete-expired-business-data-export-files.md)
  reads all rows (`getAll`) on app start and deletes the files of exports that are no longer downloadable.
- Cleared on logout: yes (`businessDataExportDao.clear()` and the whole `business_data_exports/` directory).

The JSON export payload is stored as one UTF-8 file per business at
`business_data_exports/<businessId>/<requestedAt>-<expiresAt>/bookkme-business-data.json` in the app cache
(epoch milliseconds), not in Room or preferences. [Download business data
export](../operations/business/download-business-data-export.md) reuses the file matching the current READY
export or downloads and saves it; `saveFile()` clears that business's directory first, so one file per
business is kept and other businesses are unaffected. New export requests and refreshes returning a status
that is not READY or already expired clear the business's directory. All filesystem access goes through
`FileProvider`. Android shares the file through the business presentation module's non-exported
`BusinessDataExportFileProvider`, which exposes only `cache/business_data_exports/`.

## Business link

The owner-only business link name lives in `business_link`, one row per business, owned by
`CommonBusinessLinkDataSource` in the business data module. Only `BusinessDatabase` holds it: its DAO is in the
`BusinessDaos`, which `ClientDatabase` does not implement. `BusinessDatabase` 27 adds the table with the
additive auto-migration 26 → 27; existing tables and rows are preserved. Like
`business_data_export`, the row has no foreign key to `business` and is removed explicitly.

- `BusinessLinkDao.observe(businessId)` emits the nullable row of one business; a missing row means the
  business has no link or it was never fetched, and the screen shows an empty name for both.
- [Get business link](../operations/business/get-business-link.md) `refresh(businessId)` upserts the fetched
  row, or deletes it when the backend answers `BUSINESS_LINK_NOT_FOUND` or a plain 404 (caller is not the
  owner). Network failures keep the cached row, so the screen works offline.
- [Set business link](../operations/business/set-business-link.md) upserts the row the backend returns after
  a successful save; a rejected save leaves it unchanged.
- Cleared on logout: yes (`businessLinkDao.clear()`).

## Business logo

The business's logo is two pieces. `business.logoVersion` is the version the backend sends in `Business.logo`
(proto 17) with every business read; it is written with the rest of the row in both databases and is `NULL` when
the business has no logo. The image itself lives in `business_logo`, one row per business, owned by
`CommonBusinessLogoDataSource` in the business data module. Only `BusinessDatabase` holds that table: its DAO is in
`BusinessDaos`, which `ClientDatabase` does not implement. `BusinessDatabase` 47 (`ClientDatabase` 18) adds the
column and the table with the additive auto-migration 46 → 47 (17 → 18 adds only the column); rows cached before
read no logo until the next [Refresh business info](../operations/business/refresh-business-info.md). The row has a
`CASCADE` foreign key to `business`, so deleting a business (logout, or a business missing from
`GET /api/business/mine`) deletes its image too.

- `BusinessLogoDao.observeImage(businessId)` emits the stored image bytes, or `null` without a row; Business
  settings renders it, falling back to the initials of the name.
- [Get business logo](../operations/business/get-business-logo.md) `refresh(businessId)` compares
  `business.logoVersion` with `business_logo.version`: equal does nothing, a missing logo deletes the row, a
  different version downloads `GET /api/business/{id}/logo?version=…` and upserts the row (a 404
  `BUSINESS_LOGO_NOT_FOUND` deletes it). A failed download keeps the stored image, so the screen works offline.
- [Update business](../operations/business/update-business.md) with a picked logo upserts the uploaded image
  under the version `PUT /api/business/{id}/logo` returns, then saves the business row with that `logoVersion`;
  the server re-encodes the image losslessly for PNG, so no download follows.
- Cleared on logout: yes (`businessLogoDao.clear()`, and by cascade from `businessDao.clear()`).
