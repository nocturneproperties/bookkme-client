package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

internal fun stubGuide(slug: String, vararg steps: GuideStep): Guide {
    return Guide(
        slug = slug,
        title = slug.desc(),
        summary = "summary".desc(),
        beforeYouStart = "before".desc(),
        steps = steps.toList().ifEmpty { listOf(GuideStep("step".desc())) },
        goodToKnow = emptyList(),
        problems = emptyList(),
    )
}

internal fun stubChapter(vararg guides: Guide, id: String = "chapter"): GuideChapter {
    return GuideChapter(
        id = id,
        title = id.desc(),
        description = "description".desc(),
        icon = SiteRes.images.material_rocket_launch,
        guides = guides.toList(),
    )
}
