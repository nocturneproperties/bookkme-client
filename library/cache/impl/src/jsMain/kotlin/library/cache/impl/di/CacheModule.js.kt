package library.cache.impl.di

import kotlinx.browser.localStorage
import library.cache.impl.preferences.PreferenceDataStoreProducer
import library.cache.impl.preferences.WebPreferenceDataStoreProducer
import library.cache.impl.preferences.encrypted.EncryptedPreferencesFactory
import library.cache.impl.preferences.memory.InMemoryPreferencesFactory
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual fun preferenceStorageModule(): Module = module {
    singleOf(::WebPreferenceDataStoreProducer) bind PreferenceDataStoreProducer::class
    single<EncryptedPreferencesFactory> {
        InMemoryPreferencesFactory(removeStoredItem = { localStorage.removeItem(it) })
    }
}
