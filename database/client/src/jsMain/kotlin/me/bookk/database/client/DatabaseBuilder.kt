package me.bookk.database.client

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.web.WebWorkerSQLiteDriver

internal fun getDatabaseBuilder(sqliteWorker: SqliteWorker): RoomDatabase.Builder<ClientDatabase> {
    return Room.databaseBuilder<ClientDatabase>(name = ClientDatabase.DATABASE_NAME)
        .setDriver(WebWorkerSQLiteDriver(sqliteWorker.worker))
}
