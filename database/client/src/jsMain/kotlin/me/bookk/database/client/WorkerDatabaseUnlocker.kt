package me.bookk.database.client

import me.bookk.database.DatabaseUnlocker
import kotlin.js.json

internal class WorkerDatabaseUnlocker(
    private val sqliteWorker: SqliteWorker,
) : DatabaseUnlocker {
    override suspend fun unlock(key: ByteArray) {
        sqliteWorker.worker.postMessage(json(DATABASE_KEY_MESSAGE to key.toHexString()))
    }

    private companion object {
        const val DATABASE_KEY_MESSAGE = "databaseKey"
    }
}
