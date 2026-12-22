[← Operations](../README.md)

# Log out

`LogOut()` → signs the device out on the server (`AuthorizationDataSource.signOutDevice`, `DELETE /api/auth/session`),
then calls `doOnLogOut()` on every Koin-bound `LogOutAction`
· called from [End session](end-session.md), which `BootstrapViewModel.logOut()` runs when any screen posts
`PresentationNotification.Unauthorized` (an HTTP 401 that survived a token refresh), from
[Log out account](../settings/log-out-account.md) (Settings → Log out), and directly from `DemoEndedViewModel` ("Log out", "Go to sign-in") and, when a demo can no longer be kept, from
`KeepDemoViewModel` and `VerifyEmailViewModel` ("Go to sign-in")

A demo account has no email or passkey, so logging out loses it. Its log-out action therefore warns first and offers
to keep the account ([Start demo upgrade](start-demo-upgrade.md)); a demo whose 14 days are over is not logged out by
a 401 at all, see [End session](end-session.md).

`LogOut` is one shared instance (`single`) and runs under a `Mutex`, so when several requests fail with 401 at once
and each posts `Unauthorized`, only the first log-out reaches the server. The sign-out request is sent only while an
access token is stored, so a later log-out (the session already cleared) only clears local data. It checks the access
token, not the refresh token, because a browser session outside Telegram keeps its refresh token in a cookie only
(see [Refresh token](refresh-token.md)); the server's answer also expires that cookie. The request goes
out while the tokens are still stored, so an expired access token is refreshed first and the server ends the
session, which stops pushes to the phone. Its failure (no connection, a refresh token the server already rejected)
is ignored and local data is cleared anyway.

Each action runs in its own `runCatching`, so one failure never blocks the rest. The actions run in Koin
registration order, which is not guaranteed. They run in `NonCancellable`: clearing the session moves the app to Login
and closes the screen that asked for the log-out, and the rest of the data still has to go. Clearing `authorization_prefs` flips `authorized` to false, and
`BootstrapViewModel` responds by navigating to Login.

```mermaid
flowchart TD
    Start([invoke]) --> Lock[[Mutex.withLock]]
    Lock --> Has{access token stored?}
    Has -- yes --> SignOut[signOutDevice<br/>DELETE /api/auth/session, error ignored<br/>204 also expires the refresh token cookie]
    Has -- no --> Loop
    SignOut --> Loop[NonCancellable:<br/>for each LogOutAction]
    Loop --> A1[CommonAuthorizationDataSource<br/>authorization_prefs.clear]
    Loop --> A2[CommonUserProfileDataSource<br/>user_profile.clear]
    Loop --> A3[CommonBusinessDataSource<br/>dashboard_business + business]
    Loop --> A4[CommonPluginDataSource<br/>plugin_prefs.clear]
    Loop --> A5[CommonClientsDataSource<br/>clients_prefs + client]
    Loop --> A6[ServiceDataSourceImpl / ServiceGroupDataSourceImpl<br/>prefs + service / service_group]
    Loop --> A7[EmployeeDataSourceImpl / EmployeeInvitationDataSourceImpl<br/>prefs + employee / employee_invitation]
    Loop --> A8[CommonAppointmentDataSource / CommonAppointmentRequestDataSource<br/>prefs + appointment / appointment_request]
    Loop --> A9[BiometryCore<br/>biometry_opt_in := null]
    Loop --> A10[CommonAppointmentSettingsDataSource<br/>appointment_settings]
    Loop --> A11[CommonNotificationSettingsDataSource<br/>notification_settings + notification_prefs sync marker]
    Loop --> A12[CommonDataExportDataSource<br/>personal_data_export.clear + FileProvider.deleteRecursively personal_data_exports]
    A1 & A2 & A3 & A4 & A5 & A6 & A7 & A8 & A9 & A10 & A11 & A12 --> R([Unit, errors swallowed per action])
```

Not cleared: the `notification_prefs` push token (only its sync marker is removed), the `device_prefs`, `settings_prefs` and `signup_legal_documents_prefs`
buckets. The public legal-document snapshot is intentionally retained for signup; user consent is not stored
in it. See
[preferences](../../database/preferences.md).
