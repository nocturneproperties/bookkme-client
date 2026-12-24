package me.bookk.site.pages

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import dev.icerock.moko.resources.desc.desc
import me.bookk.site.guides.GuideAudience
import me.bookk.site.guides.GuidesIndex
import me.bookk.site.guides.GuidesLayoutData
import me.bookk.site.layout.PageLayoutData
import me.bookk.site.resources.SiteRes

@InitRoute
fun initGuidesPage(ctx: InitRouteContext) {
    ctx.data.add(
        PageLayoutData(
            SiteRes.strings.site_guides_title.desc(),
            SiteRes.strings.site_guides_description.desc(),
        ),
    )
    ctx.data.add(GuidesLayoutData(GuideAudience.BUSINESS, isIndex = true))
}

@Page
@Layout(".guides.GuidesLayout")
@Composable
fun GuidesPage() {
    GuidesIndex(GuideAudience.BUSINESS)
}
