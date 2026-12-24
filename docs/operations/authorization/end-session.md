[← Operations](../README.md)

# End session

`EndSession()` → [Log out](log-out.md), or marks the demo as ended
· called from `BootstrapViewModel.logOut()`, which the platform notification handlers invoke when any screen posts
`PresentationNotification.Unauthorized`

A demo account that is over can still be kept for 7 days, and only with the refresh token stored on this device. So
when its session ends, the tokens and the data stay and `demo_ended` is set; `BootstrapViewModel` observes it through
[Observe demo](observe-demo.md) and shows the "demo ended" screen, where the user keeps the account or logs out.
Everyone else is logged out.

The demo counts as over when the server said so (`hasEnded`) or when its 14 days have passed on this device's clock.
The clock covers a phone opened only after the server erased the demo: its refresh is then refused with a plain 401
that does not mention the demo. A demo that is still running is logged out like any other account. Log out in Settings
does not come here: [Log out account](../settings/log-out-account.md) always logs out, also when the demo is over.

```mermaid
flowchart TD
    Start([invoke]) --> Demo[ObserveDemo.first]
    Demo -- null --> Out[LogOut]
    Demo -- Demo --> Over{hasEnded, or now at or after endsAt?}
    Over -- no --> Out
    Over -- yes --> Mark[saveDemoEnded<br/>authorization_prefs: demo_ended := true]
    Out --> R([Unit])
    Mark --> R
```
