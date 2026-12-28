[← Local database ER diagrams](README.md)

# Appointments

Booked appointments, pending appointment requests, and a business's booking settings. Written by
`CommonAppointmentDataSource`, `CommonAppointmentRequestDataSource`, `CommonBookingConflictDataSource` and
`CommonAppointmentSettingsDataSource`.

These tables have **no foreign key to `business`**. `businessId` is only indexed. Deleting a business row
does not cascade here, and the client/employee references are denormalized snapshot columns.

The entities and DAOs on this page live in `:database:schema`, and both `BusinessDatabase` and
`ClientDatabase` hold a copy (see [README](README.md)), except `appointment_request_conflict`, which only
`BusinessDatabase` holds.

Appointment statuses are stored by name: `SCHEDULED`, `COMPLETED`, `CANCELLED`, `NO_SHOW` and
`UNRESOLVED`. The unresolved outcome round-trips through the existing text column without a schema
migration. It is displayed as a neutral status and offers no mutation actions.

```mermaid
erDiagram
    APPOINTMENT ||--o{ APPOINTMENT_SERVICE_SNAPSHOT : "includes (CASCADE)"
    APPOINTMENT ||--o{ APPOINTMENT_ADJUSTMENT_SERVICE : "price adjustment adds (CASCADE)"
    APPOINTMENT_REQUEST ||--o{ APPOINTMENT_REQUEST_SERVICE_SNAPSHOT : "includes (CASCADE)"
    APPOINTMENT_REQUEST |o..o{ APPOINTMENT_REQUEST_CONFLICT : "is blocked in (logical)"
    APPOINTMENT |o..o{ APPOINTMENT_REQUEST_CONFLICT : "blocks in (logical)"
    APPOINTMENT_SETTINGS ||--o{ APPOINTMENT_SETTINGS_DAY_SCHEDULE : "has (CASCADE)"
    APPOINTMENT_SETTINGS ||--o{ APPOINTMENT_SETTINGS_WORKING_TIME : "has (CASCADE)"
    APPOINTMENT_SETTINGS ||--o{ APPOINTMENT_SETTINGS_DAY_OFF : "has (CASCADE)"
    APPOINTMENT_SETTINGS ||--o{ APPOINTMENT_SETTINGS_CLIENT_REMINDER : "has (CASCADE)"

    APPOINTMENT {
        uuid id PK
        uuid userId "logical FK -> backend user (creator)"
        uuid businessId "indexed; logical FK -> business.id, no constraint"
        uuid employeeId "default 000..0; logical FK -> employee.id"
        uuid employeeUserId "default 000..0"
        string employeeFullName "default ''; snapshot"
        instant date "range-queried per local day"
        string status "AppointmentStatus.name, incl. UNRESOLVED"
        string note
        string cancellationReason
        uuid clientId "logical FK -> client.id"
        string clientFullName "snapshot"
        string clientPhone "nullable; snapshot"
        string clientEmail "nullable; snapshot"
        uuid clientUserId "nullable; linked backend user, snapshot"
        string completedBy "nullable; AppointmentCompletedBy.name"
        string adjustedPriceCurrency "nullable; set iff a price adjustment exists"
        long adjustedPriceValue "nullable"
        string priceAdjustmentReason "nullable"
        string clientNote "default ''; the client's note from the request"
        string businessName "default ''; the business's current name, sent by the backend"
        int reference "nullable; seven-digit booking reference, unique within the business, null on rows cached before it or from a backend without it"
    }

    APPOINTMENT_REQUEST_CONFLICT {
        uuid requestId PK "logical FK -> appointment_request.id, no constraint"
        uuid appointmentId PK "indexed; logical FK -> appointment.id, no constraint"
        uuid businessId "indexed"
    }

    APPOINTMENT_SERVICE_SNAPSHOT {
        uuid appointmentId PK,FK
        uuid id PK "logical FK -> service.id"
        string name
        uuid groupId
        string groupName "default ''; the group's name when booked, sent by the backend"
        string priceCurrency
        long priceValue
        duration duration
        int count "default 1; booked quantity, expanded to repeated snapshots in the domain"
    }

    APPOINTMENT_ADJUSTMENT_SERVICE {
        uuid appointmentId PK,FK
        int position PK "order in PriceAdjustment.additionalServices"
        uuid id "logical FK -> service.id"
        string name
        uuid groupId
        string groupName "default ''; the group's name when booked, sent by the backend"
        string priceCurrency
        long priceValue
        duration duration
    }

    APPOINTMENT_REQUEST {
        uuid id PK
        uuid userId
        uuid businessId "indexed; no constraint"
        uuid employeeId "default 000..0"
        uuid employeeUserId "default 000..0"
        string employeeFullName "default ''"
        string status "AppointmentRequestStatus.name"
        instant date
        string note
        string declineReason
        uuid clientId
        string clientFullName
        string clientPhone "nullable"
        string clientEmail "nullable"
        uuid clientUserId "nullable; linked backend user, snapshot"
        string businessName "default ''; the business's current name, sent by the backend"
        int reference "nullable; seven-digit booking reference, unique within the business, null on rows cached before it or from a backend without it"
    }

    APPOINTMENT_REQUEST_SERVICE_SNAPSHOT {
        uuid requestId PK,FK
        uuid id PK
        string name
        uuid groupId
        string groupName "default ''; the group's name when booked, sent by the backend"
        string priceCurrency
        long priceValue
        duration duration
        int count "default 1; requested quantity, expanded to repeated snapshots in the domain"
    }

    APPOINTMENT_SETTINGS {
        uuid id PK
        uuid businessId UK "one settings row per business"
        string timeZone
        bool automaticApproval
        int inBetweenBreakInMinutes
        string appointmentNote
        bool permissionView "current user's APPOINTMENTS grant; default 0"
        bool permissionUpdate
        bool permissionDelete
        bool automaticCompletion "default 1"
        bool onlineBookingPaused "default 0; clients can't book online while 1"
        int maxBookingDaysAhead "default 730; days after today clients may book online, 1..730"
        int minBookingNoticeMinutes "default 0; minutes before its start an online booking must be made, 0..10080"
    }

    APPOINTMENT_SETTINGS_DAY_SCHEDULE {
        uuid settingsId PK,FK
        string dayOfWeek PK
        bool isActive
    }

    APPOINTMENT_SETTINGS_WORKING_TIME {
        uuid settingsId PK,FK
        string dayOfWeek PK
        string from PK
        string to PK
    }

    APPOINTMENT_SETTINGS_DAY_OFF {
        uuid settingsId PK,FK
        string start PK
        string end PK
    }

    APPOINTMENT_SETTINGS_CLIENT_REMINDER {
        uuid settingsId PK,FK
        string offset PK "ReminderOffset.name, at most two"
    }
```

