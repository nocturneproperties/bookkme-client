package me.bookk.core.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation3.runtime.NavEntry
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

class BackStack private constructor(
    initialKeys: List<Any>,
) {

    constructor(root: Any) : this(listOf(root))

    private val stack = mutableStateListOf<Any>().apply { addAll(initialKeys) }

    val keys: List<Any>
        get() = stack.toList()

    fun push(key: Any) {
        stack.add(key)
    }

    fun pop() {
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
        }
    }

    fun popUpTo(key: Any, inclusive: Boolean) {
        val index = stack.lastIndexOf(key)
        if (index < 0) {
            return
        }
        val keep = if (inclusive) index else index + 1
        stack.removeRange(keep.coerceAtLeast(1), stack.size)
    }

    fun reset(root: Any) {
        stack.clear()
        stack.add(root)
    }

    fun popToRoot() {
        stack.removeRange(1, stack.size)
    }

    fun entries(entryProvider: (Any) -> NavEntry<Any>): List<NavEntry<Any>> {
        return stack.mapIndexed { index, key ->
            val entry = entryProvider(key)
            NavEntry(
                key = key,
                contentKey = "$index:${key::class.java.name}:$key",
                metadata = entry.metadata,
            ) { entry.Content() }
        }
    }

    companion object {
        val Saver: Saver<BackStack, Any> = listSaver(
            save = { backStack ->
                backStack.keys.flatMap { listOf(it::class.java.name, it.encode()) }
            },
            restore = { saved ->
                BackStack(saved.chunked(2) { (type, value) -> decode(type, value) })
            },
        )
    }
}

@Composable
fun rememberBackStack(root: Any): BackStack {
    return rememberSaveable(saver = BackStack.Saver) { BackStack(root) }
}

@OptIn(InternalSerializationApi::class)
@Suppress("UNCHECKED_CAST")
private fun Any.encode(): String {
    return Json.encodeToString(this::class.serializer() as KSerializer<Any>, this)
}

@OptIn(InternalSerializationApi::class)
private fun decode(type: String, value: String): Any {
    return Json.decodeFromString(Class.forName(type).kotlin.serializer(), value)
}
