package library.encryption.impl

import android.content.Context
import library.encryption.api.AuthenticatedCipher
import library.encryption.api.SecretKeyStore
import library.encryption.di.EncryptionModuleFactory
import okio.FileSystem
import okio.Path.Companion.toOkioPath

class AndroidEncryptionModuleFactory(
    private val context: Context,
) : EncryptionModuleFactory {

    override fun createSecretKeyStore(): SecretKeyStore {
        return AndroidSecretKeyStore(
            directory = context.noBackupFilesDir.toOkioPath() / KEYSTORE_DIRECTORY,
            fileSystem = FileSystem.SYSTEM,
            wrapping = AndroidKeystoreWrapping(),
        )
    }

    override fun createAuthenticatedCipher(): AuthenticatedCipher {
        return AesGcmCipher()
    }

    private companion object {
        const val KEYSTORE_DIRECTORY = "keystore"
    }
}
