package library.device.api

interface BackgroundWork {
    suspend fun <T> finishEvenInBackground(name: String, block: suspend () -> T): T
}
