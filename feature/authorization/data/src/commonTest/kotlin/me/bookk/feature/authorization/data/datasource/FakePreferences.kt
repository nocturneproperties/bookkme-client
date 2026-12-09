package me.bookk.feature.authorization.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import library.cache.api.Preferences
import kotlin.reflect.KClass
import kotlin.reflect.safeCast

internal class FakePreferences(
    private val writesBeforeCrash: Int = Int.MAX_VALUE,
) : Preferences {
    private val values = MutableStateFlow<Map<String, Any>>(emptyMap())
    private var writes = 0

    override suspend fun <T : Any> get(key: Preferences.Key<T>, cls: KClass<T>): T? {
        return cls.safeCast(values.value[key.name])
    }

    override fun <T : Any> getFlow(key: Preferences.Key<T>, cls: KClass<T>): Flow<T?> {
        return values.map { cls.safeCast(it[key.name]) }
    }

    override suspend fun <T : Any> set(key: Preferences.Key<T>, value: T?, cls: KClass<T>) {
        countWrite()
        values.value = values.value.with(key.name, value)
    }

    override suspend fun setAll(entries: List<Preferences.Entry<*>>) {
        countWrite()
        values.value =
            entries.fold(values.value) { stored, entry -> stored.with(entry.key.name, entry.value) }
    }

    private fun countWrite() {
        if (writes >= writesBeforeCrash) throw IllegalStateException("The app was killed")
        writes++
    }

    private fun Map<String, Any>.with(name: String, value: Any?): Map<String, Any> {
        return if (value == null) this - name else this + (name to value)
    }

    override suspend fun <T : Any> remove(key: Preferences.Key<T>, cls: KClass<T>) {
        values.value = values.value - key.name
    }

    override suspend fun clear() {
        values.value = emptyMap()
    }
}
