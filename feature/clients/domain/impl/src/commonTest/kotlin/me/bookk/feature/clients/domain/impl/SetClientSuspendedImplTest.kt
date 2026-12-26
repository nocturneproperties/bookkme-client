package me.bookk.feature.clients.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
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
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.datasource.ClientErrorCodes
import me.bookk.feature.clients.domain.datasource.ClientsDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class SetClientSuspendedImplTest {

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
        val sut = SetClientSuspendedImpl(dataSource)

        val businessId = Uuid.random()
        val id = Uuid.random()

        fun client(suspendedAt: Instant?) = Client.Detached(
            id = id,
            name = "John",
            lastName = "Doe",
            phone = "+380000000000",
            email = null,
            businessId = businessId,
            suspendedAt = suspendedAt,
        )

        fun stubAnswer(suspended: Boolean, client: Client) {
            everySuspend { dataSource.setClientSuspended(businessId, id, suspended) } returns client
            everySuspend { dataSource.saveClientsInDb(any()) } returns Unit
        }
    }

    @Test
    fun `returns and saves the suspended client`() = runUnitTest {
        given()
        val fixture = Fixture()
        val suspended = fixture.client(Instant.fromEpochMilliseconds(1_800_000_000_000))
        fixture.stubAnswer(suspended = true, client = suspended)

        whenn()
        val result = fixture.sut(fixture.businessId, fixture.id, suspended = true)

        then()
        assertEquals(suspended, result)
        verifySuspend { fixture.dataSource.saveClientsInDb(listOf(suspended)) }
    }

    @Test
    fun `returns and saves the client who can book online again`() = runUnitTest {
        given()
        val fixture = Fixture()
        val allowed = fixture.client(suspendedAt = null)
        fixture.stubAnswer(suspended = false, client = allowed)

        whenn()
        val result = fixture.sut(fixture.businessId, fixture.id, suspended = false)

        then()
        assertEquals(allowed, result)
        verifySuspend { fixture.dataSource.saveClientsInDb(listOf(allowed)) }
    }

    @Test
    fun `rethrows the failure and saves nothing`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.setClientSuspended(any(), any(), any()) } throws
            Error.BusinessError(ClientErrorCodes.CLIENT_NOT_EXISTS, "Client does not exist")

        whenn()
        val error = assertFailsWith<Error.BusinessError> {
            fixture.sut(fixture.businessId, fixture.id, suspended = true)
        }

        then()
        assertEquals(ClientErrorCodes.CLIENT_NOT_EXISTS, error.errorCode)
        verifySuspend(VerifyMode.exactly(0)) { fixture.dataSource.saveClientsInDb(any()) }
    }
}
