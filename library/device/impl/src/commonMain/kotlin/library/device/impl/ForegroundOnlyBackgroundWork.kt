package library.device.impl

import library.device.api.BackgroundWork

internal class ForegroundOnlyBackgroundWork : BackgroundWork {
    override suspend fun <T> finishEvenInBackground(name: String, block: suspend () -> T): T {
        return block()
    }
}
