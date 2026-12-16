package library.cache.impl.preferences.encrypted

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import library.cache.api.Preferences as AppPreferences

internal fun interface EncryptedPreferencesFactory {
    fun create(fileName: String, dataStore: DataStore<Preferences>): AppPreferences
}
