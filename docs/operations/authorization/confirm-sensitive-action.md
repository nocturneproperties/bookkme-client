[← Operations](../README.md)

# Confirm sensitive action

`ConfirmSensitiveAction(action, businessId, targetId)` returns `ActionConfirmation`: a single-use token, valid for two minutes,
and the verified passkey assertion JSON, which no caller uses since account deletion stopped signalling
credential removal (the deletion only starts a 7-day grace period). Both stay in
memory for the caller and are never cached. Callers bind it to the exact action, business and target they will submit.

```mermaid
flowchart TD
    Start([invoke action, businessId, targetId]) --> Ch[AuthorizationDataSource.getAuthorizationChallenge<br/>GET /api/auth/passkey/sign_in/challenge]
    Ch --> PK[PassKeyManager.authorize challenge]
    PK -- UserCancelled --> Ignore([throw shared Error.Ignore])
    PK -- other PassKeyManager.Error --> Failed([throw Error.VerificationFailed])
    PK -- assertion --> Net[AuthorizationDataSource.confirmAction<br/>POST /api/auth/passkey/confirm_action<br/>requestId, credentialJson, action, businessId, targetId]
    Net -- token --> R([return ActionConfirmation token and assertion])
    Net -- 6 CHALLENGE_WINDOW_EXPIRED --> Expired([throw Error.ChallengeExpired])
    Net -- 4 VERIFICATION_FAILED --> Failed
    Net -- 7 PASSKEY_OWNER_NOT_FOUND --> Missing([throw Error.PasskeyNotFound])
    Net -- 26 PASSKEY_UNKNOWN --> Sig{PasskeySignals.isEnabled}
    Sig -- yes --> Forget[PassKeyManager.signalUnknownPasskey assertion<br/>best effort: the device forgets the passkey]
    Sig -- no --> Missing
    Forget --> Missing
    Net -- 11 PASSKEY_NOT_OWNED --> Wrong([throw Error.PasskeyNotOwned])
    Net -- other failure --> Other([propagate])
```

Actions use the backend enum order: `DELETE_CLIENT`, `EXPORT_PERSONAL_DATA`, `EXPORT_BUSINESS_DATA`,
`DELETE_ACCOUNT`. Existing ordinals are unchanged; account deletion is appended.
Challenge/credential failures cannot reach the protected write. No automatic confirmation retry is made.
The unknown-passkey signal goes out only when `PasskeySignals.isEnabled`; see [Sign in](sign-in.md).

Account deletion confirms with a nil business UUID and the caller's user UUID as target. Every caller
consumes only the returned token. Unrelated errors propagate unchanged.
