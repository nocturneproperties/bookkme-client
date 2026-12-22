[← Operations](../README.md)

# Finish demo upgrade

`FinishDemoUpgrade(code)` → passkey creation, then `POST /api/auth/demo/upgrade`
· called from `VerifyEmailViewModel` in demo mode

The second step of keeping a demo account, after [Start demo upgrade](start-demo-upgrade.md). It creates the passkey
(`SignUpPasskey`, shared with [Finish sign-up](finish-sign-up.md)), sends it with the emailed code and gets tokens of a
regular account. The caller is identified the way the first step describes.

A wrong code keeps the challenge and the passkey, so the next code needs no new passkey prompt. Every other refusal
drops both, and the code has to be sent again. A taken email also leaves `SignUpRejection.EMAIL_TAKEN` in the session
for the form.

The new tokens are saved first, which also removes `demo_ended`. [Forget demo](../business/forget-demo.md) then
clears the demo from the cached business, so the offer to keep the account disappears even when nothing can be fetched
afterwards. `NotADemoAccount` clears both the way the first step does.
The request and everything after it run in `NonCancellable`: once the server has the request it may keep the account, and
leaving the screen before the answer would lose the only tokens that still work. The form is shown above the root
([Observe demo](observe-demo.md)), so it can still confirm the upgrade after the root behind it changed. From then on the
account is kept, so nothing after it can fail the use case: [Await demo end](../business/await-demo-end.md) gives up on its own, and a failed
`rawFetch()` is ignored because the data is already on the device and later refreshes bring the new name and email.
`authorized` was set when the demo started and stays set.

```mermaid
flowchart TD
    Start([invoke code]) --> S{SignUpSession with a challenge?}
    S -- no --> E0([throw Error.UpgradeNotStarted])
    S -- yes --> Has{attestation kept from an earlier code?}
    Has -- yes --> Req
    Has -- no --> Pass[PassKeyManager.create]
    Pass -- UserCancelled --> E1([throw core Error.Ignore])
    Pass -- other failure --> E2([throw Error.PasskeyCreationFailed])
    Pass -- created --> Keep[SignUpSessionDataSource.save attestation]
    Keep --> Req[DemoUpgradeCaller → DemoUpgradeDataSource.finishUpgrade<br/>POST /api/auth/demo/upgrade<br/>access token, or refresh token in the body once the demo ended]
    Req -- business error --> C{errorCode}
    C -- 910001 --> E3([throw EmailVerificationError.CodeInvalid<br/>challenge and passkey kept])
    C -- 910002 / 910003 --> D[session: drop challenge and attestation]
    C -- 1 EMAIL_EXIST --> D
    C -- 4 VERIFICATION_FAILED --> D
    C -- 6 CHALLENGE_WINDOW_EXPIRED --> D
    C -- 27 DEMO_EXPIRED, HTTP 401 --> D
    C -- 29 NOT_A_DEMO_ACCOUNT --> Forget[ForgetDemo<br/>clearDemoEnded]
    Forget --> D
    D --> E4([throw CodeExpired / AttemptsExceeded / EmailAlreadyExist /<br/>PasskeyVerificationFailed / ChallengeWindowExpired / DemoOver / NotADemoAccount])
    C -- other --> EX([rethrow])
    Req -- other failure --> EX
    Req -- tokens --> Save[authorization_prefs in one edit:<br/>access_token, refresh_token, demo_ended removed]
    Save --> Kept[ForgetDemo]
    Kept --> Clear[SignUpSessionDataSource.clear]
    Clear --> Inv[invalidateClientTokens]
    Inv --> Wait[AwaitDemoEnd<br/>at most 10 s, never fails]
    Wait --> Fetch[InitialAppDataFetch.rawFetch, failure ignored]
    Fetch --> R([Unit])
```
