package me.bookk.site.pages.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import me.bookk.site.guides.GuideAudience
import me.bookk.site.guides.GuidePageContent
import me.bookk.site.guides.addGuidePageData

@InitRoute
fun initGuidePage(ctx: InitRouteContext) {
    ctx.addGuidePageData(GuideAudience.BUSINESS)
}

@Page("{guide}")
@Layout(".guides.GuidesLayout")
@Composable
fun GuidePage() {
    GuidePageContent(GuideAudience.BUSINESS)
}
