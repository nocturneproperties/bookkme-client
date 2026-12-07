[← Operations](../README.md)

# Observe pushed schedule day

`ObservePushedScheduleDay(businessId)` / `.consume(businessId, date)` → local only
· called from `AppointmentListViewModel` (the Home schedule, mobile app)

The `appointment.employee_day_summary` push (key `appointment_day:<businessId>:<date>`, data `businessId` and
`date` as business-local `YYYY-MM-DD`) is turned into `PushTarget.AppointmentDay` by
`AppointmentDaySummaryPushHandler`. [Open push target](../business/open-push-target.md) switches the dashboard to
that business and returns the Home stack to the schedule. `AppointmentDay` needs two consumers, `DASHBOARD` and
`SCHEDULE`, so it stays in `PendingPushTarget` until both have consumed it, in either order. The schedule list
observes it as `SCHEDULE` for its current business, so the day is only picked once the business switch is done. It
then selects the day (week strip, date picker, appointments of that day) and consumes the target as `SCHEDULE`.
Consuming touches only that target, so a newer tap is kept.

```mermaid
flowchart TD
    Start([invoke businessId]) --> Pending[(PendingPushTarget.observe SCHEDULE)]
    Pending --> Type{AppointmentDay<br/>of businessId?}
    Type -- no --> Wait([wait])
    Type -- yes --> Emit([emit date])
    Emit --> Show[AppointmentListViewModel<br/>selects the day]
    Show --> Consume[consume businessId, date<br/>PendingPushTarget.consume AppointmentDay, SCHEDULE<br/>removed once DASHBOARD consumed it too]
```
