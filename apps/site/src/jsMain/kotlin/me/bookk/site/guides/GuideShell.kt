package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.ColumnScope
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderLeft
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.rotate
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textDecorationLine
import com.varabyte.kobweb.compose.ui.modifiers.top
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.LinkStyle
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.addVariant
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.selectors.hover
import com.varabyte.kobweb.silk.style.selectors.link
import com.varabyte.kobweb.silk.style.selectors.visited
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.Disclosure
import me.bookk.designsystem.components.DisclosureCard
import me.bookk.designsystem.components.SegmentedLinkItem
import me.bookk.designsystem.components.SegmentedLinks
import me.bookk.designsystem.components.SegmentedLinksSize
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.components.hoverTransition
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.deg
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Nav
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

val GuideShellStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .flexWrap(FlexWrap.Wrap)
        .alignItems(AlignItems.FlexStart)
        .gap(rowGap = 3.cssRem, columnGap = 3.5.cssRem)
        .padding(top = 2.5.cssRem)
}

val GuideSidebarStyle = CssStyle {
    base {
        Modifier
            .flex("1 1 100%")
            .flexDirection(FlexDirection.Column)
            .gap(1.cssRem)
    }
    Breakpoint.LG {
        Modifier
            .flex("1 1 14rem")
            .gap(1.25.cssRem)
            .maxWidth(17.5.cssRem)
            .position(Position.Sticky)
            .top(5.cssRem)
    }
}

val GuideChaptersMenuStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Block)
            .margin(top = 0.75.cssRem)
    }
    Breakpoint.LG { Modifier.display(DisplayStyle.None) }
}

val GuideChaptersNavStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.None)
            .margin(top = 0.75.cssRem)
    }
    Breakpoint.LG { Modifier.display(DisplayStyle.Block) }
}

val GuideMainStyle = CssStyle.base {
    Modifier
        .flex("999 1 34rem")
        .alignItems(AlignItems.Stretch)
        .minWidth(0.px)
        .maxWidth(45.cssRem)
        .gap(2.cssRem)
}

val GuideChapterListStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(0.125.cssRem)
}

val GuideChapterStyle = CssStyle {
    cssRule("[open] > summary .$GUIDE_CHAPTER_CHEVRON_CLASS") { Modifier.rotate(90.deg) }
}

val GuideChapterSummaryStyle = CssStyle {
    base {
        Modifier
            .padding(topBottom = 0.5.cssRem, leftRight = 0.75.cssRem)
            .borderRadius(0.5.cssRem)
            .cursor(Cursor.Pointer)
            .fontWeight(FontWeight.SemiBold)
            .styleModifier { property("list-style", "none") }
            .hoverTransition("background-color")
    }
    cssRule("::-webkit-details-marker") { Modifier.display(DisplayStyle.None) }
    hover { Modifier.backgroundColor(ColorToken.Elevated.resolve(colorMode.webColors())) }
}

val GuideChapterSummaryRowStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .alignItems(AlignItems.Center)
        .gap(0.5.cssRem)
}

val GuideChapterChevronStyle = CssStyle.base {
    Modifier
        .size(1.25.cssRem)
        .transition(Transition.of("rotate", 150.ms))
}

private const val GUIDE_CHAPTER_CHEVRON_CLASS = "bookkme-guide-chapter-chevron"

val GuideChapterGuidesStyle = CssStyle.base {
    Modifier
        .gap(0.125.cssRem)
        .alignItems(AlignItems.Stretch)
        .margin(left = 0.75.cssRem, bottom = 0.375.cssRem)
        .padding(left = 0.75.cssRem)
        .borderLeft(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colorMode.webColors()))
}

val GuideNavLinkVariant = LinkStyle.addVariant {
    val colors = colorMode.webColors()
    val textColor = Modifier.color(ColorToken.PrimaryText.resolve(colors))
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .justifyContent(JustifyContent.SpaceBetween)
            .gap(0.75.cssRem)
            .padding(topBottom = 0.5.cssRem, leftRight = 0.75.cssRem)
            .borderRadius(0.5.cssRem)
            .textDecorationLine(TextDecorationLine.None)
            .hoverTransition("background-color")
    }
    link { textColor }
    visited { textColor }
    hover {
        textColor
            .backgroundColor(ColorToken.Elevated.resolve(colors))
            .textDecorationLine(TextDecorationLine.None)
    }
}

val CurrentGuideNavLinkVariant = LinkStyle.addVariant {
    val colors = colorMode.webColors()
    val current = Modifier
        .color(ColorToken.PrimaryText.resolve(colors))
        .backgroundColor(ColorToken.Elevated.resolve(colors))
        .textDecorationLine(TextDecorationLine.None)
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .padding(topBottom = 0.5.cssRem, leftRight = 0.75.cssRem)
            .borderRadius(0.5.cssRem)
            .fontWeight(FontWeight.SemiBold)
    }
    link { current }
    visited { current }
    hover { current }
}

