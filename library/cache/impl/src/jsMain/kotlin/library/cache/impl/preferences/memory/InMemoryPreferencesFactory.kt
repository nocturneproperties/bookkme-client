package library.cache.impl.preferences.memory

import library.cache.api.Preferences
import library.cache.impl.preferences.encrypted.EncryptedPreferencesFactory
import library.cache.impl.preferences.standard.PreferencesImpl

internal class InMemoryPreferencesFactory(
    private val removeStoredItem: (String) -> Unit,
) : EncryptedPreferencesFactory {
    override fun create(fileName: String): Preferences {
        removeEarlierStoredBucket(fileName)
        return PreferencesImpl(InMemoryPreferencesDataStore())
    }

    private fun removeEarlierStoredBucket(fileName: String) {
        val dataKey = "$fileName.preferences_pb"
        removeStoredItem(dataKey)
        removeStoredItem("datastore_LOCAL_${dataKey}_version")
    }
}
