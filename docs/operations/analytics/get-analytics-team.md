[← Operations](../README.md)

# Get analytics team

`GetAnalyticsTeam.flow(businessId, period)` → local only (combines `GetAnalyticsDays.flow`,
`GetAppointmentSettings.flow`, `GetEmployees.flow`, `ObserveUserBusinessesChanges`) · `GetAnalyticsTeam.refresh(businessId, period, force)` →
`GetAnalyticsDays.refresh` for the period and the one before it · bound by `analyticsDomainModule()`; read by the
Team screen, the Team card of Analytics (owner only) and the team notes of a person's analytics

`flow` builds the same snapshot as [Get analytics report](get-analytics-report.md) and lists the business's people:

- every person who is not suspended, and a suspended person only when they earned something in the period;
- each with their own totals for the period and the period before, and their share of the business revenue;
- sorted by revenue, highest first, then by position;
- position is the person's index among the business's employees sorted by when they joined, so a person keeps their
  colour when the period or the order changes.

The team's `total` and `previousTotal` are the business totals. In a period without appointments every person is
listed with zeros, in the business's currency; `team` is `null` only while there is no row and the business is not
stored.

```mermaid
flowchart TD
    Flow([flow businessId, period]) --> Combine{{combine}}
    Combine --> Days[(GetAnalyticsDays.flow<br/>previous.start..period.end)]
    Combine --> Settings[(GetAppointmentSettings.flow<br/>Room appointment_settings)]
    Combine --> Employees[(GetEmployees.flow<br/>Room employee, filtered by businessId)]
    Combine --> Business[(ObserveUserBusinessesChanges<br/>Room business: currency)]
    Days --> Snapshot[AnalyticsSnapshot]
    Settings --> Snapshot
    Employees --> Snapshot
    Business --> Snapshot
    Snapshot --> Currency{currency of the first row,<br/>else of the business?}
    Currency -- none --> Empty([emit AnalyticsTeamReport isSynced, team = null])
    Currency -- found --> Positions[position = index by employee createdAt]
    Positions --> Members[per person: totals current and previous,<br/>revenue share = earned ÷ business earned]
    Members --> Filter[drop suspended people who earned nothing]
    Filter --> Sort[sort by earned desc, then position]
    Sort --> Emit([emit AnalyticsTeamReport isSynced, team])

    Refresh([refresh businessId, period, force]) --> Fetch[GetAnalyticsDays.refresh<br/>previous.start..period.end, force]
    Fetch -- GetAnalyticsDays.Error.AccessDenied --> Denied([throw GetAnalyticsTeam.Error.AccessDenied])
    Fetch -- other error --> Rethrow([rethrow])
    Fetch -- ok --> Done([done; flow emits the stored days])
```
