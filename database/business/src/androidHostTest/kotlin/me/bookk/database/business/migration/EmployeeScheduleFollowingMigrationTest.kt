package me.bookk.database.business.migration

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class EmployeeScheduleFollowingMigrationTest {
    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    private class Fixture {
        val connection = BundledSQLiteDriver().open(":memory:").apply {
            execSQL(
                "CREATE TABLE employee (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, " +
                    "followsBusinessSchedule INTEGER NOT NULL DEFAULT 0)",
            )
            execSQL("INSERT INTO employee VALUES ('follower', 'Anna', 1)")
            execSQL("INSERT INTO employee VALUES ('independent', 'Ben', 0)")
        }
        val sut = EmployeeScheduleFollowingMigration
    }

    @Test
    fun `keeps a follower on the business weekly hours`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.connection.use { connection ->
            whenn()
            fixture.sut.migrate(connection)

            then()
            assertEquals("WORKING_WEEK", connection.scheduleFollowing("follower"))
        }
    }

    @Test
    fun `keeps an employee with their own hours on their own schedule`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.connection.use { connection ->
            whenn()
            fixture.sut.migrate(connection)

            then()
            assertEquals("OWN", connection.scheduleFollowing("independent"))
        }
    }

    @Test
    fun `defaults a later insert to the own schedule`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.connection.use { connection ->
            fixture.sut.migrate(connection)

            whenn()
            connection.execSQL("INSERT INTO employee (id, name) VALUES ('new', 'Cleo')")

            then()
            assertEquals("OWN", connection.scheduleFollowing("new"))
        }
    }

    @Test
    fun `removes the follow flag column`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.connection.use { connection ->
            whenn()
            fixture.sut.migrate(connection)

            then()
            connection.prepare(
                "SELECT name FROM pragma_table_info('employee') WHERE name = ?",
            )
                .use {
                    it.bindText(1, "followsBusinessSchedule")
                    assertFalse(it.step())
                }
        }
    }

    private fun SQLiteConnection.scheduleFollowing(id: String): String {
        return prepare("SELECT scheduleFollowing FROM employee WHERE id = ?").use {
            it.bindText(1, id)
            check(it.step())
            it.getText(0)
        }
    }
}
