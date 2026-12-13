[← Operations](../README.md)

# Observe analytics period

`ObserveAnalyticsPeriod.flow(businessId)` → local only (`AnalyticsPeriodDataSource`, in memory, and
`GetAppointmentSettings.flow`, Room `appointment_settings`) · observed by every analytics screen's ViewModel through
`AnalyticsPeriodControl`; bound by `analyticsDomainModule()`

Emits the period the analytics screens show, with today's date in the business's time zone. The period is the one
picked last on any analytics screen ([Select analytics period](select-analytics-period.md)), so it carries over while
moving between them; until one is picked it is the current month. Today comes from the injected `Clock` in the time
zone of the business's cached appointment settings, or the device's time zone while they are not cached. The
selection tells whether a later period may be shown: `canGoForward` is `false` while the period ends today or later.

```mermaid
flowchart TD
    Start([flow businessId]) --> Combine{{combine}}
    Combine --> Period[AnalyticsPeriodDataSource.observePeriod businessId<br/>in-memory MutableStateFlow]
    Combine --> Settings[(GetAppointmentSettings.flow businessId<br/>Room appointment_settings)]
    Settings --> Zone{settings cached?}
    Zone -- yes --> BusinessZone[settings.timeZone]
    Zone -- no --> DeviceZone[TimeZone.currentSystemDefault]
    BusinessZone --> Today[today = clock.todayIn timeZone]
    DeviceZone --> Today
    Period --> Picked{period picked?}
    Today --> Picked
    Picked -- yes --> Chosen[the picked period]
    Picked -- no --> Current[AnalyticsPeriod.Month.of today]
    Chosen --> Emit([emit AnalyticsPeriodSelection period, today])
    Current --> Emit
```
