[← Operations](../README.md)

# Start account recovery

`StartAccountRecovery(email)` → `POST /api/auth/recovery/start`
· called from `RestoreAccessViewModel` and from `RestoreAccessCodeViewModel` ("Send a new code")

The first step of getting back into an account without a working passkey. Support checks who is asking and opens
recovery for the account on the server; only then does the server email a 6-digit code. The answer is the same for an
unknown address, a closed account and an open one, so the app never learns which it was and never says that an email
was sent.

The result carries the address for sending a new code and the masked address (`j***@example.com`) the code screen shows.

The verification is kept in the in-memory `AccountRecoverySession`, never on disk. A new code replaces the session,
with the challenge and the passkey of the earlier code; a refused request leaves the earlier session as it was.
[Finish account recovery](finish-account-recovery.md) is the second step.

```mermaid
flowchart TD
    Start([invoke email]) --> Trim[trim email]
    Trim --> Req[AccountRecoveryDataSource.startRecovery<br/>POST /api/auth/recovery/start, no authorization, no retry]
    Req -- business error --> C{errorCode}
    C -- 2 INVALID_EMAIL_FORMAT --> E1([throw Error.InvalidEmailFormat])
    C -- 17 EMAIL_DOMAIN_UNSUPPORTED --> E2([throw Error.EmailDomainUnsupported])
    C -- 910004, HTTP 429 --> E3([throw EmailVerificationError.ResendTooSoon])
    C -- other --> EX([rethrow])
    Req -- other failure --> EX
    Req -- verification --> Save[AccountRecoverySessionDataSource.save<br/>verification, no challenge, no attestation]
    Save --> R([PendingRecovery: email, maskedEmail, verification])
```
