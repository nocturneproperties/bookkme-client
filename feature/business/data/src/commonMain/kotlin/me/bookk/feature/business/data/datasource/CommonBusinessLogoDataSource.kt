package me.bookk.feature.business.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.get
import io.ktor.client.plugins.resources.put
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.Flow
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.database.dao.BusinessLogoDao
import me.bookk.database.entity.BusinessLogoEntity
import me.bookk.feature.business.data.remote.api.BusinessRouting
import me.bookk.feature.business.data.remote.model.BusinessLogoRemote
import me.bookk.feature.business.data.remote.model.BusinessLogoRequest
import me.bookk.feature.business.domain.datasource.BusinessLogoDataSource
import kotlin.uuid.Uuid

internal class CommonBusinessLogoDataSource(
    private val httpClient: HttpClient,
    private val businessLogoDao: BusinessLogoDao,
) : DataSource(),
    BusinessLogoDataSource,
    LogOutAction {

    override suspend fun uploadLogo(businessId: Uuid, image: ByteArray): String = mapExceptions {
        httpClient.put(logoRoute(businessId)) { setBody(BusinessLogoRequest(image)) }
            .body<BusinessLogoRemote>()
            .version
    }

    override suspend fun downloadLogo(businessId: Uuid, version: String): ByteArray =
        mapExceptions {
            httpClient.get(logoRoute(businessId, version)).body<ByteArray>()
        }

    override suspend fun getLogoVersionInDb(businessId: Uuid): String? = mapExceptions {
        businessLogoDao.getVersion(businessId)
    }

    override suspend fun saveLogoInDb(businessId: Uuid, version: String, image: ByteArray) {
        mapExceptions {
            businessLogoDao.upsert(BusinessLogoEntity(businessId, version, image))
        }
    }

    override suspend fun deleteLogoInDb(businessId: Uuid) {
        mapExceptions {
            businessLogoDao.delete(businessId)
        }
    }

    override fun observeLogoInDb(businessId: Uuid): Flow<ByteArray?> {
        return businessLogoDao.observeImage(businessId).mapErrors()
    }

    override suspend fun doOnLogOut() {
        businessLogoDao.clear()
    }

    private fun logoRoute(
        businessId: Uuid,
        version: String? = null,
    ): BusinessRouting.Api.Business.Id.Logo {
        return BusinessRouting.Api.Business.Id.Logo(
            parent = BusinessRouting.Api.Business.Id(id = businessId),
            version = version,
        )
    }
}
