package me.bookk.site.pages.guides.clients

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import me.bookk.site.guides.GuideAudience
import me.bookk.site.guides.GuidePageContent
import me.bookk.site.guides.addGuidePageData

@InitRoute
fun initClientGuidePage(ctx: InitRouteContext) {
    ctx.addGuidePageData(GuideAudience.CLIENTS)
}

@Page("{guide}")
@Layout(".guides.GuidesLayout")
@Composable
fun ClientGuidePage() {
    GuidePageContent(GuideAudience.CLIENTS)
}
