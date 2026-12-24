package library.encryption.di

import library.encryption.api.AuthenticatedCipher
import library.encryption.api.SecretKeyStore

interface EncryptionModuleFactory {
    fun createSecretKeyStore(): SecretKeyStore

    fun createAuthenticatedCipher(): AuthenticatedCipher
}
