[← Operations](../README.md)

# Get legal document versions

`GetLegalDocumentVersions.invoke()` reads the current backend records without persisting them.
There is no local cache or background observer. Empty results are returned unchanged.

The result is limited to the documents of the app's `LegalDocumentAudience`, bound in the settings domain
module: `BUSINESS` (Android and iOS, `settingsDomainModule()`) keeps the privacy policy, the terms of service
and the data processing agreement (`DATA_PROCESSING_AGREEMENT`, ordinal 2); `CLIENT` (the client web app,
`clientSettingsDomainModule()`) drops the data processing agreement, which only people who run a business
accept.
Errors propagate through the standard datasource exception mapping; this operation adds no domain errors.

```mermaid
flowchart TD
    Start([invoke]) --> Fetch["LegalDocumentsDataSource.getVersions<br/>GET /api/user/legal"]
    Fetch --> Map[Map remote records to domain records]
    Map --> Audience[Keep documents LegalDocumentAudience shows<br/>CLIENT drops DATA_PROCESSING_AGREEMENT]
    Audience --> Result([Return list])
    Fetch -- failure --> Error([Propagate mapped error])
```
