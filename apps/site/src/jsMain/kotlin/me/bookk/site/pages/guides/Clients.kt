package me.bookk.site.pages.guides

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
fun initClientGuidesPage(ctx: InitRouteContext) {
    ctx.data.add(
        PageLayoutData(
            SiteRes.strings.site_guides_clients_title.desc(),
            SiteRes.strings.site_guides_clients_lead.desc(),
        ),
    )
    ctx.data.add(GuidesLayoutData(GuideAudience.CLIENTS, isIndex = true))
}

@Page
@Layout(".guides.GuidesLayout")
@Composable
fun ClientGuidesPage() {
    GuidesIndex(GuideAudience.CLIENTS)
}
