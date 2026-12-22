package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.alignSelf
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.ButtonLink
import me.bookk.designsystem.components.ButtonLinkVariant
import me.bookk.designsystem.components.DisclosureCard
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextLink
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.primary
import me.bookk.designsystem.theme.secondary
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul

val GuideArticleStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(2.cssRem)
}

val GuideHeaderStyle = CssStyle.base {
    Modifier
        .gap(0.75.cssRem)
        .alignItems(AlignItems.FlexStart)
}

val GuideSummaryStyle = CssStyle {
    base {
        Modifier
            .fontSize(1.0625.cssRem)
            .lineHeight(1.45)
            .margin(0.px)
    }
    Breakpoint.MD { Modifier.fontSize(1.15.cssRem) }
}

val GuideHeaderRowStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.FlexEnd)
        .gap(1.5.cssRem)
}

val GuideHeaderAllGuidesStyle = CssStyle {
    base { Modifier.display(DisplayStyle.None) }
    Breakpoint.LG { Modifier.display(DisplayStyle.LegacyInlineFlex) }
}

val GuideFooterAllGuidesStyle = CssStyle {
    base { Modifier.alignSelf(AlignSelf.FlexStart) }
    Breakpoint.LG { Modifier.display(DisplayStyle.None) }
}

val GuideBodyStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Grid)
            .gap(rowGap = 1.75.cssRem, columnGap = 1.75.cssRem)
            .styleModifier { property("grid-template-columns", "minmax(0, 1fr)") }
    }
    Breakpoint.LG {
        Modifier
            .gap(rowGap = 1.25.cssRem, columnGap = 1.75.cssRem)
            .styleModifier {
                property("grid-template-columns", "minmax(0, 1fr) 20rem")
                property("grid-template-rows", "auto auto auto 1fr")
                property(
                    "grid-template-areas",
                    "\"steps before\" \"steps tips\" \"steps problems\" \"steps .\" \"next .\"",
                )
                property("align-items", "start")
            }
    }
}

val GuideStepsAreaStyle = CssStyle {
    Breakpoint.LG { Modifier.styleModifier { property("grid-area", "steps") } }
}

val GuideBeforeAreaStyle = CssStyle {
    Breakpoint.LG { Modifier.styleModifier { property("grid-area", "before") } }
}

val GuideTipsAreaStyle = CssStyle {
    Breakpoint.LG { Modifier.styleModifier { property("grid-area", "tips") } }
}

val GuideProblemsAreaStyle = CssStyle {
    Breakpoint.LG { Modifier.styleModifier { property("grid-area", "problems") } }
}

val GuideNextAreaStyle = CssStyle {
    Breakpoint.LG { Modifier.styleModifier { property("grid-area", "next") } }
}

val GuideStepsHeadingStyle = CssStyle {
    Breakpoint.LG { Modifier.display(DisplayStyle.None) }
}

val GuideSectionStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(0.75.cssRem)
}

val GuideTipsStyle = CssStyle.base {
    Modifier
        .margin(0.px)
        .padding(left = 1.125.cssRem)
}

@Composable
fun GuideArticle(audience: GuideAudience, guide: Guide) {
    Article {
        Column(GuideArticleStyle.toModifier()) {
            GuideHeader(audience, guide)
            Div(GuideBodyStyle.toModifier().toAttrs()) {
                BeforeYouStart(audience, guide, GuideBeforeAreaStyle.toModifier())
                GuideSection(
                    SiteRes.strings.site_guides_steps.desc(),
                    GuideStepsAreaStyle.toModifier(),
                    GuideStepsHeadingStyle.toModifier(),
                ) {
                    GuideSteps(audience, guide.steps)
                }
                GoodToKnow(guide.goodToKnow, GuideTipsAreaStyle.toModifier())
                Problems(guide.problems, GuideProblemsAreaStyle.toModifier())
                Div(GuideNextAreaStyle.toModifier().toAttrs()) {
                    GuideNeighboursNav(
                        audience,
                        GuideNeighbours.of(GuideCatalog.chapters(audience), guide),
                    )
                }
            }
            AllGuidesLink(audience, GuideFooterAllGuidesStyle.toModifier())
        }
    }
}

