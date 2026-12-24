package library.cache.impl.preferences.encrypted

import library.cache.api.Preferences

internal fun interface EncryptedPreferencesFactory {
    fun create(fileName: String): Preferences
}
