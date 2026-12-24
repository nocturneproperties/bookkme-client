package me.bookk.database.business.encryption

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PragmaKeySQLiteDriverTest {

    @Test
    fun `keys every connection with the raw key before anything else`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        repeat(2) { fixture.sut.open(DATABASE) }

        then()
        assertTrue(
            fixture.delegate.connections.all {
                it.executed == listOf("PRAGMA key = \"x'000102'\"")
            },
        )
    }

    @Test
    fun `closes the connection when keying fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.delegate.answers = { throw IllegalStateException("keying failed") }

        whenn()
        assertFailsWith<IllegalStateException> { fixture.sut.open(DATABASE) }

        then()
        assertEquals(1, fixture.delegate.connections.size)
        assertTrue(fixture.delegate.connections.single().isClosed)
    }

    private class Fixture {
        val delegate = FakeSQLiteDriver()
        val sut = PragmaKeySQLiteDriver(delegate, byteArrayOf(0, 1, 2))
    }

    private companion object {
        const val DATABASE = "/databases/bookkme.db"
    }
}
