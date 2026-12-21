[← Operations](../README.md)

# Get business logo

`GetBusinessLogo.flow(businessId)` → `Flow<ByteArray?>`, **local only**
· `GetBusinessLogo.refresh(businessId)`, **Room → network → Room**
· `BusinessDataFetchAction` (background, for the dashboard business)
· called from `BusinessSettingsViewModel`: `flow()` when the screen opens, `refresh()` whenever the observed business
changes

Reads the business's logo image. The screen renders only what `flow()` emits from the `business_logo` table, so a
logo downloaded once stays visible offline; without a row Business settings shows the initials of the name.
`refresh()` compares the version the business row carries (`business.logoVersion`, from `Business.logo` on every
business read) with the version the image was stored for. When they match it does nothing; when the business has no
logo it deletes the row; otherwise it downloads the image of that version and upserts it. The download needs no
sign-in and answers the image bytes (`image/png` or `image/jpeg`). A `404` with `BUSINESS_LOGO_NOT_FOUND` (the logo
was removed after the business was read) deletes the row. Any other failure keeps the stored image and is rethrown;
Business settings only logs it.

As a `BusinessDataFetchAction` it runs `refresh()` for the dashboard business in the background data fetch, after
the business list is refreshed, so the logo is stored before Business settings is first opened.

```mermaid
flowchart TD
    FStart([flow businessId]) --> Obs[BusinessLogoDataSource.observeLogoInDb<br/>BusinessLogoDao.observeImage businessId]
    Obs --> FR([emit image bytes or null])

    RStart([refresh businessId]) --> ReadBusiness[(BusinessDataSource.getBusinessById<br/>business.logoVersion)]
    ReadBusiness --> ReadStored[(BusinessLogoDataSource.getLogoVersionInDb<br/>BusinessLogoDao.getVersion)]
    ReadStored --> Same{logoVersion equals<br/>stored version?}
    Same -- yes --> RR([return])
    Same -- no --> HasLogo{logoVersion null?}
    HasLogo -- yes --> Delete[(BusinessLogoDataSource.deleteLogoInDb<br/>BusinessLogoDao.delete)]
    Delete --> RR
    HasLogo -- no --> Net[BusinessLogoDataSource.downloadLogo<br/>GET /api/business/businessId/logo?version=logoVersion]
    Net -- 200 image bytes --> Save[(BusinessLogoDataSource.saveLogoInDb<br/>BusinessLogoDao.upsert businessId, version, image)]
    Save --> RR
    Net -- business error --> Code{errorCode}
    Code -- 200069 BUSINESS_LOGO_NOT_FOUND --> Delete
    Code -- other --> EX([rethrow, stored image kept])
    Net -- network / other --> EX

    TStart([doOnBusinessDataFetch businessId]) --> RStart
```

Uploaded through [Update business](update-business.md). Table: [Business](../../database/business.md#business-logo).
