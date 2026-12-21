package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.DisclosureCard
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.InfoNote
import me.bookk.designsystem.components.NumberedSteps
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
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Article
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
            GuideWhere(audience, guide.location)
            BeforeYouStart(audience, guide)
            GuideSection(SiteRes.strings.site_guides_steps.desc()) {
                NumberedSteps(guide.steps) { step ->
                    Span(BodyLargeTextStyle.toModifier().toAttrs()) { GuideRichSpans(step) }
                }
            }
            GoodToKnow(guide.goodToKnow)
            Problems(guide.problems)
            GuideNeighboursNav(
                audience,
                GuideNeighbours.of(GuideCatalog.chapters(audience), guide),
            )
        }
    }
}

@Composable
private fun GuideHeader(audience: GuideAudience, guide: Guide) {
    Column(GuideHeaderStyle.toModifier()) {
        Breadcrumb(audience, GuideCatalog.chapterOf(audience, guide))
        Heading(guide.title, HeadingLevel.H1, HeadlineLargeTextStyle.toModifier())
        TextBlock(
            guide.summary,
            GuideSummaryStyle
                .toModifier()
                .secondary(),
        )
    }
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
                WebLocalization.localize("${audience.path}#${it.id}"),
            )
        }
    }
}

@Composable
private fun BeforeYouStart(audience: GuideAudience, guide: Guide) {
    val text = guide.beforeYouStart
    val guides = GuideCatalog.publishedGuides(audience, guide.beforeYouStartGuides)
    if (text != null || guides.isNotEmpty()) {
        AppCard {
            TextBlock(
                SiteRes.strings.site_guides_before.desc(),
                BodyMediumTextStyle
                    .toModifier()
                    .secondary(),
            )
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

@Composable
private fun GuideSection(title: StringDesc, content: @Composable () -> Unit) {
    Column(GuideSectionStyle.toModifier()) {
        Heading(title, HeadingLevel.H2, HeadlineSmallTextStyle.toModifier())
        content()
    }
}

@Composable
private fun GoodToKnow(tips: List<StringDesc>) {
    if (tips.isNotEmpty()) {
        GuideSection(SiteRes.strings.site_guides_good_to_know.desc()) {
            InfoNote {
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
private fun Problems(problems: List<GuideProblem>) {
    if (problems.isNotEmpty()) {
        GuideSection(SiteRes.strings.site_guides_problems.desc()) {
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
