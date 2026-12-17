package me.bookk.database.client

import org.w3c.dom.MODULE
import org.w3c.dom.Worker
import org.w3c.dom.WorkerOptions
import org.w3c.dom.WorkerType

internal class SqliteWorker {
    val worker: Worker by lazy {
        Worker(SQLITE_WORKER_PATH, WorkerOptions(type = WorkerType.MODULE))
    }

    private companion object {
        const val SQLITE_WORKER_PATH = "/sqlite/sqlite-worker.js"
    }
}
