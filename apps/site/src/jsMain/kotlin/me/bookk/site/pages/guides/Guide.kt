package me.bookk.site.pages.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import me.bookk.site.guides.BusinessGuidePage
import me.bookk.site.guides.addGuidePageData

@InitRoute
fun initGuidePage(ctx: InitRouteContext) {
    ctx.addGuidePageData()
}

@Page("{guide}")
@Layout(".guides.GuidesLayout")
@Composable
fun GuidePage() {
    BusinessGuidePage()
}