- **Client reminder times.** `appointment_settings_client_reminder` holds the business's `clientReminders`, one
  row per `ReminderOffset`; no rows means no client reminders. It is replaced by `upsertWithChildren` with the
  other child tables. `BusinessDatabase` 34 / `ClientDatabase` 11 added it and cleared the cached
  `appointment_settings` rows (`AppointmentReminderMigration`), so no cached settings without reminder times are
  ever sent back on save; the screens fetch them again.

- **Per-day window.** `appointment` is queried by `[startOfDay, startOfNextDay)` computed in
  `TimeZone.currentSystemDefault()`, which is the *device* zone and not the business `timeZone`. Stale-row
  deletion in [Get appointments for business](../operations/appointments/get-appointments-for-business.md)
  covers only that window. The sync marker is per date:
  `appointments_prefs` / `last_synced_at_<businessId>_<yyyy-MM-dd>`.
- **History shares the table.** [Get appointment history](../operations/appointments/get-appointment-history.md)
  saves its pages into `appointment` and, without a search, deletes only the cached rows of the business within
  each page's dates (`getIdsBetween`), so the per-day lists and the history never remove each other's rows outside
  the range a response covers. `flow()` reads them with `observeHistory` (`order by date desc, id desc`), which
  applies the history filter in SQL: `status in (…)` unless `anyStatus`, `clientId`/`employeeId` when given and
  `date` in `[from, until)`, the start of the first day to the start of the day after the last in
  `TimeZone.currentSystemDefault()`.
- **Only requests assigned to the signed-in user are stored**, fetched page by page from
  `/request/history/{businessId}?employeeId=<own>&status=PENDING&order=SOONEST_FIRST`. `refresh()` of [Get assigned
  appointment requests](../operations/appointments/get-assigned-appointment-requests.md) replaces the cached rows with
  the first page and `loadMore()` adds the next one; `flow()` filters to `PENDING` and sorts by `date`. Sync marker:
  `appointment_requests_prefs` / `last_synced_at_<businessId>`. The cursor of the next page is not stored: the
  screen's `ListPager` keeps it in memory.
- **Requests whose time is taken.** `appointment_request_conflict` links a pending request to each scheduled
  appointment that takes its time or is too close to it for the break between appointments, as the backend reported
  them in the request's `conflicts` ([Get assigned appointment
  requests](../operations/appointments/get-assigned-appointment-requests.md)). Saving requests replaces the links of
  those requests (`replaceForRequests`) and drops the links of requests that are no longer stored. The requests and
  appointments themselves are saved into their own tables. The links have no foreign keys: a request or an appointment
  deleted by its own refresh must not fail or cascade, and a link whose row is missing is skipped when read. [Approving
  a request](../operations/appointments/approve-appointment-request.md) adds a link to every stored request the new
  appointment blocks. Added by `AutoMigration(50, 51)`
  in `BusinessDatabase` (a new table).
