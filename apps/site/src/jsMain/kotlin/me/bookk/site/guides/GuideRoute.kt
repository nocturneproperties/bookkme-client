package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.rememberPageContext
import me.bookk.site.layout.NotFoundMessage
import me.bookk.site.layout.PageLayoutData

private const val GUIDE_PARAM = "guide"

fun InitRouteContext.addGuidePageData() {
    val guide = route.dynamicParams[GUIDE_PARAM]?.let { GuideCatalog.findBusinessGuide(it) }
    if (guide == null) {
        data.add(PageLayoutData.notFound())
    } else {
        data.add(PageLayoutData(guide.title, guide.summary))
    }
    data.add(GuidesLayoutData(GuideAudience.BUSINESS, guide))
}

@Composable
fun BusinessGuidePage() {
    val slug = rememberPageContext().route.dynamicParams[GUIDE_PARAM]
    val guide = slug?.let { GuideCatalog.findBusinessGuide(it) }
    if (guide == null) {
        NotFoundMessage()
    } else {
        GuideArticle(guide)
    }
}
