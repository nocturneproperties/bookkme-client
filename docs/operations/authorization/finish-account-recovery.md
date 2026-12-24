[← Operations](../README.md)

# Finish account recovery

`FinishAccountRecovery(code)` → `POST /api/auth/recovery/challenge`, passkey creation, then
`POST /api/auth/recovery/finish`
· called from `RestoreAccessCodeViewModel`

The second step, after [Start account recovery](start-account-recovery.md). The emailed code is exchanged for a
passkey challenge, the device creates the passkey, and the server adds it to the account, closes recovery and returns
tokens. The earlier passkeys stay and the other devices stay signed in.

The code works once, so the challenge is kept in the session as soon as it arrives, and so is the created passkey.
After a cancelled prompt or a lost connection the same call goes on from there, without a new code or a second
passkey. No request is retried automatically.

When a passkey that was already sent is refused with `CHALLENGE_WINDOW_EXPIRED`, the earlier request may have
succeeded and only its answer was lost. That is `RecoveryUnconfirmed`, and the screen suggests signing in with the new
passkey first.

The finish request and saving its tokens run in `NonCancellable`: once the server has the request, recovery may be
closed and can't be finished again. `authorized` is written last, as in [Sign in](sign-in.md). When the first fetch fails the account is
already restored, so `SignInFailed` sends the person to sign in with the new passkey.

```mermaid
flowchart TD
    Start([invoke code]) --> S{AccountRecoverySession?}
    S -- no --> E0([throw Error.RecoveryNotStarted])
    S -- yes --> HasCh{challenge kept?}
    HasCh -- yes --> HasAt
    HasCh -- no --> Ch[AccountRecoveryDataSource.getPasskeyChallenge<br/>POST /api/auth/recovery/challenge, no authorization, no retry]
    Ch -- business error --> C1{errorCode}
    C1 -- 910001 / 910002 / 910003 --> E1([throw CodeInvalid / CodeExpired / AttemptsExceeded<br/>session kept])
    C1 -- 31 ACCOUNT_RECOVERY_CLOSED --> D
    C1 -- other --> EX([rethrow, session kept])
    Ch -- other failure --> EX
    Ch -- challenge --> SaveCh[session: save challenge]
    SaveCh --> HasAt{attestation kept?}
    HasAt -- yes --> Req
    HasAt -- no --> Pass[PassKeyManager.create]
    Pass -- UserCancelled --> E2([throw core Error.Ignore])
    Pass -- other failure --> E3([throw Error.PasskeyCreationFailed])
    Pass -- created --> SaveAt[session: save attestation]
    SaveAt --> Req[AccountRecoveryDataSource.finishRecovery<br/>POST /api/auth/recovery/finish, no authorization, no retry]
    Req -- business error --> C2{errorCode}
    C2 -- 4 VERIFICATION_FAILED --> D
    C2 -- 6 CHALLENGE_WINDOW_EXPIRED --> D
    C2 -- 31 ACCOUNT_RECOVERY_CLOSED --> D
    C2 -- other --> EX
    Req -- other failure --> EX
    D[AccountRecoverySessionDataSource.clear] --> E4([throw PasskeyVerificationFailed / ChallengeWindowExpired /<br/>RecoveryUnconfirmed / RecoveryClosed])
    Req -- tokens --> Clear[AccountRecoverySessionDataSource.clear]
    Clear --> Save[authorization_prefs: access_token, refresh_token]
    Save --> Inv[invalidateClientTokens]
    Inv --> Fetch[InitialAppDataFetch.rawFetch]
    Fetch -- failure --> E5([throw Error.SignInFailed])
    Fetch --> Auth[authorization_prefs: authorized := true]
    Auth --> R([Unit])
```