- **Repeated services.** The backend stores one `ServiceSnapshot` per booked count. Locally they collapse into one
  `appointment_service_snapshot` row per service id with a `count` (its PK is `(appointmentId, id)`), and
  `AppointmentLocal.toDomain()` expands it again. Without `count`, a service booked twice would come back once,
  and a reschedule built from the cached row would drop the extra booking on the server.
  `appointment_request_service_snapshot` does the same per `(requestId, id)`, for requests changed on the Request
  screen. Its `count` was added by `AutoMigration(49, 50)` in `BusinessDatabase` and `AutoMigration(20, 21)` in
  `ClientDatabase` (an additive column, default `1`, so a request cached before counts a repeated service once until its
  next refresh).
- **Client's note.** `clientNote` holds the note the client wrote on the request the appointment came from (wire
  field 13). The client-facing `GET /api/appointments/upcoming` blanks the business's own `note` and sends only this
  one, which the client web app shows as "Your note" on Booking details. Added by `AutoMigration(27, 28)` in
  `BusinessDatabase` and `AutoMigration(6, 7)` in `ClientDatabase` (an additive column, default `''`).
- **Business name.** `appointment.businessName` and `appointment_request.businessName` hold the name the backend sends
  with every appointment (wire field 14) and request (wire field 11): the business's current name when the row was
  fetched, so a rename shows after the next refresh. The client web app lists bookings across businesses by it
  without reading `business`. Added by `AutoMigration(29, 30)` in `BusinessDatabase` and `AutoMigration(7, 8)` in
  `ClientDatabase` (additive columns, default `''`, so rows cached before stay unnamed until their next refresh).
- **Booking reference.** `appointment.reference` and `appointment_request.reference` hold the seven-digit booking
  reference (1000000 to 9999999) the backend gives every booking (wire field 18 of `Appointment`, 15 of
  `AppointmentRequest`; an approved request passes its number to the appointment). The mapper reads `0` (not sent)
  and any value outside the range as no reference, shown nowhere. Appointment history matches a search of seven
  digits against `appointment.reference` (see [Get appointment history](../operations/appointments/get-appointment-history.md)).
  Added by `AutoMigration(45, 46)` in `BusinessDatabase` and `AutoMigration(16, 17)` in `ClientDatabase` (nullable
  columns, so rows cached before have none until their next refresh).
- **Service group name.** Every service snapshot row (`appointment_service_snapshot`, `appointment_adjustment_service`,
  `appointment_request_service_snapshot`) holds `groupName`, the name of the service's group when it was booked
  (wire field 6 of `ServiceSnapshot`), so the appointment forms show booked services under their group even after the
  group is renamed or deleted. Added by `AutoMigration(34, 35)` in `BusinessDatabase` and `AutoMigration(11, 12)` in
  `ClientDatabase` (additive columns, default `''`). Rows cached before stay unnamed until their next refresh, and their
  services are shown under a group without a name until then.
- **Price adjustment** is spread over the nullable `adjusted*`/`priceAdjustmentReason` columns plus
  `appointment_adjustment_service` (ordered by `position`). `adjustedPriceValue`/`adjustedPriceCurrency` being
  non-null is what marks an adjustment as present.
- **Writes:** list refreshes, [Get appointment](../operations/appointments/get-appointment.md)
  `refresh(id)`, [Create appointment](../operations/appointments/create-appointment.md),
  [Approve request](../operations/appointments/approve-appointment-request.md),
  [Update appointment](../operations/appointments/update-appointment.md),
  [Cancel appointment](../operations/appointments/cancel-appointment.md),
  [Complete appointment](../operations/appointments/complete-appointment.md) and
  [Mark appointment as no-show](../operations/appointments/mark-appointment-no-show.md)
  (`upsertWithServices` for one row, which also replaces the adjustment services). Every one of these saves the
  server result in a separate datasource call after the network call, so `AppointmentListViewModel` redraws from
  the table.
  [Get appointment request](../operations/appointments/get-appointment-request.md) `refresh(id)` and
  [Update appointment request](../operations/appointments/update-appointment-request.md) save one request.
  [Approve request](../operations/appointments/approve-appointment-request.md) and
  [Decline request](../operations/appointments/decline-appointment-request.md) delete the handled
  `appointment_request` row (`deleteByIds`), also when the backend says it was already handled (as does a rejected
  update), so request `flow()` subscribers drop it at once. In the client web app,
  [Withdraw appointment request](../operations/appointments/withdraw-appointment-request.md) instead sets the
  client's withdrawn request to `CANCELLED` (`updateStatus`), so its details screen shows it closed; upcoming
  refreshes only delete stale `PENDING` rows, so it stays cached until logout.
  [Get appointment](../operations/appointments/get-appointment.md) `flow(id)` observes only the
  database (`observeById`, `null` while the row is absent). Its `refresh(id)` fetches one appointment and saves the returned
  aggregate with the same `upsertWithServices` path. Failed reads do not overwrite the cache; no per-day
  sync marker is advanced by a single-record refresh.
