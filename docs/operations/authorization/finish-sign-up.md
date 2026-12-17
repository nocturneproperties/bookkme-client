[← Operations](../README.md)

# Finish sign-up (passkey, code and account creation)

`FinishSignUp(code)` → `POST /api/auth/sign_up` · called from the verify-email flow after
[Start sign-up](start-sign-up.md)

Reads the session saved by `StartSignUp`; without one, or once its challenge was dropped, it throws
`SignUpNotStarted` before any passkey prompt. On the first call for a challenge the platform
`PassKeyManager` creates the passkey and the attestation is stored in the session, so every later call
(for example after a wrong code) reuses it and needs **no second passkey prompt**. The backend checks the
code **before** the passkey and does not spend the challenge on a wrong code, which is what makes the
reuse safe. Starting sign-up again replaces the session, so a new challenge gets a new passkey.

Every mapped failure except a wrong code drops the challenge and the attestation but **keeps the user
data**, so [Resend sign-up code](resend-sign-up-code.md) can restart without the form: expired code, too
many wrong codes, expired challenge window, passkey verification failure and account creation failure.
Failures only the form can fix also store a `SignUpRejection`, which the form reads through
[Observe sign-up rejection](observe-sign-up-rejection.md): taken email (`EMAIL_TAKEN`), invalid format
(`EMAIL_INVALID`) and both legal rejections (`LEGAL_DOCUMENTS_CHANGED`). Unmapped errors (connection,
5xx) keep the session so the same code can be retried. A cancelled passkey prompt keeps the session
without an attestation.

A passkey created for a challenge that later expires stays on the device. `signalAccountDeleted` takes a
sign-in assertion, not a registration attestation, and the account never existed, so there is no cleanup
signal available. Known limitation.

`Accepted legal documents` are the versions captured at start. The backend requires the versions in effect
for all published documents (`GET /api/user/legal`); legal rejections reload the requirements and require
renewed consent before another user-triggered attempt. No registration is retried automatically.

After the tokens are saved, the Ktor bearer cache is invalidated so the next request loads the new
tokens. Then `rawFetch()` runs. `authorized = true` is written **last**. That flag is what
`BootstrapViewModel` observes to navigate into the app, so the main screen opens with the profile and
business list already cached.

```mermaid
flowchart TD
    Start([invoke code]) --> Get[SignUpSessionDataSource.get]
    Get -- none or challenge dropped --> E0([throw Error.SignUpNotStarted])
    Get -- session with challenge --> Att{attestation cached?}
    Att -- no --> PK[PassKeyManager.create challenge]
    PK -- UserCancelled --> Ign([throw Error.Ignore])
    PK -- other failure --> E3([throw Error.AccountCreationFailed])
    PK -- payload --> Keep[SignUpSessionDataSource.save<br/>session with attestation]
    Att -- yes --> Dev
    Keep --> Dev[DeviceDataSource.getOrCreateDeviceUUID<br/>+ DeviceFacade.getDeviceName]
    Dev --> Fin[RegistrationDataSource.finishRegistration<br/>POST /api/auth/sign_up<br/>with verificationId, emailCode, acceptedDocuments,<br/>userInfo name as one full-name field,<br/>cookieSession true on the web]
    Fin -- business error --> FinC{errorCode}
    FinC -- 910001 EMAIL_CODE_INVALID --> E5([throw EmailVerificationError.CodeInvalid<br/>session kept])
    FinC -- 910002 EMAIL_CODE_EXPIRED --> E6([throw EmailVerificationError.CodeExpired])
    FinC -- 910003 EMAIL_CODE_ATTEMPTS_EXCEEDED --> E7([throw EmailVerificationError.AttemptsExceeded])
    FinC -- 3 USER_ALREADY_EXIST --> E1([throw Error.EmailAlreadyExist])
    FinC -- 2 INVALID_EMAIL_FORMAT --> E2([throw Error.InvalidEmailFormat])
    FinC -- 4 VERIFICATION_FAILED --> E4([throw Error.PasskeyVerificationFailed])
    FinC -- 5 ACCOUNT_CREATION_FAILED --> E3
    FinC -- 6 CHALLENGE_WINDOW_EXPIRED --> E8([throw Error.ChallengeWindowExpired])
    FinC -- 100003 LEGAL_DOCUMENT_VERSION_UNKNOWN --> E9([throw Error.LegalDocumentVersionUnknown])
    FinC -- 100004 LEGAL_DOCUMENTS_NOT_ACCEPTED --> E10([throw Error.LegalDocumentsNotAccepted])
    FinC -- other --> EX([rethrow, session kept])
    E6 --> Drop[SignUpSessionDataSource.save<br/>challenge = null, attestation = null<br/>user data kept]
    E7 --> Drop
    E4 --> Drop
    E3 --> Drop
    E8 --> Drop
    E1 --> RejE[SignUpSessionDataSource.save<br/>challenge dropped, rejection = EMAIL_TAKEN]
    E2 --> RejI[SignUpSessionDataSource.save<br/>challenge dropped, rejection = EMAIL_INVALID]
    E9 --> RejL[SignUpSessionDataSource.save<br/>challenge dropped, rejection = LEGAL_DOCUMENTS_CHANGED]
    E10 --> RejL
    Fin -- tokens --> Clr[SignUpSessionDataSource.clear]
    Clr --> Save[authorization_prefs: access_token, refresh_token<br/>web: refresh token in the cookie, null here]
    Save --> Inv[invalidateClientTokens<br/>BearerAuthProvider.clearToken]
    Inv --> Fetch[InitialAppDataFetch.rawFetch]
    Fetch --> Auth[authorization_prefs: authorized := true]
    Auth --> R([Unit])
```

Composes [Initial app data fetch](initial-app-data-fetch.md). A failure inside `rawFetch()` (for example
`GET /api/user/me`, or in the client web app the database key request of `UnlockClientDatabase`) propagates **after** the tokens are saved but **before** `authorized = true` is written.
The account exists and the tokens are stored, yet the app stays on the login screen.
