package library.notifications.api

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import me.bookk.core.domain.logout.LogOutAction

class PendingPushTarget : LogOutAction {

    private val target = MutableStateFlow<PushTarget?>(null)

    fun observe(): StateFlow<PushTarget?> {
        return target
    }

    fun open(target: PushTarget) {
        this.target.value = target
    }

    fun consume(target: PushTarget) {
        this.target.compareAndSet(target, null)
    }

    override suspend fun doOnLogOut() {
        target.value = null
    }
}
