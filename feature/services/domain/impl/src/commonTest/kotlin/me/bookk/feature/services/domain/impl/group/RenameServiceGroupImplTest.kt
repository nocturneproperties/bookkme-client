package me.bookk.feature.services.domain.impl.group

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
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.services.domain.api.group.RenameServiceGroup
import me.bookk.feature.services.domain.datasource.ServiceErrorCodes
import me.bookk.feature.services.domain.datasource.ServiceGroupDataSource
import me.bookk.feature.services.domain.impl.stubServiceGroup
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class RenameServiceGroupImplTest {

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
        val dataSource = mock<ServiceGroupDataSource>()
        val sut = RenameServiceGroupImpl(dataSource)
    }

    @Test
    fun `returns renamed group`() = runUnitTest {
        given()
        val fixture = Fixture()
        val group = stubServiceGroup()
        val renamed = group.copy(name = "Nails")
        everySuspend { fixture.dataSource.updateServiceGroup(renamed) } returns renamed
        everySuspend { fixture.dataSource.saveGroupInDB(renamed) } returns Unit

        whenn()
        val result = fixture.sut(group, "Nails")

        then()
        assertEquals(renamed, result)
    }

    @Test
    fun `sends trimmed name to backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val group = stubServiceGroup()
        val renamed = group.copy(name = "Nails")
        everySuspend { fixture.dataSource.updateServiceGroup(renamed) } returns renamed
        everySuspend { fixture.dataSource.saveGroupInDB(renamed) } returns Unit

        whenn()
        fixture.sut(group, "  Nails \n")

        then()
        verifySuspend { fixture.dataSource.updateServiceGroup(renamed) }
    }

    @Test
    fun `saves group returned by backend in DB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val group = stubServiceGroup()
        val stored = group.copy(name = "Nails by backend")
        everySuspend { fixture.dataSource.updateServiceGroup(any()) } returns stored
        everySuspend { fixture.dataSource.saveGroupInDB(stored) } returns Unit

        whenn()
        fixture.sut(group, "Nails")

        then()
        verifySuspend { fixture.dataSource.saveGroupInDB(stored) }
    }

    @Test
    fun `throws NameExists on BUSINESS_SERVICE_GROUP_EXISTS error`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateServiceGroup(any()) } throws
            DomainError.BusinessError(ServiceErrorCodes.BUSINESS_SERVICE_GROUP_EXISTS, "msg")

        whenn()
        then()
        assertFailsWith<RenameServiceGroup.Error.NameExists> {
            fixture.sut(stubServiceGroup(), "Nails")
        }
    }

    @Test
    fun `throws InvalidName on BUSINESS_SERVICE_GROUP_VALIDATION_ERROR`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateServiceGroup(any()) } throws
            DomainError.BusinessError(
                ServiceErrorCodes.BUSINESS_SERVICE_GROUP_VALIDATION_ERROR,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<RenameServiceGroup.Error.InvalidName> {
            fixture.sut(stubServiceGroup(), "N")
        }
    }

    @Test
    fun `rethrows other errors without saving`() = runUnitTest {
        given()
        val fixture = Fixture()
        val error = DomainError.BusinessError(
            ServiceErrorCodes.BUSINESS_SERVICE_GROUP_NOT_EXISTS,
            "msg",
        )
        everySuspend { fixture.dataSource.updateServiceGroup(any()) } throws error

        whenn()
        then()
        assertFailsWith<DomainError.BusinessError> {
            fixture.sut(stubServiceGroup(), "Nails")
        }
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveGroupInDB(any()) }
    }
}