- **Settings** are written by [Get appointment settings](../operations/appointments/get-appointment-settings.md)
  `refresh()` and [Update appointment settings](../operations/appointments/update-appointment-settings.md). They have no sync marker, because
  a `null` row is itself unambiguous.
- **Client web app.** In `ClientDatabase`, `appointment` and `appointment_request` hold only the signed-in client's
  own bookings, written by [Get upcoming bookings](../operations/appointments/get-upcoming-bookings.md) (Home's
  2 + 2) and [Get client bookings](../operations/appointments/get-client-bookings.md) (the Bookings screen's upcoming
  and past pages), both through `CommonClientBookingDataSource`. A period is a set of statuses: upcoming is
  `SCHEDULED` appointments and `PENDING` requests, past is `COMPLETED`/`CANCELLED`/`NO_SHOW`/`UNRESOLVED`
  appointments and `DECLINED`/`CANCELLED` requests. Each refresh or page deletes the cached bookings of its period
  within the dates it covers that the response no longer returns (`getIdsByStatusesBetween`, inclusive `date`
  bounds, either open) and upserts the rest; `observeByStatuses` reads a period back by `date`, optionally only the bookings with `date > startsAfter` (Home's upcoming section and the Bookings screen's upcoming tab pass the current time). These queries are
  not scoped by business, so they are used only on the web.
- Cleared on logout: yes, all of them.

## Client web app tables (`ClientDatabase` only)

Written by `CommonClientBookingDataSource` through `SavedBusinessDao` and `BookingInfoDao` (both in `ClientDaos`, so
`BusinessDatabase` does not hold them). No foreign keys: the business they refer to is read separately into `business` by
[Get businesses](../operations/business/get-businesses.md) and may be missing locally.

```mermaid
erDiagram
    SAVED_BUSINESS {
        uuid businessId PK "logical FK -> business.id, no constraint"
        bool enabled "takes appointments now"
        instant savedAt "observed ORDER BY savedAt DESC"
        instant lastVisitAt "nullable; start of the last COMPLETED appointment"
    }
    BOOKING_INFO {
        uuid businessId PK "logical FK -> business.id, no constraint"
        string appointmentNote "the business's note to clients; empty when it wrote none"
        bool onlineBookingPaused "default 0; the booking flow shows the pause while 1"
        int maxBookingDaysAhead "default 730; the Date & time step stops at today plus this"
        int minBookingNoticeMinutes "default 0; minutes from now the earliest online booking may start"
    }
```

- **`saved_business`** is replaced as a whole by [Get saved businesses](../operations/appointments/get-saved-businesses.md)
  `refresh()` (`replaceAll`: clear + upsert in one transaction), also run by
  [Save business](../operations/appointments/save-business.md).
- No sync marker: the Home screen treats an empty emission as "not loaded yet" until its first refresh finishes.
- Cleared on logout: yes (`savedBusinessDao.clear()`).
- **`booking_info`** holds one row per business a client opened the Review step of, upserted by
  [Get booking info](../operations/appointments/get-booking-info.md) `refresh()`
  (`GET /api/appointments/booking-info/{businessId}`) and deleted for that business when the backend answers 404
  (it no longer takes appointments). `flow()` observes the business's row, `null` until the first refresh.
  The Services step refreshes it too (through [Get booking catalog](../operations/booking/get-booking-catalog.md)), and
  [Get booking slots](../operations/booking/get-booking-slots.md) and
  [Send booking request](../operations/booking/send-booking-request.md) refresh it after `ONLINE_BOOKING_PAUSED`, so
  `onlineBookingPaused` follows a pause that starts while a client is booking; Send booking request also refreshes it
  after `BOOKING_TOO_FAR_AHEAD`, so `maxBookingDaysAhead` follows a limit lowered while a client is booking.
  [Get booking timetable](../operations/booking/get-booking-timetable.md) observes `maxBookingDaysAhead`.
- No sync marker: a single row per business, so a missing row already means "not loaded yet".
- Cleared on logout: yes (`bookingInfoDao.clear()`).
