package library.device.impl

import library.device.api.BackgroundWork
import platform.UIKit.UIApplication
import platform.UIKit.UIBackgroundTaskIdentifier
import platform.UIKit.UIBackgroundTaskInvalid
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

internal class IosBackgroundWork : BackgroundWork {
    override suspend fun <T> finishEvenInBackground(name: String, block: suspend () -> T): T {
        val task = BackgroundTask(name)
        try {
            return block()
        } finally {
            task.end()
        }
    }

    private class BackgroundTask(
        name: String,
    ) {
        private val application = UIApplication.sharedApplication
        private var id: UIBackgroundTaskIdentifier = application.beginBackgroundTaskWithName(name) {
            endOnMain()
        }

        fun end() {
            dispatch_async(dispatch_get_main_queue()) { endOnMain() }
        }

        private fun endOnMain() {
            if (id == UIBackgroundTaskInvalid) return
            application.endBackgroundTask(id)
            id = UIBackgroundTaskInvalid
        }
    }
}
