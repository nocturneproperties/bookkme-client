package me.bookk.feature.clients.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.domain.entity.Error.BusinessError
import me.bookk.core.domain.entity.Error.NotFound
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.clients.domain.api.GetClient
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.datasource.ClientsDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class GetClientImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture {
        val dataSource = mock<ClientsDataSource> {
            everySuspend { saveClientsInDb(any()) } returns Unit
            everySuspend { deleteClientInDb(any()) } returns Unit
        }
        val sut = GetClientImpl(dataSource)
        val businessId = Uuid.random()
        val id = Uuid.random()
        val client = Client.Detached(
            id = id,
            name = "Olena",
            lastName = "Kovalenko",
            phone = "+380501",
            email = null,
            businessId = businessId,
        )
    }

    @Test
    fun `saves the fetched client`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.fetchClient(fixture.businessId, fixture.id) } returns
            fixture.client

        whenn()
        fixture.sut.refresh(fixture.businessId, fixture.id)

        then()
        verifySuspend { fixture.dataSource.saveClientsInDb(listOf(fixture.client)) }
    }

    @Test
    fun `removes the stored client when it no longer exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.fetchClient(any(), any()) } throws
            BusinessError(200006, "Client not found")

        whenn()
        val result = runCatching { fixture.sut.refresh(fixture.businessId, fixture.id) }

        then()
        assertFailsWith<GetClient.Error.NotFound> { result.getOrThrow() }
        verifySuspend { fixture.dataSource.deleteClientInDb(fixture.id) }
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveClientsInDb(any()) }
    }

    @Test
    fun `keeps the stored client when the refresh fails for another reason`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.fetchClient(any(), any()) } throws
            NotFound(IllegalStateException())

        whenn()
        val result = runCatching { fixture.sut.refresh(fixture.businessId, fixture.id) }

        then()
        assertFailsWith<NotFound> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.dataSource.deleteClientInDb(any()) }
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveClientsInDb(any()) }
    }

    @Test
    fun `returns client by id`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        val expected = Client.Detached(
            id = id,
            name = "John",
            lastName = "Doe",
            phone = "123",
            email = "john@example.com",
            businessId = Uuid.random(),
        )
        everySuspend { fixture.dataSource.getClient(id) } returns expected

        whenn()
        val result = fixture.sut(id)

        then()
        assertEquals(expected, result)
    }

    @Test
    fun `emits stored client`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        val stored = Client.Detached(
            id = id,
            name = "John",
            lastName = "Doe",
            phone = "123",
            email = "john@example.com",
            businessId = Uuid.random(),
        )
        every { fixture.dataSource.observeClientDBChanges(id) } returns flowOf(stored)

        whenn()
        val result = fixture.sut.flow(id).first()

        then()
        assertEquals(stored, result)
    }

    @Test
    fun `emits null when client is not stored`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        every { fixture.dataSource.observeClientDBChanges(id) } returns flowOf(null)

        whenn()
        val result = fixture.sut.flow(id).first()

        then()
        assertNull(result)
    }
}
