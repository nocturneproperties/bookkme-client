package me.bookk.feature.authorization.domain.impl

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
import me.bookk.feature.authorization.domain.datasource.cachekey.CacheKeyDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class UnlockClientDatabaseTest {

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
        val dataSource = mock<CacheKeyDataSource>()
        val sut = UnlockClientDatabase(dataSource)
    }

    @Test
    fun `opens the database with the key the server keeps for this device`() = runUnitTest {
        given()
        val fixture = Fixture()
        val key = ByteArray(32) { it.toByte() }
        everySuspend { fixture.dataSource.getCacheKey() } returns key
        everySuspend { fixture.dataSource.unlockDatabase(key) } returns Unit

        whenn()
        fixture.sut.doOnSignIn()

        then()
        verifySuspend { fixture.dataSource.unlockDatabase(key) }
    }

    @Test
    fun `fails without opening the database when the key cannot be fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getCacheKey() } throws
            Error.NoConnectionError(Exception())

        whenn()
        assertFailsWith<Error.NoConnectionError> { fixture.sut.doOnSignIn() }

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.unlockDatabase(any()) }
    }
}
