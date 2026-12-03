package library.permissions.api

import kotlinx.coroutines.flow.Flow

class PermissionManager(
    private val checkers: Map<PermissionType, PermissionChecker>,
    private val fallbackChecker: PermissionChecker,
) {
    fun supports(type: PermissionType): Boolean {
        return type in checkers
    }

    suspend fun requestPermission(type: PermissionType): Boolean {
        return checker(type).requestPermission()
    }

    suspend fun hasPermission(type: PermissionType): Boolean {
        return checker(type).hasPermission()
    }

    suspend fun status(type: PermissionType): PermissionStatus {
        return checker(type).status()
    }

    fun observeStatus(type: PermissionType): Flow<PermissionStatus> {
        return checker(type).observeStatus()
    }

    private fun checker(type: PermissionType): PermissionChecker {
        return checkers.getOrElse(type, ::fallbackChecker)
    }
}
