[← Local database ER diagrams](README.md)

# Whole-database overview

Solid lines are **real** SQLite foreign keys, all declared `ON DELETE CASCADE`. Every other reference between
tables is a plain `uuid` column with no constraint, a *logical* reference. Most of these point at
denormalized snapshot data, and the others point at rows that may simply not be cached yet. Child tables of an
aggregate (schedules, snapshots, channels) are omitted here; see each feature's diagram.

```mermaid
erDiagram
    BUSINESS ||--o{ CLIENT : "businessId FK"
    BUSINESS ||--o{ EMPLOYEE : "businessId FK"
    BUSINESS ||--o{ EMPLOYEE_INVITATION : "businessId FK"
    BUSINESS ||--o{ BOOKABLE_EMPLOYEE : "businessId FK (ClientDatabase)"
    BUSINESS ||--o{ SERVICE_GROUP : "businessId FK"
    BUSINESS ||--o{ SERVICE : "businessId FK"
    BUSINESS ||--o| DASHBOARD_BUSINESS : "businessId FK"
    BUSINESS ||--o| BUSINESS_LOGO : "businessId FK (BusinessDatabase)"
    SERVICE_GROUP ||--o{ SERVICE : "groupId FK"

    BUSINESS |o..o{ APPOINTMENT : "businessId (logical)"
    BUSINESS |o..o{ APPOINTMENT_REQUEST : "businessId (logical)"
    BUSINESS |o..o| APPOINTMENT_SETTINGS : "businessId (logical, UK)"
    CLIENT |o..o{ APPOINTMENT : "clientId (logical, snapshot cols)"
    EMPLOYEE |o..o{ APPOINTMENT : "employeeId (logical, snapshot cols)"
    SERVICE |o..o{ APPOINTMENT : "via appointment_service_snapshot.id"
    SERVICE |o..o{ EMPLOYEE : "via employee_service_snapshot.id"
    SERVICE |o..o{ BOOKABLE_EMPLOYEE : "via bookable_employee_service.id"
    USER_PROFILE |o..o| NOTIFICATION_SETTINGS : "userId (logical, UK)"
    BUSINESS |o..o| BUSINESS_DATA_EXPORT : "businessId (logical, PK)"
    BUSINESS |o..o| BUSINESS_LINK : "businessId (logical, PK)"
    BUSINESS |o..o{ ANALYTICS_DAY : "businessId (logical, PK part)"
    BUSINESS |o..o{ ANALYTICS_SYNCED_DAY : "businessId (logical, PK part)"
    EMPLOYEE |o..o{ ANALYTICS_DAY : "employeeId (logical, PK part)"

    PERSONAL_DATA_EXPORT {
        int id PK "singleton 0"
    }
    BUSINESS_DATA_EXPORT {
        uuid businessId PK
    }
    BUSINESS_LINK {
        uuid businessId PK
    }
    BUSINESS_LOGO {
        uuid businessId PK
    }
    ANALYTICS_DAY {
        uuid businessId PK
        uuid employeeId PK
        string day PK
    }
    ANALYTICS_SYNCED_DAY {
        uuid businessId PK
        string day PK
    }
    LEGAL_DOCUMENT_STATUS {
        string document PK
    }
    BUSINESS {
        uuid id PK
    }
    CLIENT {
        uuid id PK
    }
    EMPLOYEE {
        uuid id PK
    }
    EMPLOYEE_INVITATION {
        uuid id PK
    }
    SERVICE_GROUP {
        uuid id PK
    }
    SERVICE {
        uuid id PK
    }
    APPOINTMENT {
        uuid id PK
    }
    APPOINTMENT_REQUEST {
        uuid id PK
    }
    APPOINTMENT_SETTINGS {
        uuid id PK
    }
    USER_PROFILE {
        uuid id PK
    }
    NOTIFICATION_SETTINGS {
        uuid id PK
    }
```

## Why some references are logical

- **Business data export status** is keyed by `businessId` without a foreign key. It is removed explicitly
  together with the downloaded file (when the backend reports that the caller no longer owns the business,
  and on logout), so a refresh of the business list can never cascade it away or make its insert fail.

- **Analytics days** are keyed by business, employee and day without foreign keys: they come from the
  appointments service, which may report employees and businesses not cached yet, and a refresh of the
  business list must not cascade away days that are final and never fetched again. Logout clears them.
- **Appointments and requests** keep the client, employee and services as snapshots taken when the backend
  returned them. A client deleted later should not delete the appointment history, and a price change should not
  rewrite past bookings.
- **The appointment feature is a separately enabled plugin** (see [Enable appointments
  plugin](../operations/business/enable-appointments-plugin.md)). Its tables can be populated for a
  business whose other lists were never fetched.
- **Upsert order is not guaranteed across features.** [Background data fetch](../operations/authorization/initial-app-data-fetch.md)
  refreshes services, groups, clients and employees one after another, in Koin registration order. A hard FK from, say,
  `employee_service_snapshot` to `service` would make the employee insert fail whenever services had not been
  cached yet.

## Cascade consequences

Deleting one `business` row removes all of its clients, employees (and their schedules/snapshots),
invitations, service groups and services, and in `ClientDatabase` its bookable employees (and their services and schedules). Its appointments, requests and appointment settings **survive**.
Business rows are deleted on logout (`businessDao.clear()`), which empties every table anyway, and by
[Refresh business info](../operations/business/refresh-business-info.md) for businesses missing from
`GET /api/business/mine` (`businessDao.deleteByIds`), which fires the cascade above and leaves that business's
appointment rows behind. The other cascades that fire in practice are `service_group` → `service`
([Delete service group](../operations/services/delete-service-group.md)) and the parent-to-child aggregate
cascades triggered by the `deleteByIds` stale-row deletion inside each `refresh()`.

Confirmed client deletion is an explicit cross-feature invalidation: `ClientsDao.deleteWithAppointmentCaches`
deletes matching appointment/request rows and then the client atomically. It does not introduce an FK,
and deleting a client through other reconciliation paths does not trigger this explicit operation.

Legal-document acceptance is a current-account read cache keyed by document type. It has no FK to
`user_profile`; `CommonLegalDocumentsDataSource` clears it on logout. See [Settings](settings.md).

Personal export status is a separate current-account cache with singleton key `0`, no profile FK and
explicit logout cleanup through `CommonDataExportDataSource`. A missing row means unknown; a saved
`NONE` row with all timestamps null means no request history. See [Settings](settings.md).

## Encryption

Every table above is stored encrypted, and none of it is in a backup. `BusinessDatabase` (`bookkme.db`, Android and
iOS) uses SQLCipher 4, and `ClientDatabase` (`bookk_me_client.db`, web) uses SQLite3 Multiple Ciphers. Each has one
random key: per install on the phones, kept in the Android Keystore or the iOS Keychain (`ThisDeviceOnly`), and per
device on the web, kept by the server and handed to the SQLite worker after each sign-in, never stored in the
browser. Logout clears the tables but keeps the file and the key, and the cleared rows are
overwritten (`secure_delete`). A lost key deletes the database, which is then fetched again. The details are in
[Encryption at rest](README.md#encryption-at-rest).