@Composable
fun GuideShell(
    audience: GuideAudience,
    currentGuide: Guide?,
    content: @Composable ColumnScope.() -> Unit,
) {
    Row(GuideShellStyle.toModifier()) {
        GuideSidebar(audience, currentGuide)
        Column(GuideMainStyle.toModifier(), content = content)
    }
}

@Composable
private fun GuideSidebar(audience: GuideAudience, currentGuide: Guide?) {
    Div(
        GuideSidebarStyle
            .toModifier()
            .then(BodyLargeTextStyle.toModifier())
            .toAttrs(),
    ) {
        AudienceSwitch(audience)
        TextBlock(
            audience.description(),
            BodyMediumTextStyle
                .toModifier()
                .margin(top = 1.cssRem)
                .padding(leftRight = 0.75.cssRem)
                .secondary(),
        )
        Div(GuideChaptersMenuStyle.toModifier().toAttrs()) {
            DisclosureCard(
                summary = { Text(SiteRes.strings.site_guides_all.desc().localized()) },
            ) {
                ChaptersNav(audience, currentGuide)
            }
        }
        Div(GuideChaptersNavStyle.toModifier().toAttrs()) {
            ChaptersNav(audience, currentGuide)
        }
    }
}

@Composable
private fun ChaptersNav(audience: GuideAudience, currentGuide: Guide?) {
    val label = SiteRes.strings.site_guides_title.desc().localized()
    Nav(
        Modifier
            .attrsModifier { attr("aria-label", label) }
            .toAttrs(),
    ) {
        Column(GuideChapterListStyle.toModifier()) {
            GuideCatalog.chapters(audience).forEach { chapter ->
                ChapterLinks(audience, chapter, currentGuide)
            }
        }
    }
}

@Composable
private fun AudienceSwitch(audience: GuideAudience) {
    SegmentedLinks(
        SiteRes.strings.site_guides_audience.desc(),
        GuideAudience.entries.map {
            SegmentedLinkItem(
                it.title(),
                WebLocalization.localize(it.path),
                it == audience,
                it.icon(),
            )
        },
        size = SegmentedLinksSize.REGULAR,
    )
}

@Composable
private fun ChapterLinks(audience: GuideAudience, chapter: GuideChapter, currentGuide: Guide?) {
    Disclosure(
        isInitiallyOpen = chapter.contains(currentGuide),
        modifier = GuideChapterStyle.toModifier(),
        summaryModifier = GuideChapterSummaryStyle.toModifier(),
        summary = { ChapterSummary(chapter) },
    ) {
        Column(GuideChapterGuidesStyle.toModifier()) {
            chapter.guides.forEach { GuideLink(audience, it, it.slug == currentGuide?.slug) }
        }
    }
}

@Composable
private fun ChapterSummary(chapter: GuideChapter) {
    Row(GuideChapterSummaryRowStyle.toModifier()) {
        Span(Modifier.flex("1 1 auto").toAttrs()) { Text(chapter.title.localized()) }
        Span(
            Modifier
                .fontWeight(FontWeight.Normal)
                .secondary()
                .toAttrs(),
        ) { Text(chapter.guides.size.toString()) }
        TintedIcon(
            DesignSystem.images.material_chevron_right,
            ColorToken.SecondaryText,
            GuideChapterChevronStyle
                .toModifier()
                .attrsModifier { classes(GUIDE_CHAPTER_CHEVRON_CLASS) },
        )
    }
}

@Composable
private fun GuideLink(audience: GuideAudience, guide: Guide, isCurrent: Boolean) {
    val current = if (isCurrent) {
        Modifier.attrsModifier { attr("aria-current", "page") }
    } else {
        Modifier
    }
    Link(
        WebLocalization.localize(audience.pathOf(guide)),
        guide.title.localized(),
        current.then(BodyMediumTextStyle.toModifier()),
        variant = if (isCurrent) CurrentGuideNavLinkVariant else GuideNavLinkVariant,
    )
}

private fun GuideAudience.title(): StringDesc {
    return when (this) {
        GuideAudience.BUSINESS -> SiteRes.strings.site_guides_business.desc()
        GuideAudience.CLIENTS -> SiteRes.strings.site_guides_clients.desc()
    }
}

private fun GuideAudience.icon(): ImageResource {
    return when (this) {
        GuideAudience.BUSINESS -> SiteRes.images.material_business
        GuideAudience.CLIENTS -> SiteRes.images.material_person
    }
}

private fun GuideAudience.description(): StringDesc {
    return when (this) {
        GuideAudience.BUSINESS -> SiteRes.strings.site_guides_business_description.desc()
        GuideAudience.CLIENTS -> SiteRes.strings.site_guides_clients_description.desc()
    }
}
