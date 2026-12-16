package library.encryption.impl.di

import library.encryption.di.EncryptionModuleFactory
import org.koin.core.module.Module
import org.koin.dsl.module

fun encryptionModule(): Module {
    return module {
        single { get<EncryptionModuleFactory>().createSecretKeyStore() }
        single { get<EncryptionModuleFactory>().createAuthenticatedCipher() }
    }
}
