[← Operations](../README.md)

# Accept legal documents

`AcceptLegalDocuments.invoke()` → `POST /api/user/me/legal`. No local cache is read or written.

```mermaid
flowchart TD
    Start([invoke]) --> Net["LegalDocumentsDataSource.accept<br/>POST /api/user/me/legal"]
    Net -- 204 --> R([Unit])
    Net -- 100003 LEGAL_DOCUMENT_VERSION_UNKNOWN --> Error([throw Error.UnknownVersion])
    Net -- other failure --> Other([propagate])
```

The caller supplies the exact accepted versions. Null means leave the existing acceptance unchanged;
the operation does not fetch new versions or infer consent. Repeating the same acceptance is idempotent
on the backend. Use `GetLegalDocumentStatuses` to read the fresh status when needed.

The Android and iOS Settings Legal section invokes this operation only after an explicit acceptance tap,
sending the pending versions bound to the current document rows, the data processing agreement
(`dataProcessingAgreement`, wire field 3) included. A short note beside the “Confirm” action
explains that confirming accepts the Terms of Use (and the Data Processing Agreement while it is pending)
and records that the user has read the Privacy Policy, which is not consent to processing; opening a document does not record acceptance. Accepted documents are omitted. Success plays a
success haptic and reloads status through `GetLegalDocumentStatuses`. Unknown-version rejection explains
the change and reloads for review without submitting again automatically. Keyed launches deduplicate
concurrent submissions. Visibility and enabled state determine when acceptance can be tapped; the callback
uses the displayed versions without redundant ViewModel guards or a second copy of the status snapshot.
The shared button loading helpers manage submission state. Cached pending documents remain available
when a status refresh fails.

Creating a business requires the data processing agreement: [Create business](../business/create-business.md)
opens this screen from its `LegalDocumentsNotAccepted` dialog.
