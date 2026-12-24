package me.bookk.database.business.migration

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.business.BusinessDatabase_AutoMigration_49_50_Impl
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RequestedServiceCountMigrationTest {
    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    private class Fixture {
        val connection = BundledSQLiteDriver().open(":memory:").apply {
            execSQL(
                "CREATE TABLE appointment_request_service_snapshot (requestId TEXT NOT NULL, " +
                    "id TEXT NOT NULL, name TEXT NOT NULL, PRIMARY KEY(requestId, id))",
            )
            execSQL(
                "INSERT INTO appointment_request_service_snapshot VALUES " +
                    "('request', 'service', 'Haircut')",
            )
        }
        val sut = BusinessDatabase_AutoMigration_49_50_Impl()
    }

    @Test
    fun `counts an already stored requested service once`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.connection.use { connection ->
            whenn()
            fixture.sut.migrate(connection)

            then()
            connection.prepare("SELECT name, count FROM appointment_request_service_snapshot").use {
                assertTrue(it.step())
                assertEquals("Haircut", it.getText(0))
                assertEquals(1, it.getLong(1))
            }
        }
    }
}
