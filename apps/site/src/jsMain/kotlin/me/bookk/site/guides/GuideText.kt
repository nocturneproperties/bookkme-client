package me.bookk.site.guides

data class GuideTextSpan(
    val text: String,
    val isControl: Boolean,
)

object GuideText {
    private const val CONTROL_MARK = "**"

    fun spans(text: String): List<GuideTextSpan> {
        return text
            .split(CONTROL_MARK)
            .mapIndexed { index, part -> GuideTextSpan(part, index % 2 == 1) }
            .filter { it.text.isNotEmpty() }
    }
}
