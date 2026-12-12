package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import me.bookk.feature.clients.domain.api.ObserveCachedClients
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class AnalyticsClientNamesTest {

    private val anna = stubClientId(1)
    private val boris = stubClientId(2)

    private class Fixture {
        val cachedClients = MutableStateFlow<List<Client>>(emptyList())
        val observeCachedClients = mock<ObserveCachedClients> {
            every { invoke(stubBusinessId) } returns cachedClients
        }
        val dataSource = FakeAnalyticsClientNameDataSource()
        val sut = AnalyticsClientNames(observeCachedClients, dataSource)

        suspend fun names(): Map<Uuid, AnalyticsClientName> {
            return sut.flow(stubBusinessId).first()
        }
    }

    private fun cachedClient(id: Uuid, name: String): Client {
        return Client.Detached(
            id = id,
            name = name,
            lastName = "Cached",
            phone = null,
            email = null,
            businessId = stubBusinessId,
        )
    }

    @Test
    fun `names a client from the cached client list without asking the server`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.cachedClients.value = listOf(cachedClient(anna, "Anna"))

        whenn()
        fixture.sut.resolve(stubBusinessId, listOf(anna))

        then()
        assertEquals(emptyList(), fixture.dataSource.fetches)
        assertEquals(AnalyticsClientName.Named("Anna", "Cached"), fixture.names()[anna])
    }

    @Test
    fun `asks the server only for the clients missing from the cached list`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.cachedClients.value = listOf(cachedClient(anna, "Anna"))
        fixture.dataSource.remoteNames = mapOf(boris to AnalyticsClientName.Named("Boris", "B"))

        whenn()
        fixture.sut.resolve(stubBusinessId, listOf(anna, boris))

        then()
        assertEquals(listOf(listOf(boris)), fixture.dataSource.fetches)
        assertEquals(AnalyticsClientName.Named("Boris", "B"), fixture.names()[boris])
    }

    @Test
    fun `does not ask the server for a client with a stored name`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(
            mapOf(
                anna to AnalyticsClientName.Named("Anna", "Stored"),
                boris to AnalyticsClientName.Removed,
            ),
        )

        whenn()
        fixture.sut.resolve(stubBusinessId, listOf(anna, boris))

        then()
        assertEquals(emptyList(), fixture.dataSource.fetches)
    }

    @Test
    fun `asks the server for at most 100 clients at once`() = runUnitTest {
        given()
        val fixture = Fixture()
        val clientIds = (1..250).map { stubClientId(it) }

        whenn()
        fixture.sut.resolve(stubBusinessId, clientIds)

        then()
        assertEquals(listOf(100, 100, 50), fixture.dataSource.fetches.map { it.size })
    }

    @Test
    fun `marks a client the server left out of its answer as removed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.remoteNames = mapOf(anna to AnalyticsClientName.Named("Anna", "A"))

        whenn()
        fixture.sut.resolve(stubBusinessId, listOf(anna, boris))

        then()
        assertEquals(AnalyticsClientName.Removed, fixture.names()[boris])
    }

    @Test
    fun `leaves clients without a name when the server denies access`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.isRemoteAccessDenied = true

        whenn()
        fixture.sut.resolve(stubBusinessId, listOf(anna))

        then()
        assertEquals(null, fixture.names()[anna])
    }

    @Test
    fun `asks for no further clients once the server denies access`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.isRemoteAccessDenied = true
        val clientIds = (1..150).map { stubClientId(it) }

        whenn()
        fixture.sut.resolve(stubBusinessId, clientIds)

        then()
        assertEquals(1, fixture.dataSource.fetches.size)
    }

    @Test
    fun `prefers the name in the cached client list over a stored one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(mapOf(anna to AnalyticsClientName.Removed))
        fixture.cachedClients.value = listOf(cachedClient(anna, "Anna"))

        whenn()
        val result = fixture.names()

        then()
        assertEquals(AnalyticsClientName.Named("Anna", "Cached"), result[anna])
    }
}
