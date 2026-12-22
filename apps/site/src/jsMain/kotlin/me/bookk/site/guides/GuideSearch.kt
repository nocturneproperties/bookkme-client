package me.bookk.site.guides

import dev.icerock.moko.resources.desc.StringDesc

object GuideSearch {
    private val WORD_SEPARATOR = Regex("\\s+")

    fun find(guides: List<Guide>, query: String, text: (StringDesc) -> String): List<Guide> {
        val words = query.lowercase().split(WORD_SEPARATOR).filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()

        val (byTitle, bySummary) = guides
            .filter { words.containedIn(text(it.title), text(it.summary)) }
            .partition { words.containedIn(text(it.title)) }
        return byTitle + bySummary
    }

    private fun List<String>.containedIn(vararg texts: String): Boolean {
        val searched = texts.joinToString(" ").lowercase()
        return all { it in searched }
    }
}
