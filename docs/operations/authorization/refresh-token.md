[← Operations](../README.md)

# Refresh token

`RefreshToken()` → `GetTokenInfo`, then `POST /api/auth/refresh` (unauthenticated client,
`Authorization: Bearer <refresh>`, or no header when the stored refresh token is `null`)
· called only from the Ktor `bearer { refreshTokens { … } }` block in `shared/common/.../di/NetworkDI.kt`, which
turns its result into `BearerTokens`

A passkey sign-in or sign-up in the client web app outside Telegram asks for a cookie session (`cookieSession`, see
[Sign in](sign-in.md)), so its refresh token lives only in the `HttpOnly` `__Secure-refresh_token` cookie that
script cannot read, and no refresh token is stored (`GetTokenInfo` returns the access token with a `null` refresh
token). Its refresh then sends no `Authorization` header: the browser sends the cookie, which only reaches
`/api/auth/refresh` on the web app's own origin (the web build calls the API at `CLIENT_APP_URL/api`), and the answer
carries no refresh token either, since the rotated one goes back into the cookie.

The request and the token save run inside `BackgroundWork.finishEvenInBackground("bookkme-token-refresh")`
(`library/device`). On iOS that is a `UIApplication` background task, so when the app goes to the background
mid-refresh, iOS lets it read the answer and save the rotated tokens instead of suspending it; otherwise the app would
come back holding the rotated-out token, and the server would sign the device out for reusing it. Android and the web
run the block as is. The new access and refresh token are saved in one DataStore edit, so a crash cannot leave a new
access token next to the old refresh token.

It reads the stored tokens, the ones the failed request used, and then runs under
`ExclusiveWork.runExclusively("bookkme-token-refresh")` (`library/device`, a `single`), with Ktor's
`nonCancellableRefresh` on, so leaving a screen cannot cancel a refresh after the server has rotated the token. The
apps bind `ProcessExclusiveWork`, a `Mutex` per name. The web binds `WebExclusiveWork`, which also holds the Web Lock of
that name (`navigator.locks`): the browser shares the cookie between tabs, and two tabs refreshing with the same cookie
at once would look like a reused token and sign the device out. Where the browser has no Web Locks, the `Mutex` alone
guards the tab. Holding the lock, it reads the tokens again: if another request (or tab) refreshed them while this one
waited, it returns those instead of refreshing again, and if the session was cleared meanwhile (log out), it returns
`null` without a request.

The backend rotates the refresh token on every refresh and signs the device out when a rotated-out token comes back,
so the refresh request is never retried (`retry { noRetry() }`): a retry after a lost response would present the old
token. Only a rejected token (`Error.Unauthorized`, 401 `INVALID_CREDENTIALS`) or an ended demo returns `null`. Ktor
then passes the 401 on, the error maps to `Error.Unauthorized`, screens post `PresentationNotification.Unauthorized`,
and that leads to [Log out](log-out.md). Any other failure (5xx, no connection) is rethrown, so the original request
fails with that error and the stored tokens stay for the next try.

A 401 `DEMO_EXPIRED` (27) means the 14 days of a [demo account](start-demo.md) are over. `reportingDemoExpiry` in the
data module reads the code from the 401's body and reports it as `Error.BusinessError` instead of `Error.Unauthorized`,
and the use case then sets `authorization_prefs.demo_ended`. The tokens stay: for 7 more days the refresh token is
what [Start demo upgrade](start-demo-upgrade.md) and [Finish demo upgrade](finish-demo-upgrade.md) keep the account
with. Saving new tokens removes `demo_ended` in the same edit. The request still
fails with `Error.Unauthorized`, but [End session](end-session.md) then keeps the data and
[Observe demo](observe-demo.md) brings the "demo ended" screen instead of a log out.

```mermaid
flowchart TD
    K([Ktor gets 401, NonCancellable]) --> Cur[GetTokenInfo]
    Cur -- null --> N([return null])
    Cur -- rejected tokens --> Lock[[ExclusiveWork bookkme-token-refresh<br/>Mutex; web: also the Web Lock]]
    Lock --> Again[GetTokenInfo]
    Again -- null --> N2([return null, session ended meanwhile])
    Again -- changed --> Reuse([return the stored tokens])
    Again -- unchanged --> Bg[[BackgroundWork: iOS background task]]
    Bg --> Net[AuthorizationDataSource.refreshToken<br/>POST /api/auth/refresh, no retry<br/>Bearer refresh token, or the browser's cookie when null]
    Net -- 2xx --> Save[authorization_prefs: access_token + refresh_token in one edit<br/>refresh_token null for a cookie session]
    Save --> Ok([return the new tokens])
    Net -- "401 DEMO_EXPIRED 27" --> Ended[authorization_prefs: demo_ended := true<br/>tokens kept]
    Ended --> Rejected
    Net -- 401 Error.Unauthorized --> Rejected([return null → request fails with 401 → log out])
    Net -- other error --> Fail([rethrow → request fails with that error, tokens kept])
```
