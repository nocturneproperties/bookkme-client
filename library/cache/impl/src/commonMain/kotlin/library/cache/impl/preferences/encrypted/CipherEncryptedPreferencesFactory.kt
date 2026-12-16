package library.cache.impl.preferences.encrypted

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import library.cache.api.Preferences as AppPreferences

internal class CipherEncryptedPreferencesFactory(
    private val cipher: PreferenceValueCipher,
) : EncryptedPreferencesFactory {
    override fun create(fileName: String, dataStore: DataStore<Preferences>): AppPreferences {
        return EncryptedPreferences(fileName, dataStore, cipher)
    }
}
