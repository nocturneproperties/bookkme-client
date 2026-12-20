[← Operations](../README.md)

# Get appointment history (paged)

`GetAppointmentHistory.flow(AppointmentHistoryQuery)` / `.refresh(AppointmentHistoryQuery)` /
`.loadMore(AppointmentHistoryQuery, cursor)` →
`GET /api/appointments/history/{businessId}[?cursor=][&query=][&clientId=][&employeeId=][&status=…][&from=][&to=][&reference=]`
· called from `AppointmentHistoryViewModel` (through its `ListPager`)

`GetAppointmentHistory` is a `PagedSource<AppointmentHistoryQuery, Appointment>`:
`AppointmentHistoryQuery(businessId, search, filter)`, where `AppointmentHistoryFilter` holds `statuses`,
`from`/`to` (inclusive dates), `clientId` and `employeeId`. The route returns one `AppointmentPage` (`data` field 1,
`nextCursor` field 3, default 50 appointments), newest first by start, and the server finds a `query` in the
client's whole name (ignoring case) or in part of a service name. A search that is a booking reference (seven
digits from 1000000, a space allowed as it is shown, `BookingReference.parse`) is sent as `reference` instead of
`query`, and the server returns the appointment with that reference. The filter is sent as `clientId`, `employeeId`,
one `status` parameter per status (sorted by `AppointmentStatus` order) and `from`/`to` as ISO dates, compared with
the appointment's start in the business time zone. A `from` after `to` is rejected with
`HISTORY_DATE_RANGE_INVALID` (300034); the screen's date range picker never sends one. The pages are cached in the same `appointment`
table the per-day lists use ([Get appointments for business](get-appointments-for-business.md)), and the screen
renders only `flow()`.

- **Without a search or filter** each page replaces the cached appointments of the business within its own dates and keeps
  the rest, so rows the day lists cached outside them stay: the first page covers everything from its oldest
  appointment upwards, a later page its own first to last appointment, and the last page also everything older.
  An empty first and last page (no history) removes every cached appointment of the business; an empty later page
  removes nothing.
- **With a search or any filter** the found appointments are only added to the cache, so a filtered page never
  removes appointments of other statuses, clients, employees or dates.
- `loadMore` reads the page after the given cursor for the same query. A rejected cursor (`PAGE_CURSOR_INVALID`
  900004) restarts from the first page through `refresh`.
- `flow(query)` emits the cached appointments of the business matching the filter, `order by date desc, id desc`.
  The filter is applied in the Room query (`observeHistory`), since the table also holds rows the day lists and
  other queries cached: the status is one of `statuses` (none means any), the start is from the beginning of
  `from` until the beginning of the day after `to` in the device time zone, and the client and employee ids match
  when given. A search is matched on the device over that result: the client's full name or the name of a booked
  or provided service contains it (ignoring case, which SQLite's `LIKE` does only for ASCII letters). That matches
  at least what the server's `query` matches, so its results always show, while typing and offline it filters
  what is cached. A search that is a booking reference matches only the cached appointment with that `reference`
  instead. The history screen opened from a client card starts with that client's id.

The use case keeps no paging state; the cursor and query of the next page live in the screen's `ListPager`.

```mermaid
flowchart TD
    F([flow query]) --> Obs[(observeAppointmentHistoryInDb businessId, filter<br/>appointmentDao.observeHistory<br/>status in statuses unless none, clientId, employeeId,<br/>date from start of from until start of day after to<br/>order by date desc, id desc)]
    Obs --> Ref{search is a booking reference?}
    Ref -- yes --> RefFilt[reference equals it] --> FR
    Ref -- no --> Q{search blank?}
    Q -- yes --> FR
    Q -- no --> Filt[client name or service name contains search] --> FR([emit List Appointment])

    R([refresh query]) --> Net[AppointmentDataSource.getAppointmentHistory query, cursor = null<br/>GET /api/appointments/history/businessId?query or reference&clientId&employeeId&status&from&to]
    M([loadMore query, cursor]) --> Net2[getAppointmentHistory query, cursor<br/>GET .../history/businessId?cursor&query&filters]
    Net2 -- 422 PAGE_CURSOR_INVALID 900004 --> R
    Net --> S{search or filter?}
    Net2 --> S
    S -- yes --> Save
    S -- no --> Range[dates of the page<br/>first page: no newest bound<br/>last page: no oldest bound<br/>empty later page: skip]
    Range --> Ids[(getAppointmentIdsInDb businessId, oldest, newest)]
    Ids --> Stale{ids not in page?}
    Stale -- yes --> Del[(deleteAppointmentsInDb staleIds)]
    Stale -- no --> Save
    Del --> Save[(saveAppointmentsInDB page, upsertWithServices)]
    Save --> RR([return Page])
```
