[← Operations](../README.md)

# Log out account

`LogOutAccount()` → cross-feature wrapper around [Log out](../authorization/log-out.md)
· called from `SettingsDashboardViewModel` and, for a demo, `DeleteAccountViewModel`, after the user confirmed

A log-out the user asked for always logs out. It does not go through [End session](../authorization/end-session.md),
which keeps the tokens and the data of a demo that is over so the account can still be kept.

```mermaid
flowchart TD
    Start([invoke]) --> L[LogOut]
    L --> R([Unit])
```
