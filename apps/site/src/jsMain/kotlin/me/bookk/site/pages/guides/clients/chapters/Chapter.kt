package me.bookk.site.pages.guides.clients.chapters

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import me.bookk.site.guides.GuideAudience
import me.bookk.site.guides.GuideChapterPageContent
import me.bookk.site.guides.addChapterPageData

@InitRoute
fun initClientChapterPage(ctx: InitRouteContext) {
    ctx.addChapterPageData(GuideAudience.CLIENTS)
}

@Page("{chapter}")
@Layout(".guides.GuidesLayout")
@Composable
fun ClientChapterPage() {
    GuideChapterPageContent(GuideAudience.CLIENTS)
}
