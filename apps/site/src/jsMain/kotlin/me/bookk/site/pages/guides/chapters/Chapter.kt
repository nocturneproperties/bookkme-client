package me.bookk.site.pages.guides.chapters

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import me.bookk.site.guides.GuideAudience
import me.bookk.site.guides.GuideChapterPageContent
import me.bookk.site.guides.addChapterPageData

@InitRoute
fun initChapterPage(ctx: InitRouteContext) {
    ctx.addChapterPageData(GuideAudience.BUSINESS)
}

@Page("{chapter}")
@Layout(".guides.GuidesLayout")
@Composable
fun ChapterPage() {
    GuideChapterPageContent(GuideAudience.BUSINESS)
}
