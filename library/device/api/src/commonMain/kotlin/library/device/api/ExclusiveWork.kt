package library.device.api

interface ExclusiveWork {
    suspend fun <T> runExclusively(name: String, block: suspend () -> T): T
}
