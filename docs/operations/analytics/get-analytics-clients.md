[← Operations](../README.md)

# Get analytics clients

`GetAnalyticsClients.flow(businessId, period, scope)` → local only: `GetAnalyticsVisits.flow` (Room) and the
business's time zone from `GetAppointmentSettings.flow` (Room `appointment_settings`) ·
`GetAnalyticsClients.refresh(businessId, force)` → `GetAnalyticsVisits.refresh` · bound by `analyticsDomainModule()`

`flow` computes the client figures of the period and of the period before from the stored visits, for the whole
business or one employee's visits (`scope`), and emits them with whether the visits were ever downloaded; before the
first download every figure is zero. Today is the injected `Clock` in the business's time zone (the device's while
the settings are not cached). Only completed visits count as visits; missed ones count for the no-show figures.

- **First visits**: clients whose first completed visit is in the period (for an employee, the first with them).
- **Returning visits**: completed visits in the period with an earlier completed visit of the same client; **within
  60 days**: those whose previous completed visit is at most 60 days before; **median days between visits**: the
  lower middle of those gaps.
- **Active**: clients with a completed visit at most 90 days before the period's last day, or today for the current
  period; **active at the start**: the same on the day before the period.
- **Lost**: a client is lost on the 91st day after a completed visit with no completed visit in between; counted in
  the period holding that day (up to today), and, when it was the client's last visit, only without a scheduled
  appointment. **Churn**: lost ÷ active at the start.
- **Won back**: completed visits in the period more than 90 days after the client's previous one.
- **With / without an account**: the period's visits split by each visit's `hasAccount`: completed, missed, no-show
  rate (missed ÷ completed and missed) and completed visits per client with one in the group. A client with visits in
  both groups counts in both.
- **Top clients**: clients by completed visits in the period, then revenue; the account flag of their latest visit.
- **Repeated no-shows**: clients with two or more missed visits in the whole history, most first.

```mermaid
flowchart TD
    Flow([flow businessId, period, scope]) --> Combine{{combine}}
    Combine --> Visits[GetAnalyticsVisits.flow<br/>Room analytics_visit, analytics_scheduled_client, analytics_visit_sync]
    Combine --> Zone[(GetAppointmentSettings.flow<br/>time zone, else device)]
    Visits --> Scope[keep the scope's visits:<br/>all, or employeeId = scope.id]
    Zone --> Today[today = clock.now in time zone]
    Scope --> Calc[AnalyticsClientCalculation<br/>visits, scheduledClientIds, today]
    Today --> Calc
    Calc --> Figures[totals of the period and the period before,<br/>top clients of the period,<br/>repeated no-shows of the whole history]
    Figures --> Emit([emit AnalyticsClientReport isSynced, figures])

    Refresh([refresh businessId, force]) --> Delegate[GetAnalyticsVisits.refresh businessId, force]
    Delegate -- GetAnalyticsVisits.Error.AccessDenied --> Denied([throw GetAnalyticsClients.Error.AccessDenied])
    Delegate -- other error --> Rethrow([rethrow])
    Delegate -- done --> Done([done])
```
