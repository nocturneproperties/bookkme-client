package library.device.impl

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import library.device.api.ExclusiveWork

internal class ProcessExclusiveWork : ExclusiveWork {
    private val registry = Mutex()
    private val locks = mutableMapOf<String, Mutex>()

    override suspend fun <T> runExclusively(name: String, block: suspend () -> T): T {
        return lockFor(name).withLock { block() }
    }

    private suspend fun lockFor(name: String): Mutex {
        return registry.withLock { locks.getOrPut(name) { Mutex() } }
    }
}
