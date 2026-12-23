[← Operations](../README.md)

# Start demo upgrade

`StartDemoUpgrade(name, email)` → `POST /api/auth/demo/upgrade/challenge`
· called from `KeepDemoViewModel` ("Continue") and from `VerifyEmailViewModel` in demo mode ("Send a new code")

The first step of keeping a demo account ([Start demo](start-demo.md)): the server emails a 6-digit code to the
address and returns the options for a passkey. The legal documents were accepted when the demo started, so they are not
asked for again. Sending the code again is the same call with the same name and email.

The server identifies the caller in one of two ways, and `DemoUpgradeCaller` (shared with
[Finish demo upgrade](finish-demo-upgrade.md)) picks it:

- while the demo runs, by the access token, so the request goes through the signed-in client and carries no refresh
  token;
- once `authorization_prefs.demo_ended` is set (by [Refresh token](refresh-token.md)), by the stored refresh token in
  the body, through the client without authorization, and never retried. This works for 7 days after the demo's end.

When the demo ends during the first kind of request, the 401 leads to a token refresh that sets `demo_ended`, and the
request is sent once more with the refresh token.

Once the server has erased the demo, its refresh token is unknown and the answer is a plain 401
`INVALID_CREDENTIALS`. For an ended demo `DemoUpgradeCaller` reports that as `DEMO_EXPIRED`, so the user is told the
demo is over. `NotADemoAccount` means the account was already kept (for example on another try whose answer was
lost), so [Forget demo](../business/forget-demo.md) clears the demo from the cached business and `demo_ended` is
removed: the app stops offering to keep it.

The challenge is kept in the in-memory `SignUpSession`, the same one sign-up uses
([Start sign-up](start-sign-up.md)): an account is either signing up or being kept, never both.

```mermaid
flowchart TD
    Start([invoke name, email]) --> Trim[trim name and email]
    Trim --> Ended{authorization_prefs.demo_ended?}
    Ended -- no --> Auth[DemoUpgradeDataSource.startUpgrade refreshToken = null<br/>POST /api/auth/demo/upgrade/challenge, access token]
    Ended -- yes --> NoAuth[DemoUpgradeDataSource.startUpgrade refreshToken = stored<br/>POST /api/auth/demo/upgrade/challenge, no authorization, no retry]
    Auth -- 401 and demo_ended is set now --> NoAuth
    Auth -- 401 otherwise --> EX([rethrow Error.Unauthorized])
    NoAuth -- 401 INVALID_CREDENTIALS 8, the demo is erased --> E4
    Auth & NoAuth -- business error --> C{errorCode}
    C -- 1 EMAIL_EXIST --> E1([throw Error.EmailAlreadyExist])
    C -- 2 INVALID_EMAIL_FORMAT --> E2([throw Error.InvalidEmailFormat])
    C -- 17 EMAIL_DOMAIN_UNSUPPORTED --> E3([throw Error.EmailDomainUnsupported])
    C -- 27 DEMO_EXPIRED, HTTP 401 --> E4([throw Error.DemoOver])
    C -- 29 NOT_A_DEMO_ACCOUNT --> Forget[ForgetDemo<br/>clearDemoEnded: demo_ended removed]
    Forget --> E5([throw Error.NotADemoAccount])
    C -- 910004, HTTP 429 --> E6([throw EmailVerificationError.ResendTooSoon])
    C -- 910005 --> E7([throw EmailVerificationError.Undeliverable])
    C -- other --> E8([rethrow])
    Auth & NoAuth -- challenge --> Save[SignUpSessionDataSource.save<br/>name, email, challenge, no attestation]
    Save --> R([PendingDemoUpgrade: name, email, expiresAt, resendAvailableAt])
```
