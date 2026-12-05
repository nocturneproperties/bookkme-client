package library.permissions.api

import kotlinx.coroutines.flow.Flow

interface PermissionChecker {
    val type: PermissionType

    suspend fun requestPermission(): Boolean
    suspend fun hasPermission(): Boolean

    suspend fun status(): PermissionStatus {
        return if (hasPermission()) PermissionStatus.GRANTED else PermissionStatus.REQUESTABLE
    }

    fun observeStatus(): Flow<PermissionStatus>
}
