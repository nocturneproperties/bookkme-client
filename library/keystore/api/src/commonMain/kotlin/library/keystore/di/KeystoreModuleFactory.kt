package library.keystore.di

import library.keystore.api.SecretKeyStore

interface KeystoreModuleFactory {
    fun createSecretKeyStore(): SecretKeyStore
}
