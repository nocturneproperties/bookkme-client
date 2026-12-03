package library.permissions.impl.checker

import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import library.permissions.api.PermissionChecker
import library.permissions.api.PermissionStatus
import me.bookk.core.android.AndroidActivityAware
import me.bookk.core.coroutine.DispatcherProvider
import kotlin.coroutines.resume

internal class LauncherContext<Input, Output>(
    activity: ComponentActivity,
    contract: ActivityResultContract<Input, Output>,
) {
    private val launcher = activity.registerForActivityResult(contract) {
        continuation?.resume(it)
        continuation = null
    }
    private var continuation: CancellableContinuation<Output>? = null

    fun launch(input: Input, continuation: CancellableContinuation<Output>) {
        this.continuation = continuation
        launcher.launch(input)
    }
}

internal abstract class AndroidPermissionChecker :
    AndroidActivityAware(),
    PermissionChecker {

    private var singleChecker: LauncherContext<String, Boolean>? = null
    private var multipleChecker: LauncherContext<Array<String>, Map<String, Boolean>>? = null
    private val statusRechecks = PermissionStatusRechecks { status() }

    override fun observeStatus(): Flow<PermissionStatus> {
        return statusRechecks.observe()
    }

    override fun attachActivity(activity: ComponentActivity) {
        super.attachActivity(activity)
        singleChecker = LauncherContext(activity, RequestPermission())
        multipleChecker = LauncherContext(activity, RequestMultiplePermissions())
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        statusRechecks.recheck()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        singleChecker = null
        multipleChecker = null
        super.onDestroy(owner)
    }

    suspend fun check(permission: String): Boolean {
        return withContext(DispatcherProvider.main) {
            suspendCancellableCoroutine { singleChecker?.launch(permission, it) }
        }.also { statusRechecks.recheck() }
    }

    suspend fun check(vararg permissions: String): Map<String, Boolean> {
        return withContext(DispatcherProvider.main) {
            suspendCancellableCoroutine { multipleChecker?.launch(arrayOf(*permissions), it) }
        }.also { statusRechecks.recheck() }
    }
}
