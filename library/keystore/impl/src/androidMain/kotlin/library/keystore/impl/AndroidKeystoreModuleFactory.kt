package library.keystore.impl

import android.content.Context
import library.keystore.api.SecretKeyStore
import library.keystore.di.KeystoreModuleFactory
import okio.FileSystem
import okio.Path.Companion.toOkioPath

class AndroidKeystoreModuleFactory(
    private val context: Context,
) : KeystoreModuleFactory {

    override fun createSecretKeyStore(): SecretKeyStore {
        return AndroidSecretKeyStore(
            directory = context.noBackupFilesDir.toOkioPath() / KEYSTORE_DIRECTORY,
            fileSystem = FileSystem.SYSTEM,
            wrapping = AndroidKeystoreWrapping(),
        )
    }

    private companion object {
        const val KEYSTORE_DIRECTORY = "keystore"
    }
}
