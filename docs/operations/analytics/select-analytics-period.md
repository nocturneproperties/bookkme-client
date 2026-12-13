[← Operations](../README.md)

# Select analytics period

`SelectAnalyticsPeriod(businessId, period)` → local only (`AnalyticsPeriodDataSource`, in memory) · called by every
analytics screen's ViewModel when the owner or employee picks Week, Month, a custom range, or the previous or next
period in the shared period control; bound by `analyticsDomainModule()`

Keeps the picked period for the business, so [Observe analytics period](observe-analytics-period.md) shows it on every
analytics screen until another one is picked or the user logs out. Other businesses' periods are untouched. The
previous period of a week is the week before, of a month the month before, and of a custom range the same number of
days right before it (`AnalyticsPeriod.previous()`); the next one mirrors it.

```mermaid
flowchart TD
    Start([invoke businessId, period]) --> Save[AnalyticsPeriodDataSource.savePeriod businessId, period<br/>in-memory MutableStateFlow]
    Save --> Done([return])
```
