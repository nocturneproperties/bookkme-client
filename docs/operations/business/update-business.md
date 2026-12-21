[← Operations](../README.md)

# Update business

`UpdateBusiness(model: Business.Update)` → `PUT /api/business/{id}`, then `PUT /api/business/{id}/logo` when a logo
was picked · called from `BusinessSettingsViewModel`

Reads the cached business first and fails with `IllegalArgumentException` (`requireNotNull`) if it is not
cached. It copies the editable fields over the cached row, so fields that are not editable, such as the
permission columns and the time zone, are preserved. The PUT returns no body, so the **locally merged value**
is what gets written back to Room, not a server response. Saving the business marks its work hours as set on
the backend (`scheduleSet`), so the merged row sets `isScheduleSet = true` and the onboarding work hours step is checked
without another fetch.

A sent schedule also replaces, in the same backend transaction, the followed parts of every employee who follows the
business (`Employee.scheduleFollowing`): the weekly hours of `WORKING_WEEK` followers, who keep their own days off and
extra working days, and the whole schedule of `FULL` followers. So when the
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
    Save --> HasLogo{model.logo picked?}
    HasLogo -- no --> Changed{merged schedule differs<br/>from the cached schedule<br/>and permissions.employees.view}
    HasLogo -- yes --> Upload[BusinessLogoDataSource.uploadLogo<br/>PUT /api/business/id/logo<br/>BusinessLogoRequest image]
    Upload -- 200 BusinessLogo path, version --> SaveLogo[(saveLogoInDb id, version, image<br/>BusinessLogoDao.upsert)]
    SaveLogo --> SaveVersion[(saveBusinessInDB merged with logoVersion = version)]
    SaveVersion --> Changed
    Upload -- business error --> LogoCode{errorCode}
    LogoCode -- 200065 / 200066 / 200067 / 200068 --> ELogo([throw Error.LogoRejected])
    LogoCode -- other --> EX
    Changed -- no --> R([return merged Business])
    Changed -- yes --> Employees[GetEmployees.refresh businessId<br/>GET /api/business/id/employee<br/>failure ignored]
    Employees --> R
    Net -- business error --> Code{errorCode}
    Code -- 200019 BUSINESS_ACTIVE_DAY_WITHOUT_WORK_HOURS --> E1([throw Error.ActiveDayWithoutWorkHours])
    Code -- 200042 BUSINESS_EMPTY_WORK_HOUR_RANGE --> E3([throw Error.EmptyWorkHourRange])
    Code -- 200020 BUSINESS_INVALID_DAY_OFF_RANGE --> E2([throw Error.InvalidDayOffRange])
    Code -- 200071 BUSINESS_EXTRA_WORK_DAY_WITHOUT_WORK_HOURS --> E4([throw Error.ExtraWorkDayWithoutWorkHours])
    Code -- 200072 BUSINESS_EXTRA_WORK_DAY_IN_PAST --> E5([throw Error.ExtraWorkDayInPast])
    Code -- 200073 BUSINESS_DUPLICATE_EXTRA_WORK_DAY --> E6([throw Error.DuplicateExtraWorkDay])
    Code -- 200074 BUSINESS_EXTRA_WORK_DAYS_LIMIT_REACHED --> E7([throw Error.ExtraWorkDaysLimitReached])
    Code -- 200035 --> Added200035([throw Error.InvalidCurrency])
    Code -- 200036 --> Added200036([throw Error.CurrencyLocked])
    Code -- 200041 --> Added200041([throw Error.InvalidRetentionPeriod])
    Code -- other --> EX([rethrow])
```

A working range whose end is before its start runs past midnight; one that starts and ends at the same time
is rejected with `EmptyWorkHourRange`. Saving the business schedule changes only the employees who follow the
business; the others keep their own schedule.

The schedule carries the extra working days (`Schedule.extraWorkDays`, wire field 3: `date` 1, `workingTime` 2), dates
the business works outside its weekly hours or inside a day off. Each needs at least one time range (200071), must not
be in the past unless it was already saved, since the backend's daily cleanup of past days may not have run yet
(200072), a date may appear once (200073) and at most 30 are kept (200074). The backend gives them to `FULL`
followers only; `WORKING_WEEK` followers keep their own extra working days.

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

A picked logo (`Business.Update.logo`, `null` when none was picked) is uploaded after the business fields are saved, so a
rejected field edit sends no image. Business settings prepares it with `ImageProcessor.squareThumbnail`: a square of
at most 256 × 256 pixels, PNG, or JPEG when the PNG would exceed the backend's 200 KB. `PUT /api/business/{id}/logo`
answers the logo's `path` and `version`; the use case stores the uploaded bytes in `business_logo` under that version
and writes it to `business.logoVersion`, so [Get business logo](get-business-logo.md) does not download it again (the
backend re-encodes the image without its metadata; a PNG keeps its pixels). The backend rejects an image over 200 KB
(200065), one that is not PNG or JPEG (200066), not square (200067) or larger than 256 px (200068); all four throw
`LogoRejected`, and the fields saved before stay saved. Business settings then explains the image cannot be used and
keeps the pick unsaved, so Save stays on. A suspended employee (403, 200034) gets the generic error.
