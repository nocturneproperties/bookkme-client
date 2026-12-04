package library.permissions.impl.checker

import kotlinx.coroutines.flow.Flow
import library.permissions.api.PermissionChecker
import library.permissions.api.PermissionStatus
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplicationDidBecomeActiveNotification

internal abstract class IOSPermissionChecker : PermissionChecker {
    private val statusRechecks = PermissionStatusRechecks { status() }

    init {
        NSNotificationCenter.defaultCenter.addObserverForName(
            name = UIApplicationDidBecomeActiveNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) { _ -> statusRechecks.recheck() }
    }

    protected abstract suspend fun requestAccess(): Boolean

    override suspend fun requestPermission(): Boolean {
        return requestAccess().also { statusRechecks.recheck() }
    }

    override fun observeStatus(): Flow<PermissionStatus> {
        return statusRechecks.observe()
    }
}
