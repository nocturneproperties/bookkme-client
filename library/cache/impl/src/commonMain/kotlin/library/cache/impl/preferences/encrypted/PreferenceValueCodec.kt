package library.cache.impl.preferences.encrypted

import kotlin.reflect.KClass

internal fun encodePreferenceValue(value: Any): ByteArray {
    return when (value) {
        is ByteArray -> {
            value
        }

        is String, is Boolean, is Int, is Long, is Float, is Double -> {
            value.toString().encodeToByteArray()
        }

        else -> {
            throw UnsupportedOperationException()
        }
    }
}

@Suppress("UNCHECKED_CAST")
internal fun <T : Any> decodePreferenceValue(bytes: ByteArray, cls: KClass<T>): T {
    if (cls == ByteArray::class) return bytes as T

    return decodeText(bytes.decodeToString(), cls) as T
}

private fun decodeText(text: String, cls: KClass<*>): Any {
    return when (cls) {
        String::class -> text
        Boolean::class -> text.toBooleanStrict()
        Int::class -> text.toInt()
        Long::class -> text.toLong()
        Float::class -> text.toFloat()
        Double::class -> text.toDouble()
        else -> throw UnsupportedOperationException()
    }
}
