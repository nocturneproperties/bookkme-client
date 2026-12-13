package me.bookk.database.migration

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL

suspend fun SQLiteConnection.copyAppointmentSwitchAndClearAppointmentSettings() {
    executeSQL(
        "UPDATE notification_settings SET personalReminders = personalAppointments, " +
            "businessAppointments = personalAppointments",
    )
    executeSQL("DELETE FROM appointment_settings_day_schedule")
    executeSQL("DELETE FROM appointment_settings_working_time")
    executeSQL("DELETE FROM appointment_settings_day_off")
    executeSQL("DELETE FROM appointment_settings")
}
