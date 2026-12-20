package me.bookk.feature.business.domain.impl.di

import dev.mokkery.mock
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull

class BusinessDomainModuleTest {

    @Test
    fun `gives the business app the cached businesses`() = runUnitTest {
        given()
        val koin = koinApplication {
            modules(
                businessDomainModule(),
                module { single<BusinessDataSource> { mock() } },
            )
        }.koin

        whenn()
        val getBusinesses = koin.getOrNull<GetBusinesses>()

        then()
        assertNotNull(getBusinesses)
    }
}
