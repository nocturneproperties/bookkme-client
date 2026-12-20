[← Operations](../README.md)

# Observe business schedule

`ObserveBusinessSchedule(businessId)` → `Flow<WorkingSchedule?>` · local only · called from `EditEmployeeViewModel`

The schedule of the employee's business, read from Room through the business feature's
[Get businesses](../business/get-businesses.md) `flow(setOf(businessId))`, or `null` while the business is not cached.
It is a wrapper, so employees presentation does not depend on the business domain.

Edit employee compares each of the employee's extra working days with it: a date the business is closed on gets "The
business is closed on this day, so clients can’t book it.", and hours outside the business hours of that date get "Only
the time when the business is open too can be booked." (`WorkingSchedule.workingTimeOn(date)`,
`WorkHour.isWithin(hours)`). An employee who follows the whole business schedule gets no notices.

```mermaid
flowchart TD
    Start([invoke businessId]) --> Read[(GetBusinesses.flow setOf businessId<br/>Room business + schedule tables)]
    Read -- no row --> Null([emit null])
    Read -- business --> Emit([emit business.schedule])
```
