package library.permissions.impl.checker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import library.cache.api.get
import library.cache.api.set
import library.permissions.api.PermissionChecker
import library.permissions.api.PermissionStatus
import library.permissions.api.PermissionType

internal class NotificationPermissionChecker(
    preferenceProvider: PreferenceProvider,
) : AndroidPermissionChecker(),
    PermissionChecker {

    private val preferences = preferenceProvider.get("notification_permission_prefs")

    override val type: PermissionType = PermissionType.NOTIFICATIONS

    override suspend fun requestPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            preferences.set(Key.requested, true)
            check(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }
    }

    override suspend fun hasPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                awaitActivity(),
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    override suspend fun status(): PermissionStatus {
        return when {
            hasPermission() -> PermissionStatus.GRANTED
            preferences.get(Key.requested) == true -> PermissionStatus.DENIED
            else -> PermissionStatus.REQUESTABLE
        }
    }

    private object Key {
        val requested = Preferences.Key<Boolean>("requested")
    }
}
