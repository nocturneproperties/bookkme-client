package library.cache.impl.preferences

import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import library.cache.impl.preferences.encrypted.EncryptedPreferencesFactory
import library.cache.impl.preferences.standard.PreferencesImpl

internal class PreferenceProviderImpl(
    private val dataStoreProducer: PreferenceDataStoreProducer,
    private val encryptedPreferencesFactory: EncryptedPreferencesFactory,
) : PreferenceProvider {
    override fun get(fileName: String): Preferences {
        return PreferencesImpl(dataStoreProducer.produce(fileName))
    }

    override fun getEncrypted(fileName: String): Preferences {
        return encryptedPreferencesFactory.create(fileName, dataStoreProducer.produce(fileName))
    }
}
