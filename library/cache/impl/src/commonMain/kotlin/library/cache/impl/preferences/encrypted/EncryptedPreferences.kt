package library.cache.impl.preferences.encrypted

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.reflect.KClass
import library.cache.api.Preferences as AppPreferences

internal class EncryptedPreferences(
    private val fileName: String,
    private val dataStore: DataStore<Preferences>,
    private val cipher: PreferenceValueCipher,
) : AppPreferences {

    override suspend fun <T : Any> get(key: AppPreferences.Key<T>, cls: KClass<T>): T? {
        return getFlow(key, cls).first()
    }

    override fun <T : Any> getFlow(key: AppPreferences.Key<T>, cls: KClass<T>): Flow<T?> {
        return dataStore.data.map { open(it[sealedKey(key.name)], key.name, cls) }
    }

    override suspend fun <T : Any> set(key: AppPreferences.Key<T>, value: T?, cls: KClass<T>) {
        setAll(listOf(AppPreferences.Entry(key, value, cls)))
    }

    override suspend fun setAll(entries: List<AppPreferences.Entry<*>>) {
        dataStore.edit { prefs -> entries.forEach { prefs.write(it) } }
    }

    override suspend fun <T : Any> remove(key: AppPreferences.Key<T>, cls: KClass<T>) {
        dataStore.edit { it.remove(sealedKey(key.name)) }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private suspend fun <T : Any> open(sealed: ByteArray?, name: String, cls: KClass<T>): T? {
        if (sealed == null) return null

        val plaintext = cipher.open(sealed, associatedData(name)) ?: return null
        return decodePreferenceValue(plaintext, cls)
    }

    private suspend fun <T : Any> MutablePreferences.write(entry: AppPreferences.Entry<T>) {
        val name = entry.key.name
        val value = entry.value
        if (value == null) {
            remove(sealedKey(name))
        } else {
            this[sealedKey(name)] = cipher.seal(encodePreferenceValue(value), associatedData(name))
        }
    }

    private fun sealedKey(name: String): Preferences.Key<ByteArray> {
        return byteArrayPreferencesKey("$name$SEALED_KEY_SUFFIX")
    }

    private fun associatedData(name: String): ByteArray {
        return "$fileName/$name".encodeToByteArray()
    }

    private companion object {
        const val SEALED_KEY_SUFFIX = "_encrypted"
    }
}
