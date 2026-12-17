package library.device.impl

import library.device.api.ExclusiveWork

internal class WebExclusiveWork(
    private val locks: LockManager?,
) : ExclusiveWork {
    private val tabWork = ProcessExclusiveWork()

    override suspend fun <T> runExclusively(name: String, block: suspend () -> T): T {
        return tabWork.runExclusively(name) { runAcrossTabs(name, block) }
    }

    private suspend fun <T> runAcrossTabs(name: String, block: suspend () -> T): T {
        val locks = locks ?: return block()

        return locks.withLock(name, block)
    }
}

internal fun browserLockManager(): LockManager? {
    return js("globalThis.navigator && globalThis.navigator.locks")
}
