package me.bookk.feature.clients.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.clients.domain.api.EditClient
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.datasource.ClientErrorCodes
import me.bookk.feature.clients.domain.datasource.ClientsDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class EditClientImplTest {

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
        val dataSource = mock<ClientsDataSource>()
        val sut = EditClientImpl(dataSource)
    }

    private fun stubClient(businessId: Uuid = Uuid.random()) = Client.Detached(
        id = Uuid.random(),
        name = "John",
        lastName = "Doe",
        phone = "+380000000000",
        email = "john@example.com",
        businessId = businessId,
        description = "VIP client",
    )

    @Test
    fun `returns updated client`() = runUnitTest {
        given()
        val fixture = Fixture()
        val input = stubClient()
        val updated = input.copy(description = "Prefers evening slots")
        everySuspend { fixture.dataSource.updateClient(input) } returns updated
        everySuspend { fixture.dataSource.saveClientsInDb(listOf(updated)) } returns Unit

        whenn()
        val result = fixture.sut(input)

        then()
        assertEquals(updated, result)
    }

    @Test
    fun `saves updated client in DB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val input = stubClient()
        val updated = input.copy(description = "Prefers evening slots")
        everySuspend { fixture.dataSource.updateClient(input) } returns updated
        everySuspend { fixture.dataSource.saveClientsInDb(listOf(updated)) } returns Unit

        whenn()
        fixture.sut(input)

        then()
        verifySuspend { fixture.dataSource.saveClientsInDb(listOf(updated)) }
    }

    @Test
    fun `sends trimmed client fields to backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val trimmed = stubClient()
        val input = trimmed.copy(
            name = "  John ",
            lastName = " Doe\n",
            phone = " +380000000000  ",
            email = "john@example.com ",
            description = "  VIP client ",
        )
        everySuspend { fixture.dataSource.updateClient(trimmed) } returns trimmed
        everySuspend { fixture.dataSource.saveClientsInDb(listOf(trimmed)) } returns Unit

        whenn()
        fixture.sut(input)

        then()
        verifySuspend { fixture.dataSource.updateClient(trimmed) }
    }

    @Test
    fun `sends telegram username without at sign and spaces`() = runUnitTest {
        given()
        val fixture = Fixture()
        val normalized = stubClient().copy(telegramUsername = "john_d")
        val input = normalized.copy(telegramUsername = " @john_d ")
        everySuspend { fixture.dataSource.updateClient(normalized) } returns normalized
        everySuspend { fixture.dataSource.saveClientsInDb(listOf(normalized)) } returns Unit

        whenn()
        fixture.sut(input)

        then()
        verifySuspend { fixture.dataSource.updateClient(normalized) }
    }

    @Test
    fun `throws EmailTaken when another client of the business has this email`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateClient(any()) } throws Error.BusinessError(
            ClientErrorCodes.CLIENT_EXISTS,
            "Client with this email already exists",
        )

        whenn()
        val error = runCatching { fixture.sut(stubClient()) }.exceptionOrNull()

        then()
        assertIs<EditClient.Error.EmailTaken>(error)
    }

    @Test
    fun `rethrows other business errors unchanged`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateClient(any()) } throws Error.BusinessError(
            ClientErrorCodes.CLIENT_VALIDATION_ERROR,
            "Invalid phone",
        )

        whenn()
        val error = assertFailsWith<Error.BusinessError> { fixture.sut(stubClient()) }

        then()
        assertEquals(ClientErrorCodes.CLIENT_VALIDATION_ERROR, error.errorCode)
    }
}
