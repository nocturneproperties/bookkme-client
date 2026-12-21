package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.flow.Flow
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.fetch.BusinessDataFetchAction
import me.bookk.feature.business.domain.api.business.GetBusinessLogo
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.datasource.BusinessErrorCodes
import me.bookk.feature.business.domain.datasource.BusinessLogoDataSource
import kotlin.uuid.Uuid
import me.bookk.core.domain.entity.Error as DomainError

internal class GetBusinessLogoImpl(
    private val businessDataSource: BusinessDataSource,
    private val logoDataSource: BusinessLogoDataSource,
) : GetBusinessLogo,
    BusinessDataFetchAction {

    override fun flow(businessId: Uuid): Flow<ByteArray?> {
        return logoDataSource.observeLogoInDb(businessId)
    }

    override suspend fun refresh(businessId: Uuid) {
        val version = businessDataSource.getBusinessById(businessId)?.logoVersion
        if (version == logoDataSource.getLogoVersionInDb(businessId)) return

        if (version == null) {
            logoDataSource.deleteLogoInDb(businessId)
        } else {
            sync(businessId, version)
        }
    }

    override suspend fun doOnBusinessDataFetch(businessId: Uuid) {
        refresh(businessId)
    }

    private suspend fun sync(businessId: Uuid, version: String) {
        val image = download(businessId, version)
        if (image == null) {
            logoDataSource.deleteLogoInDb(businessId)
        } else {
            logoDataSource.saveLogoInDb(businessId, version, image)
        }
    }

    private suspend fun download(businessId: Uuid, version: String): ByteArray? {
        return runSuspendCatching { logoDataSource.downloadLogo(businessId, version) }
            .getOrElse { error -> if (error.isLogoNotFound()) null else throw error }
    }

    private fun Throwable.isLogoNotFound(): Boolean {
        return this is DomainError.BusinessError &&
            errorCode == BusinessErrorCodes.BUSINESS_LOGO_NOT_FOUND
    }
}
