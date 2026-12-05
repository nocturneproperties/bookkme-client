[← Operations](../README.md)

# Observe business employees

`ObserveBusinessEmployees()` → `GetEmployees.flow()`, **local only**
· called from `AppointmentHistoryViewModel` for the employee filter chip

Appointments' wrapper over the employees feature's [Get employees](../employees/get-employees.md), so the
appointments presentation never depends on the employees domain. It emits every cached employee of the dashboard
business, suspended ones included (their past appointments stay in the history), mapped to the `EmployeeSnapshot`
appointments use (`id`, `userId`, `fullName`). The list is refreshed in the background by `GetEmployees` as a
`BusinessDataFetchAction`, so this makes no network request. The history screen shows the employee chip only when
the current business allows viewing employees (`CurrentBusiness.canViewEmployees`) and has more than one employee.

```mermaid
flowchart TD
    Start([invoke]) --> G[(GetEmployees.flow<br/>employees of the dashboard business from Room)]
    G --> Map[map each Employee to EmployeeSnapshot<br/>id, userId, fullName]
    Map --> R([emit List EmployeeSnapshot])
```

Composes [Get employees](../employees/get-employees.md).
