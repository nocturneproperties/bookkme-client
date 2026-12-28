package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.breakpoint.displayIfAtLeast
import com.varabyte.kobweb.silk.style.breakpoint.displayUntil
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.style.until
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.ButtonLink
import me.bookk.designsystem.components.ButtonLinkVariant
import me.bookk.designsystem.components.DividedRow
import me.bookk.designsystem.components.DividedRows
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextLink
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.theme.BandTone
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.secondary
import me.bookk.site.landing.ClosingBand
import me.bookk.site.landing.FeatureItem
import me.bookk.site.landing.LandingBand
import me.bookk.site.landing.LandingPointsStyle
import me.bookk.site.landing.LandingSection
import me.bookk.site.landing.PrivacyPanel
import me.bookk.site.landing.SectionIntro
import me.bookk.site.landing.SplitBand
import me.bookk.site.landing.SplitIntro
import me.bookk.site.landing.Statement
import me.bookk.site.landing.TeamKeyDiagram
import me.bookk.site.landing.clients.BookingDemoPanel
import me.bookk.site.navigation.SiteNavigation
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

val SplitSectionStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(4.cssRem)
        .flexWrap(FlexWrap.Wrap)
}

val RulesPointsStyle = CssStyle {
    until(Breakpoint.MD) {
        Modifier
            .position(Position.Absolute)
            .size(1.px)
            .overflow(Overflow.Hidden)
            .styleModifier { property("clip-path", "inset(50%)") }
    }
}

val SplitMainStyle = CssStyle.base {
    Modifier
        .flexGrow(999)
        .flexShrink(1)
        .flexBasis(34.cssRem)
        .minWidth(0.px)
}

val SplitAsideStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexShrink(1)
        .flexBasis(15.cssRem)
        .minWidth(0.px)
}

val OpinionTextStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexShrink(1)
        .flexBasis(28.cssRem)
        .minWidth(0.px)
        .maxWidth(44.cssRem)
        .gap(0.5.cssRem)
}

val OpinionProofsStyle = CssStyle.base {
    Modifier
        .gap(0.5.cssRem)
        .flexWrap(FlexWrap.Wrap)
}

@Composable
fun StepsSection() {
    SplitBand(
        LandingSection.HOW,
        BandTone.ALTERNATE,
        text = {
            SplitIntro(
                SiteRes.strings.site_how_title.desc(),
                SiteRes.strings.site_how_subtitle.desc(),
            )
            BookingSteps(BusinessContent.steps)
        },
        visual = {
            BookingDemoPanel(it.styleModifier { property("margin-inline", "auto") })
        },
    )
}

@Composable
fun ClientsStatement() {
    Statement(
        SiteRes.strings.site_philosophy_clients_title_start.desc(),
        SiteRes.strings.site_philosophy_clients_title_accent.desc(),
        SiteRes.strings.site_philosophy_clients_description.desc(),
    )
}

@Composable
fun OfflineStatement() {
    Statement(
        SiteRes.strings.site_offline_title_start.desc(),
        SiteRes.strings.site_offline_title_accent.desc(),
        SiteRes.strings.site_offline_description.desc(),
    )
}

@Composable
fun RulesSection() {
    SplitBand(
        LandingSection.RULES,
        BandTone.PLAIN,
        text = {
            SplitIntro(
                SiteRes.strings.site_rules_title.desc(),
                SiteRes.strings.site_rules_subtitle.desc(),
            )
            Column(
                LandingPointsStyle
                    .toModifier()
                    .then(RulesPointsStyle.toModifier()),
            ) {
                BusinessContent.rules.forEach { FeatureItem(it) }
            }
            RulesGuideLink(Modifier.displayIfAtLeast(Breakpoint.MD))
        },
        visual = {
            Column(it.gap(2.cssRem)) {
                RulesPreview()
                RulesGuideLink(Modifier.displayUntil(Breakpoint.MD))
            }
        },
        isVisualFirst = true,
    )
}

@Composable
private fun RulesGuideLink(modifier: Modifier) {
    val guide = SiteNavigation.bookingRulesGuide
    TextLink(
        guide.title,
        WebLocalization.localize(guide.path),
        BodyLargeTextStyle
            .toModifier()
            .active()
            .then(modifier),
    )
}

@Composable
fun FeaturesSection() {
    LandingBand(LandingSection.FEATURES, BandTone.ALTERNATE) {
        FeatureShowcase(
            SiteRes.strings.site_features_title.desc(),
            BusinessContent.features,
        )
    }
}

@Composable
fun AnalyticsSection() {
    SplitBand(
        LandingSection.ANALYTICS,
        BandTone.PLAIN,
        text = {
            SplitIntro(
                SiteRes.strings.site_analytics_title.desc(),
                SiteRes.strings.site_analytics_subtitle.desc(),
            )
            Column(LandingPointsStyle.toModifier()) {
                BusinessContent.analytics.forEach { FeatureItem(it) }
            }
        },
        visual = { AnalyticsPreview(analyticsSample(), it) },
    )
}

@Composable
fun PhilosophySection() {
    LandingBand(LandingSection.PHILOSOPHY) {
        SectionIntro(
            SiteRes.strings.site_philosophy_title.desc(),
            SiteRes.strings.site_philosophy_subtitle.desc(),
        )
        DividedRows {
            BusinessContent.opinions.forEach { OpinionRow(it) }
        }
    }
}

@Composable
private fun OpinionRow(opinion: Opinion) {
    DividedRow {
        Column(OpinionTextStyle.toModifier()) {
            Heading(opinion.title, HeadingLevel.H3, HeadlineSmallTextStyle.toModifier())
            TextBlock(
                opinion.description,
                BodyLargeTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        if (opinion.proofs.isNotEmpty()) {
            Row(OpinionProofsStyle.toModifier()) {
                opinion.proofs.forEach {
                    ButtonLink(it.title, WebLocalization.localize(it.path), ButtonLinkVariant.TONAL)
                }
            }
        }
    }
}

@Composable
fun PrivacySection() {
    PrivacyPanel(
        SiteRes.strings.site_privacy_title.desc(),
        SiteRes.strings.site_privacy_subtitle.desc(),
        BusinessContent.privacy,
    ) {
        TeamKeyDiagram(BusinessContent.keyHolders, it)
    }
}

@Composable
fun LaunchSection() {
    ClosingBand(
        SiteRes.strings.site_stores_coming_soon.desc(),
        SiteRes.strings.site_launch_subtitle.desc(),
    ) {
        ButtonLink(
            SiteRes.strings.site_hero_guides_action.desc(),
            WebLocalization.localize(SiteNavigation.GUIDES_PATH),
            ButtonLinkVariant.FILLED,
        )
        ButtonLink(
            SiteRes.strings.site_guides_contact_link.desc(),
            WebLocalization.localize(SiteNavigation.CONTACT_PATH),
            ButtonLinkVariant.TONAL,
        )
    }
}
