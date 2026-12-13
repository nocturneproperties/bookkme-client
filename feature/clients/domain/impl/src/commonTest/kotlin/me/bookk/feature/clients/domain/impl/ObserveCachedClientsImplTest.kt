package me.bookk.feature.clients.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.datasource.ClientsDataSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class ObserveCachedClientsImplTest {

    private class Fixture {
        val businessId = Uuid.random()
        val client = Client.Detached(
            id = Uuid.random(),
            name = "Olena",
            lastName = "Koval",
            phone = null,
            email = null,
            businessId = businessId,
        )
        val dataSource = mock<ClientsDataSource> {
            every { observeClientsDBChanges(businessId) } returns flowOf(listOf(client))
        }
        val sut = ObserveCachedClientsImpl(dataSource)
    }

    @Test
    fun `emits the clients of the business cached on the device`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut(fixture.businessId).first()

        then()
        assertEquals(listOf<Client>(fixture.client), result)
    }
}
