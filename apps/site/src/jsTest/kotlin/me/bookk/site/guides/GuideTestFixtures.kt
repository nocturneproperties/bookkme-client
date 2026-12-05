package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc

internal fun stubGuide(slug: String): Guide {
    return Guide(
        slug = slug,
        title = slug.desc(),
        summary = "summary".desc(),
        location = GuideLocation(TabStep(AppTab.DASHBOARD, "tab".desc()), emptyList(), null),
        beforeYouStart = "before".desc(),
        steps = listOf("step".desc()),
        goodToKnow = emptyList(),
        problems = emptyList(),
    )
}

internal fun stubChapter(vararg guides: Guide): GuideChapter {
    return GuideChapter("chapter", "chapter".desc(), guides.toList())
}
