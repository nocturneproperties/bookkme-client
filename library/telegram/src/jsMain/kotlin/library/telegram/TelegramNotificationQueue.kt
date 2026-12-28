package library.telegram

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.designsystem.uistate.PresentationNotificationState

internal class TelegramNotificationQueue {

    private val presentation = Mutex()

    suspend fun presentNext(
        state: PresentationNotificationState,
        notification: PresentationNotification,
        present: suspend () -> Unit,
    ) {
        presentation.withLock {
            if (state.presentationNotification.firstOrNull() !== notification) return

            withContext(NonCancellable) {
                present()
                state.removeFirst()
            }
        }
    }
}
