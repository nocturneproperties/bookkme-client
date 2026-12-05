package me.bookk.site.guides

class GuideNeighbours(
    val previous: Guide?,
    val next: Guide?,
) {
    companion object {
        fun of(chapters: List<GuideChapter>, guide: Guide): GuideNeighbours {
            val guides = chapters.flatMap { it.guides }
            val index = guides.indexOfFirst { it.slug == guide.slug }
            return GuideNeighbours(guides.getOrNull(index - 1), guides.getOrNull(index + 1))
        }
    }
}
