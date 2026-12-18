[← Operations](../README.md)

# Update business

`UpdateBusiness(model: Business.Update)` → `PUT /api/business/{id}`
· called from `BusinessSettingsViewModel`

Reads the cached business first and fails with `IllegalArgumentException` (`requireNotNull`) if it is not
cached. It copies the editable fields over the cached row, so fields that are not editable, such as the
permission columns and the time zone, are preserved. The PUT returns no body, so the **locally merged value**
is what gets written back to Room, not a server response. Saving the business marks its work hours as set on
the backend (`scheduleSet`), so the merged row sets `isScheduleSet = true` and the onboarding work hours step is checked
without another fetch.

A sent schedule also replaces the weekly hours of every employee who follows the business schedule
(`Employee.followsBusinessSchedule`), in the same backend transaction; their own days off are kept. So when the
saved schedule differs from the cached one, the use case refreshes the employees ([Get employees](../employees/get-employees.md)
`refresh`, `GET /api/business/{id}/employee`), and the cards of the employees who follow show the new hours, also
offline. The refresh runs only when the user may view employees (`permissions.employees.view`), and its failure is
ignored: the business is saved, and the next employees refresh brings the cache in line.

```mermaid
flowchart TD
    Start([invoke model]) --> Read[(BusinessDataSource.getBusinessById model.id)]
    Read -- null --> E0([throw IllegalArgumentException])
    Read -- current --> Merge[current.copy name, description, address, location,<br/>currency, socials, schedule,<br/>retention = model value or cached value,<br/>isScheduleSet = true]
    Merge --> Net[BusinessDataSource.updateBusiness<br/>PUT /api/business/id]
    Net -- 2xx --> Save[(saveBusinessInDB merged<br/>upsertWithChildren; non-null retention)]
    Save --> Changed{merged schedule differs<br/>from the cached schedule<br/>and permissions.employees.view}
    Changed -- no --> R([return merged Business])
    Changed -- yes --> Employees[GetEmployees.refresh businessId<br/>GET /api/business/id/employee<br/>failure ignored]
    Employees --> R
    Net -- business error --> Code{errorCode}
    Code -- 200019 BUSINESS_ACTIVE_DAY_WITHOUT_WORK_HOURS --> E1([throw Error.ActiveDayWithoutWorkHours])
    Code -- 200042 BUSINESS_EMPTY_WORK_HOUR_RANGE --> E3([throw Error.EmptyWorkHourRange])
    Code -- 200020 BUSINESS_INVALID_DAY_OFF_RANGE --> E2([throw Error.InvalidDayOffRange])
    Code -- 200035 --> Added200035([throw Error.InvalidCurrency])
    Code -- 200036 --> Added200036([throw Error.CurrencyLocked])
    Code -- 200041 --> Added200041([throw Error.InvalidRetentionPeriod])
    Code -- other --> EX([rethrow])
```

A working range whose end is before its start runs past midnight; one that starts and ends at the same time
is rejected with `EmptyWorkHourRange`. Saving the business schedule changes only the weekly hours of the employees
who follow the business schedule; the others keep their own hours.

`clientDataRetentionMonths` is persisted and sent in the update. A null value in `Business.Update`
preserves the cached period. Cached periods are non-null with a 36-month default.

Business Settings on Android and iOS displays the stored retention value in months and explains that
client details on ended appointments and requests are anonymized or deleted after that period.
The ViewModel accepts unsigned whole numbers in `ClientDataRetention.ALLOWED_MONTHS` (12 to 120 inclusive)
and disables Save while the value is invalid. Save runs under a `DropLatest` launch key, so a repeated
tap while a save is running is ignored. It handles
`InvalidRetentionPeriod` (200041) as an inline field error. Retention edits participate in save-button
and discard-confirmation state. The persisted and domain periods are non-null and default to 36 months, including rows migrated
from an older cache. The backend response model also carries non-null retention; mapping copies it
directly into the domain record. The mobile database is authoritative for retention;
saves continue sending the merged cached period with the other business fields.
The business update's network call, cache write and error mapping are unchanged by the employees refresh.
