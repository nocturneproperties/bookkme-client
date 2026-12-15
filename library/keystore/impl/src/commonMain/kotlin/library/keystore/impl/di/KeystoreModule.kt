package library.keystore.impl.di

import library.keystore.di.KeystoreModuleFactory
import org.koin.core.module.Module
import org.koin.dsl.module

fun keystoreModule(): Module {
    return module {
        single { get<KeystoreModuleFactory>().createSecretKeyStore() }
    }
}
