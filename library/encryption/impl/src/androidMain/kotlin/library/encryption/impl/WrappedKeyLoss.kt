package library.encryption.impl

import android.os.Build
import java.security.InvalidKeyException
import java.security.ProviderException
import java.security.UnrecoverableKeyException
import javax.crypto.AEADBadTagException
import android.security.KeyStoreException as AndroidKeyStoreException

internal fun Exception.meansWrappedKeyLost(): Boolean {
    return when (this) {
        is UnrecoverableKeyException, is AEADBadTagException -> true
        is InvalidKeyException -> isTransientKeystoreFailure() != true
        is ProviderException -> isTransientKeystoreFailure() == false
        else -> false
    }
}

private fun Exception.isTransientKeystoreFailure(): Boolean? {
    val failure = cause as? AndroidKeyStoreException ?: return null
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null

    return failure.isTransientFailure
}
