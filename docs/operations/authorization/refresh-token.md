[← Operations](../README.md)

# Refresh token

`RefreshToken(refreshToken)` → `POST /api/auth/refresh` (unauthenticated client, `Authorization: Bearer <refresh>`)
· called only from the Ktor `bearer { refreshTokens { … } }` block in `shared/common/.../di/NetworkDI.kt`

The request and the token save run inside `BackgroundWork.finishEvenInBackground("bookkme-token-refresh")`
(`library/device`). On iOS that is a `UIApplication` background task, so when the app goes to the background
mid-refresh, iOS lets it read the answer and save the rotated tokens instead of suspending it; otherwise the app would
come back holding the rotated-out token, and the server would sign the device out for reusing it. Android and the web
run the block as is. The new access and refresh token are saved in one DataStore edit, so a crash cannot leave a new
access token next to the old refresh token.

The caller runs it under a `Mutex`, with Ktor's `nonCancellableRefresh` on, so leaving a screen cannot cancel a
refresh after the server has rotated the token. After taking the lock it re-reads the tokens, and if another request
has already refreshed them while this one waited, it reuses those tokens instead of refreshing again.

The backend rotates the refresh token on every refresh and signs the device out when a rotated-out token comes back,
so the refresh request is never retried (`retry { noRetry() }`): a retry after a lost response would present the old
token. Only a rejected token (`Error.Unauthorized`, 401 `INVALID_CREDENTIALS` or `DEMO_EXPIRED`) returns `null`. Ktor
then passes the 401 on, the error maps to `Error.Unauthorized`, screens post `PresentationNotification.Unauthorized`,
and that leads to [Log out](log-out.md). Any other failure (5xx, no connection) is rethrown, so the original request
fails with that error and the stored tokens stay for the next try.

```mermaid
flowchart TD
    K([Ktor gets 401]) --> Cur[GetTokenInfo]
    Cur -- null --> N([return null])
    Cur -- current --> Lock[[refreshMutex.withLock, NonCancellable]]
    Lock --> Again[GetTokenInfo]
    Again -- changed and not null --> Reuse([return tokensAfterLock])
    Again -- unchanged --> UC[RefreshToken current.refreshToken]
    UC --> Bg[[BackgroundWork: iOS background task]]
    Bg --> Net[AuthorizationDataSource.refreshToken<br/>POST /api/auth/refresh, no retry]
    Net -- 2xx --> Save[authorization_prefs: access_token + refresh_token in one edit]
    Save --> Ok([return BearerTokens])
    Net -- 401 Error.Unauthorized --> Rejected([return null → request fails with 401 → log out])
    Net -- other error --> Fail([rethrow → request fails with that error, tokens kept])
```
