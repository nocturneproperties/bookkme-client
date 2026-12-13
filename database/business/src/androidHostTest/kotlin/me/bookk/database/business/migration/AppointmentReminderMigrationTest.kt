package me.bookk.database.business.migration

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.business.BusinessDatabase_AutoMigration_33_34_Impl
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppointmentReminderMigrationTest {
    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    private class Fixture(
        appointmentEnabled: Boolean,
    ) {
        val connection = BundledSQLiteDriver().open(":memory:").apply {
            createVersion33Tables()
            execSQL(
                "INSERT INTO notification_settings VALUES " +
                    "('settings', 'user', ${if (appointmentEnabled) 1 else 0})",
            )
            execSQL(
                "INSERT INTO notification_settings_channel VALUES " +
                    "('channel', 'settings', 'TELEGRAM', 1, 1)",
            )
            execSQL(
                "INSERT INTO appointment_settings VALUES " +
                    "('appointments', 'business', 'UTC', 0, 10, '', 0, 0, 0, 1)",
            )
            execSQL(
                "INSERT INTO appointment_settings_day_schedule VALUES " +
                    "('appointments', 'MONDAY', 1)",
            )
        }
        val sut = BusinessDatabase_AutoMigration_33_34_Impl()
    }

    @Test
    fun `keeps a turned off appointment switch off for my appointments and at work`() =
        runUnitTest {
            given()
            val fixture = Fixture(appointmentEnabled = false)
            fixture.connection.use { connection ->
                whenn()
                fixture.sut.migrate(connection)

                then()
                assertEquals(listOf(0L, 0L, 0L, 0L, 0L), connection.switches())
            }
        }

    @Test
    fun `starts with the reminder and the evening schedule at work off`() = runUnitTest {
        given()
        val fixture = Fixture(appointmentEnabled = true)
        fixture.connection.use { connection ->
            whenn()
            fixture.sut.migrate(connection)

            then()
            assertEquals(listOf(1L, 1L, 1L, 0L, 0L), connection.switches())
        }
    }

    @Test
    fun `keeps the notification channels`() = runUnitTest {
        given()
        val fixture = Fixture(appointmentEnabled = true)
        fixture.connection.use { connection ->
            whenn()
            fixture.sut.migrate(connection)

            then()
            connection.prepare("SELECT channel FROM notification_settings_channel").use {
                assertTrue(it.step())
                assertEquals("TELEGRAM", it.getText(0))
            }
        }
    }

    @Test
    fun `clears cached appointment settings so they are fetched with reminder times`() =
        runUnitTest {
            given()
            val fixture = Fixture(appointmentEnabled = true)
            fixture.connection.use { connection ->
                whenn()
                fixture.sut.migrate(connection)

                then()
                connection.prepare("SELECT * FROM appointment_settings").use {
                    assertFalse(it.step())
                }
                connection.prepare("SELECT * FROM appointment_settings_day_schedule").use {
                    assertFalse(it.step())
                }
                connection.prepare("SELECT * FROM appointment_settings_client_reminder").use {
                    assertFalse(it.step())
                }
            }
        }
}

private fun SQLiteConnection.switches(): List<Long> {
    return prepare(
        "SELECT personalAppointments, personalReminders, businessAppointments, " +
            "businessReminders, businessSchedule FROM notification_settings",
    ).use { statement ->
        assertTrue(statement.step())
        (0 until 5).map { statement.getLong(it) }
    }
}

private fun SQLiteConnection.createVersion33Tables() {
    execSQL(
        "CREATE TABLE `notification_settings` (`id` TEXT NOT NULL, `userId` TEXT NOT NULL, " +
            "`appointmentEnabled` INTEGER NOT NULL, PRIMARY KEY(`id`))",
    )
    execSQL(
        "CREATE UNIQUE INDEX `index_notification_settings_userId` " +
            "ON `notification_settings` (`userId`)",
    )
    execSQL(
        "CREATE TABLE `notification_settings_channel` (`id` TEXT NOT NULL, " +
            "`settingsId` TEXT NOT NULL, `channel` TEXT NOT NULL, `enabled` INTEGER NOT NULL, " +
            "`availableToClients` INTEGER NOT NULL DEFAULT 1, PRIMARY KEY(`id`), " +
            "FOREIGN KEY(`settingsId`) REFERENCES `notification_settings`(`id`) " +
            "ON UPDATE NO ACTION ON DELETE CASCADE )",
    )
    execSQL(
        "CREATE TABLE `appointment_settings` (`id` TEXT NOT NULL, `businessId` TEXT NOT NULL, " +
            "`timeZone` TEXT NOT NULL, `automaticApproval` INTEGER NOT NULL, " +
            "`inBetweenBreakInMinutes` INTEGER NOT NULL, `appointmentNote` TEXT NOT NULL, " +
            "`permissionView` INTEGER NOT NULL DEFAULT 0, " +
            "`permissionUpdate` INTEGER NOT NULL DEFAULT 0, " +
            "`permissionDelete` INTEGER NOT NULL DEFAULT 0, " +
            "`automaticCompletion` INTEGER NOT NULL DEFAULT 1, PRIMARY KEY(`id`))",
    )
    listOf(
        "`appointment_settings_day_schedule` (`settingsId` TEXT NOT NULL, " +
            "`dayOfWeek` TEXT NOT NULL, `isActive` INTEGER NOT NULL, " +
            "PRIMARY KEY(`settingsId`, `dayOfWeek`)",
        "`appointment_settings_working_time` (`settingsId` TEXT NOT NULL, " +
            "`dayOfWeek` TEXT NOT NULL, `from` TEXT NOT NULL, `to` TEXT NOT NULL, " +
            "PRIMARY KEY(`settingsId`, `dayOfWeek`, `from`, `to`)",
        "`appointment_settings_day_off` (`settingsId` TEXT NOT NULL, `start` TEXT NOT NULL, " +
            "`end` TEXT NOT NULL, PRIMARY KEY(`settingsId`, `start`, `end`)",
    ).forEach {
        execSQL(
            "CREATE TABLE $it, FOREIGN KEY(`settingsId`) REFERENCES `appointment_settings`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
    }
}
