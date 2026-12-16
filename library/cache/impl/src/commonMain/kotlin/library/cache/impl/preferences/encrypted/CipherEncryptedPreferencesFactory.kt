package library.cache.impl.preferences.encrypted

import library.cache.api.Preferences
import library.cache.impl.preferences.PreferenceDataStoreProducer

internal class CipherEncryptedPreferencesFactory(
    private val dataStoreProducer: PreferenceDataStoreProducer,
    private val cipher: PreferenceValueCipher,
) : EncryptedPreferencesFactory {
    override fun create(fileName: String): Preferences {
        return EncryptedPreferences(fileName, dataStoreProducer.produce(fileName), cipher)
    }
}
