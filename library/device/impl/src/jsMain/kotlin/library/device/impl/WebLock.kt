package library.device.impl

import kotlinx.coroutines.await
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.promise
import kotlin.js.Promise

internal external interface LockManager {
    fun <T> request(name: String, callback: (Any?) -> Promise<T>): Promise<T>
}

internal suspend fun <T> LockManager.withLock(name: String, block: suspend () -> T): T {
    return coroutineScope {
        request(name) { promise { block() } }.await()
    }
}
