[← Operations](../README.md)

# Get signup legal documents

`GetSignUpLegalDocuments.invoke()` reads only the persisted signup document pair through
`SignUpLegalDocumentsDataSource.getDocuments()`. It decodes the `documents` JSON value in
`signup_legal_documents_prefs`; it never fetches from the network. An absent snapshot throws
`GetSignUpLegalDocuments.Error.NotCached`.
The snapshot survives both app restarts and logout. It contains public document metadata, not user consent,
and its datasource is intentionally not registered as a `LogOutAction`.

`GetSignUpLegalDocuments.refresh()` calls settings `GetLegalDocumentVersions()` →
`LegalDocumentsDataSource.getVersions()` → `GET /api/user/legal` using the existing public endpoint.
The authorization-owned wrapper maps document identifiers, version strings and links into
`SignUpLegalDocuments`, requiring both privacy policy and terms of service. Missing records, including an
empty response, throw `Error.MissingDocument` with the missing identifier; privacy policy is checked first.
The data processing agreement is optional: it is kept when published and `null` otherwise. The mobile apps'
`BUSINESS` audience returns it, the client web app's `CLIENT` audience never does, so only business
sign-up shows it. Only a complete pair is saved, together with the agreement when there is one; a snapshot
saved before the agreement existed reads back without it. Remote or validation failures leave the previous snapshot unchanged.

`InitialAppDataFetch.timestampProtectedFetch()` preloads with `refresh()` before fetching the user profile.
Signup uses `invoke()` when it opens, on retry, and after legal-acceptance rejection. These are cache reads;
none refresh the remote documents. The Try the demo screen also opens with `invoke()`, but `NotCached`, its retry and its
reload after a rejection call `refresh()` (see [Start demo](start-demo.md)). Cache reads use the `load_legal_documents` launch key with
`LaunchBehaviour.DropLatest` to drop duplicates.

```mermaid
flowchart TD
    Invoke([invoke]) --> Cache[SignUpLegalDocumentsDataSource.getDocuments<br/>signup_legal_documents_prefs.documents]
    Cache --> Present{Snapshot exists?}
    Present -- no --> NotCached([throw Error.NotCached])
    Present -- yes --> Cached([return persisted SignUpLegalDocuments])
    Refresh([refresh]) --> Versions[GetLegalDocumentVersions.invoke]
    Versions --> Read[LegalDocumentsDataSource.getVersions<br/>GET /api/user/legal]
    Read -- failure --> Error([propagate failure])
    Read -- published records or empty list --> Map[Map identifiers, versions and URLs]
    Map --> Privacy{Privacy policy present?}
    Privacy -- no --> MissingPrivacy([throw Error.MissingDocument<br/>PRIVACY_POLICY])
    Privacy -- yes --> Terms{Terms of service present?}
    Terms -- no --> MissingTerms([throw Error.MissingDocument<br/>TERMS_OF_SERVICE])
    Terms -- yes --> Agreement[Data processing agreement if published, else null]
    Agreement --> Save[SignUpLegalDocumentsDataSource.saveDocuments<br/>replace persisted JSON snapshot]
    Save --> Result([return SignUpLegalDocuments])
```

Signup renders one unchecked checkbox for both required documents, with each document name as an inline
hyperlink in its label. Its label keeps the two meanings apart: the user accepts the Terms of Service and
confirms having read the Privacy Policy (receipt of information, not consent to processing). Checking it
submits both displayed versions to the acceptance API. Once documents load, confirm
is enabled until form validation reports an invalid field. Confirm validates consent alongside first name,
last name and email. Missing consent sets `legalAcceptance.validationState = ERROR`, `isValid = false`,
and a localized supporting message; account creation does not run. The checkbox remains enabled so the user
can correct it, and changing it clears its error like editing a text field. Consent errors do not show retry.
Opening either link does not imply acceptance. A failed load sets
`legalAcceptance.validationState = ERROR` and its `supportingTextRes`,
displays supporting text beneath the checkbox with retry, and keeps signup blocked. Starting a
retry starts `reloadLegalDocuments.isLoading` and disables submission while preserving the document pair,
consent and validation fields. Both platforms show only the loading indicator in place of the checkbox and
retry action while the request is in progress. A successful response replaces the document pair, unchecks
consent and clears the previous validation error. A failed response preserves the existing documents and
keeps submission disabled. `reloadLegalDocuments.isVisible` is true only after a document-loading failure;
it controls retry visibility and prevents submission until loading succeeds.
`SignUpState.legalDocuments` is a nullable `SignUpLegalDocumentsState` with named `privacyPolicy` and
`termsOfService` link states and a nullable `dataProcessingAgreement`, assigned together after a successful
load; `links` lists the present ones for the screens. When the agreement is published, the checkbox label
and its consent error also name the Data Processing Agreement as an inline link, and checking it submits
its version too (`AcceptedLegalDocuments.dataProcessingAgreement`, wire field 3). It does not use `ListState`.

On `FinishSignUp.Error.LegalDocumentVersionUnknown` (100003) or `LegalDocumentsNotAccepted` (100004), signup
explains that the documents changed and rereads the cached requirements. Previous documents and consent remain in
state while the loading indicator is shown; consent is unchecked when the replacement documents arrive.
The caller must explicitly accept the reloaded documents and submit again; registration is never retried
automatically. The checkbox remains enabled during loading, errors and submission. Its callback is installed
once in `setup()` and updates consent. The callback does not capture document versions; submission reads the
current document pair from screen state.
Document records live in screen state; no private document collection,
revision counter or error flag is stored. User-entered profile fields are preserved, and registration takes
an immutable snapshot of both profile and accepted versions before the passkey flow begins.