@Composable
private fun GuideHeader(audience: GuideAudience, guide: Guide) {
    Row(GuideHeaderRowStyle.toModifier()) {
        Column(
            GuideHeaderStyle
                .toModifier()
                .flex("1 1 auto"),
        ) {
            Breadcrumb(audience, GuideCatalog.chapterOf(audience, guide))
            Heading(guide.title, HeadingLevel.H1, HeadlineLargeTextStyle.toModifier())
            GuideRichText(
                guide.summary,
                GuideSummaryStyle
                    .toModifier()
                    .secondary(),
            )
        }
        AllGuidesLink(audience, GuideHeaderAllGuidesStyle.toModifier())
    }
}

@Composable
private fun AllGuidesLink(audience: GuideAudience, modifier: Modifier) {
    ButtonLink(
        SiteRes.strings.site_guides_all.desc(),
        WebLocalization.localize(audience.path),
        ButtonLinkVariant.TONAL,
        modifier.flexShrink(0),
    )
}

@Composable
private fun Breadcrumb(audience: GuideAudience, chapter: GuideChapter?) {
    Row(
        BodyMediumTextStyle
            .toModifier()
            .gap(0.375.cssRem)
            .flexWrap(FlexWrap.Wrap)
            .secondary(),
    ) {
        TextLink(
            audience.indexTitle(),
            WebLocalization.localize(audience.path),
        )
        chapter?.let {
            Span { Text("/") }
            TextLink(
                it.title,
                WebLocalization.localize(audience.pathOf(it)),
            )
        }
    }
}

@Composable
private fun BeforeYouStart(audience: GuideAudience, guide: Guide, modifier: Modifier) {
    val text = guide.beforeYouStart
    val guides = GuideCatalog.publishedGuides(audience, guide.beforeYouStartGuides)
    if (text != null || guides.isNotEmpty()) {
        GuideSection(SiteRes.strings.site_guides_before.desc(), modifier) {
            AppCard {
                text?.let { GuideRichText(it, BodyLargeTextStyle.toModifier()) }
                guides.forEach {
                    TextLink(
                        it.title,
                        WebLocalization.localize(audience.pathOf(it)),
                        BodyLargeTextStyle
                            .toModifier()
                            .active(),
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideSection(
    title: StringDesc,
    modifier: Modifier,
    headingModifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        GuideSectionStyle
            .toModifier()
            .then(modifier),
    ) {
        Heading(
            title,
            HeadingLevel.H2,
            HeadlineSmallTextStyle
                .toModifier()
                .then(headingModifier),
        )
        content()
    }
}

@Composable
private fun GoodToKnow(tips: List<StringDesc>, modifier: Modifier) {
    if (tips.isNotEmpty()) {
        GuideSection(SiteRes.strings.site_guides_good_to_know.desc(), modifier) {
            AppCard {
                Ul(
                    GuideTipsStyle
                        .toModifier()
                        .then(BodyLargeTextStyle.toModifier())
                        .primary()
                        .toAttrs(),
                ) {
                    tips.forEach { tip -> Li { GuideRichSpans(tip) } }
                }
            }
        }
    }
}

@Composable
private fun Problems(problems: List<GuideProblem>, modifier: Modifier) {
    if (problems.isNotEmpty()) {
        GuideSection(SiteRes.strings.site_guides_problems.desc(), modifier) {
            TextBlock(
                SiteRes.strings.site_guides_problems_hint.desc(),
                BodyLargeTextStyle
                    .toModifier()
                    .secondary(),
            )
            DisclosureCard(
                problems,
                summary = { Text(it.message.localized()) },
                details = { GuideRichSpans(it.fix) },
            )
        }
    }
}
