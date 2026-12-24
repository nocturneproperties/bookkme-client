package me.bookk.designsystem.resources

import dev.icerock.moko.resources.provider.JsStringProvider

class WebStrings(
    private val fallback: String,
    private val languages: Map<String, String>,
) {
    private val tables = mutableMapOf<String, StringTable>()
    private val fallbackTable by lazy { StringTable(fallback) }

    fun provider(): JsStringProvider {
        return JsStringProvider { id, locale ->
            locale?.let(::table)?.get(id)
                ?: fallbackTable.get(id)
                ?: error("$id string resource not found")
        }
    }

    private fun table(language: String): StringTable? {
        val json = languages[language] ?: return null
        return tables.getOrPut(language) { StringTable(json) }
    }
}

private class StringTable(
    json: String,
) {
    private val values: dynamic = JSON.parse(json)

    fun get(id: String): String? {
        return values[id] as? String
    }
}
