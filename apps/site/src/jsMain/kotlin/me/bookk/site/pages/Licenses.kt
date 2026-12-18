package me.bookk.site.pages

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import dev.icerock.moko.resources.desc.desc
import me.bookk.site.layout.PageLayoutData
import me.bookk.site.licenses.OpenSourceLicensesContent
import me.bookk.site.licenses.publishedOpenSourceLicenses
import me.bookk.site.resources.SiteRes

@InitRoute
fun initLicensesPage(ctx: InitRouteContext) {
    ctx.data.add(
        PageLayoutData(
            SiteRes.strings.site_licenses_title.desc(),
            SiteRes.strings.site_licenses_description.desc(),
        ),
    )
}

@Page
@Layout(".layout.PageLayout")
@Composable
fun LicensesPage() {
    OpenSourceLicensesContent(publishedOpenSourceLicenses)
}
