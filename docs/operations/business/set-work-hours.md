[← Operations](../README.md)

# Set work hours

`SetWorkHours(businessId, days)` · called from `WorkHoursViewModel` (onboarding Work hours screen, opened from the
setup checklist on Home)

Saves the weekly hours of the business and gives the user's own employee the same working days, so the business
can be booked right after onboarding. Everything else on the business (name, address, socials, days off,
retention) is taken from the cached row unchanged. The employee keeps their own days off.

```mermaid
flowchart TD
    Start([invoke businessId, days]) --> Read[(BusinessDataSource.getBusinessById)]
    Read -- null --> E0([throw IllegalArgumentException])
    Read -- business --> Update[UpdateBusiness<br/>Business.Update from cached fields,<br/>schedule.days = days<br/>PUT /api/business/id]
    Update -- Error.ActiveDayWithoutWorkHours --> E1([throw Error.ActiveDayWithoutWorkHours])
    Update -- Error.EmptyWorkHourRange --> E2([throw Error.EmptyWorkHourRange])
    Update -- other error --> EX([rethrow])
    Update -- saved business, isScheduleSet = true in Room --> Own{employeeId set and<br/>permissions.employees.update?}
    Own -- no --> Done([return])
    Own -- yes --> Refresh[GetEmployee.refresh businessId, employeeId<br/>GET /api/business/businessId/employee/id]
    Refresh --> Flow[(GetEmployee.flow employeeId .first)]
    Flow -- null --> Done
    Flow -- employee --> Emp[UpdateEmployee<br/>schedule.days = business days, own days off kept<br/>PUT /api/business/businessId/employee/id]
    Emp --> Done
    Emp -- error --> EX
```

The business update is stored before the employee is touched, so a failed employee update leaves the business
hours saved and the step checked; the screen shows the error and stays open.
