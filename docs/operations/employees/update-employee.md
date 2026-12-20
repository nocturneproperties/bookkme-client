[← Operations](../README.md)

# Update employee

`UpdateEmployee(employee)` → `PUT /api/business/{businessId}/employee/{id}` **and**
`PUT /api/business/{businessId}/employee/{id}/permissions`, sent concurrently (the permissions request is skipped
when the edited employee is the business owner or the current user is not) · called from `EditEmployeeViewModel`

It first normalizes the label: surrounding spaces are trimmed and a blank label becomes `null`, so the backend
clears it. A label longer than `Employee.LABEL_MAX_LENGTH` (100, the backend's limit) throws
`Error.LabelTooLong` before any request is sent; the edit screen already shows that error on the field while
typing and keeps Save disabled.

Then it asks [Is business owner](is-business-owner.md) twice. Only the business owner may change permission
levels, so when the current user is not the owner (`IsBusinessOwner(businessId)` is `false`) the permissions
request is not sent. The backend also rejects every permissions request for the owner's own record with
`BUSINESS_OWNER_PERMISSIONS_IMMUTABLE` (200030), because the owner always has full access, so it is skipped when
`IsBusinessOwner(employee.userId, businessId)` is `true` as well. In both cases only the profile request is sent,
and its response, including the unchanged permissions, is saved and returned.

Before sending, an employee who follows the business gets the followed parts of the cached business schedule
([Get businesses](../business/get-businesses.md) `flow`, Room only): `ScheduleFollowing.scheduleFor(own, business)`
keeps the employee's own schedule for `OWN`, replaces the weekly hours for `WORKING_WEEK` (days off and extra working
days stay the employee's own) and takes the whole business schedule for `FULL`. When the business is not cached the
schedule is sent as it is.

The profile, label, services, schedule and `scheduleFollowing` go in an `EmployeeUpdateModel` (`label` is
wire field 13; a request without it clears the label; `scheduleFollowing` is wire field 15: `OWN` 0, `WORKING_WEEK` 1,
`FULL` 2). Choosing a following mode makes the backend replace the followed parts with the business's; `OWN` keeps the
sent schedule as the employee's own. While the stored employee follows the business, the followed parts that are sent
must equal the business's, otherwise the backend rejects the update with
`BUSINESS_EMPLOYEE_SCHEDULE_FOLLOWS_BUSINESS` (200070), for example when the business schedule changed after the edit
screen loaded it. The schedule carries the extra working days (`Schedule.extraWorkDays`, wire field 3): each needs at
least one time range (200075), must not be in the past unless it was already saved (200076), a date may appear once
(200077) and at most 30 are kept (200078). The permissions go in an
`EmployeePermissionsRequest`, which has one optional `ResourcePermission` field per resource (`business`,
`employees`, `clients`, `services`, `appointments`). The backend keeps the current grant of an omitted field.
The client always sends all five fields. The two requests run in
parallel (`coroutineScope` + two `async`). The returned employee takes its profile, services and schedule from
the first response and its `permissions` from the second, and is then upserted into the `employee` tables so the
list and the edit screen show it right away.

If either request fails, the other is cancelled, nothing is written to the database, and the error is mapped
below. The backend may already have applied the request that finished first. The next
[Get employees](get-employees.md) refresh brings the cache back in line.

```mermaid
flowchart TD
    Start([invoke employee]) --> Norm[label trimmed, blank → null]
    Norm --> Len{label longer than<br/>LABEL_MAX_LENGTH 100}
    Len -- yes --> EL([throw Error.LabelTooLong])
    Len -- no --> Mode{scheduleFollowing}
    Mode -- OWN --> Cur
    Mode -- WORKING_WEEK or FULL --> Biz[(GetBusinesses.flow businessId<br/>Room business)]
    Biz -- not cached --> Cur
    Biz -- business --> Follow[schedule = scheduleFollowing.scheduleFor<br/>own schedule, business schedule]
    Follow --> Cur{IsBusinessOwner businessId<br/>current user is owner}
    Cur -- no --> NetO
    Cur -- yes --> Owner{IsBusinessOwner employee.userId, businessId}
    Owner -- yes --> NetO[EmployeeDataSource.updateEmployee<br/>PUT /api/business/businessId/employee/id<br/>body EmployeeUpdateModel]
    NetO -- 2xx Employee --> Save
    NetO -- business error --> Code
    Owner -- no --> Par{{coroutineScope: both requests in parallel}}
    Par --> Net1[EmployeeDataSource.updateEmployee<br/>PUT /api/business/businessId/employee/id<br/>body EmployeeUpdateModel]
    Par --> Net2[EmployeeDataSource.updateEmployeePermissions<br/>PUT /api/business/businessId/employee/id/permissions<br/>body EmployeePermissionsRequest all 5 resources]
    Net1 -- 2xx Employee --> Merge[profile response + permissions of permissions response]
    Net2 -- 2xx Employee --> Merge
    Merge --> Save[(saveEmployeesInDb listOf merged<br/>upsertAllWithChildren)]
    Save --> R([return Employee])
    Net1 -- business error --> Code{errorCode}
    Net2 -- business error --> Code
    Code -- 200021 EMPLOYEE_VALIDATION_ERROR --> E1([throw Error.ValidationError])
    Code -- 200022 EMPLOYEE_ACTIVE_DAY_WITHOUT_WORK_HOURS --> E2([throw Error.ActiveDayWithoutWorkHours])
    Code -- 200043 EMPLOYEE_EMPTY_WORK_HOUR_RANGE --> E5([throw Error.EmptyWorkHourRange])
    Code -- 200023 EMPLOYEE_INVALID_DAY_OFF_RANGE --> E3([throw Error.InvalidDayOffRange])
    Code -- 200070 EMPLOYEE_SCHEDULE_FOLLOWS_BUSINESS --> E6([throw Error.ScheduleFollowsBusiness])
    Code -- 200075 EMPLOYEE_EXTRA_WORK_DAY_WITHOUT_WORK_HOURS --> E7([throw Error.ExtraWorkDayWithoutWorkHours])
    Code -- 200076 EMPLOYEE_EXTRA_WORK_DAY_IN_PAST --> E8([throw Error.ExtraWorkDayInPast])
    Code -- 200077 EMPLOYEE_DUPLICATE_EXTRA_WORK_DAY --> E9([throw Error.DuplicateExtraWorkDay])
    Code -- 200078 EMPLOYEE_EXTRA_WORK_DAYS_LIMIT_REACHED --> E10([throw Error.ExtraWorkDaysLimitReached])
    Code -- 200027 INSUFFICIENT_GRANT_PERMISSION --> E4([throw Error.InsufficientGrant])
    Code -- other --> EX([rethrow])
```
