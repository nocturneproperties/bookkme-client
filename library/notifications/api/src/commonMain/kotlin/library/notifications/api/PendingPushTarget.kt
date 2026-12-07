package library.notifications.api

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import me.bookk.core.domain.logout.LogOutAction

class PendingPushTarget : LogOutAction {

    private val pending = MutableStateFlow<Pending?>(null)

    fun observe(consumer: PushTargetConsumer): Flow<PushTarget?> {
        return pending
            .map { it?.targetFor(consumer) }
            .distinctUntilChanged()
    }

    fun open(target: PushTarget) {
        pending.value = Pending(target, target.consumers)
    }

    fun consume(target: PushTarget, consumer: PushTargetConsumer) {
        pending.update { current ->
            if (current?.target == target) current.consumedBy(consumer) else current
        }
    }

    fun discard(target: PushTarget) {
        pending.update { current -> current?.takeUnless { it.target == target } }
    }

    override suspend fun doOnLogOut() {
        pending.value = null
    }

    private data class Pending(
        val target: PushTarget,
        val waitingFor: Set<PushTargetConsumer>,
    ) {
        fun targetFor(consumer: PushTargetConsumer): PushTarget? {
            return target.takeIf { consumer in waitingFor }
        }

        fun consumedBy(consumer: PushTargetConsumer): Pending? {
            val remaining = waitingFor - consumer
            return if (remaining.isEmpty()) null else copy(waitingFor = remaining)
        }
    }
}
