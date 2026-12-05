package library.permissions.impl.checker

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import library.permissions.api.PermissionStatus

internal class PermissionStatusRechecks(
    private val status: suspend () -> PermissionStatus,
) {
    private val rechecks = MutableStateFlow(0)

    fun recheck() {
        rechecks.update { it + 1 }
    }

    fun observe(): Flow<PermissionStatus> {
        return rechecks
            .map { status() }
            .distinctUntilChanged()
    }
}
