package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.rememberPageContext
import me.bookk.site.layout.NotFoundMessage
import me.bookk.site.layout.PageLayoutData

private const val GUIDE_PARAM = "guide"

fun InitRouteContext.addGuidePageData(audience: GuideAudience) {
    val guide = route.dynamicParams[GUIDE_PARAM]?.let { GuideCatalog.findGuide(audience, it) }
    if (guide == null) {
        data.add(PageLayoutData.notFound())
    } else {
        data.add(PageLayoutData(guide.title, guide.summary))
    }
    data.add(GuidesLayoutData(audience, guide))
}

@Composable
fun GuidePageContent(audience: GuideAudience) {
    val slug = rememberPageContext().route.dynamicParams[GUIDE_PARAM]
    val guide = slug?.let { GuideCatalog.findGuide(audience, it) }
    if (guide == null) {
        NotFoundMessage()
    } else {
        GuideArticle(audience, guide)
    }
}
