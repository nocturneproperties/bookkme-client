package me.bookk.database.business.migration

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.SQLiteConnection
import me.bookk.database.migration.copyAppointmentSwitchAndClearAppointmentSettings

@RenameColumn(
    tableName = "notification_settings",
    fromColumnName = "appointmentEnabled",
    toColumnName = "personalAppointments",
)
class AppointmentReminderMigration : AutoMigrationSpec {

    override suspend fun onPostMigrate(connection: SQLiteConnection) {
        connection.copyAppointmentSwitchAndClearAppointmentSettings()
    }
}
