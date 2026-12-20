package me.bookk.database.business.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL

internal object EmployeeScheduleFollowingMigration : Migration(43, 44) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.executeSQL(
            "ALTER TABLE employee ADD COLUMN scheduleFollowing TEXT NOT NULL DEFAULT 'OWN'",
        )
        connection.executeSQL(
            "UPDATE employee SET scheduleFollowing = 'WORKING_WEEK' " +
                "WHERE followsBusinessSchedule = 1",
        )
        connection.executeSQL("ALTER TABLE employee DROP COLUMN followsBusinessSchedule")
    }
}
