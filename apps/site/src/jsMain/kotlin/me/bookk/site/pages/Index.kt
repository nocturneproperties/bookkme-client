package me.bookk.site.pages

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import dev.icerock.moko.resources.desc.desc
import me.bookk.site.landing.CenteredHero
import me.bookk.site.landing.StagedSections
import me.bookk.site.landing.business.AnalyticsSection
import me.bookk.site.landing.business.ClientsStatement
import me.bookk.site.landing.business.FeaturesSection
import me.bookk.site.landing.business.LaunchSection
import me.bookk.site.landing.business.OfflineStatement
import me.bookk.site.landing.business.PhilosophySection
import me.bookk.site.landing.business.PrivacySection
import me.bookk.site.landing.business.RulesSection
import me.bookk.site.landing.business.StepsSection
import me.bookk.site.landing.business.TryLinkField
import me.bookk.site.layout.PageLayoutData
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.cssRem

@InitRoute
fun initHomePage(ctx: InitRouteContext) {
    ctx.data.add(PageLayoutData(SiteRes.strings.site_page_title.desc(), isFullWidth = true))
}

@Page
@Layout(".layout.PageLayout")
@Composable
fun HomePage() {
    StagedSections(
        {
            CenteredHero(
                SiteRes.strings.site_headline.desc(),
                SiteRes.strings.site_subheadline.desc(),
                headlineMaxWidth = 64.cssRem,
            ) {
                TryLinkField()
            }
        },
        { StepsSection() },
        { ClientsStatement() },
        { RulesSection() },
        { FeaturesSection() },
        { AnalyticsSection() },
        { OfflineStatement() },
        { PhilosophySection() },
        { PrivacySection() },
        { LaunchSection() },
    )
}
