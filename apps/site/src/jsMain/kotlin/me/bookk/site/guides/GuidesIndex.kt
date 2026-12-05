package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.id
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.textDecorationLine
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.LinkStyle
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.addVariant
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.hover
import com.varabyte.kobweb.silk.style.selectors.link
import com.varabyte.kobweb.silk.style.selectors.visited
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.CardCornerRadius
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextLink
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.components.hoverTransition
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.site.navigation.SiteNavigation
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

val GuidesIndexStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(2.5.cssRem)
}

val GuidesIndexHeaderStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .gap(0.75.cssRem)
}

val GuideRowsStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .borderRadius(CardCornerRadius)
        .overflow(Overflow.Hidden)
        .backgroundColor(colorMode.webColors().elevated)
}

val GuideRowLinkVariant = LinkStyle.addVariant {
    val colors = colorMode.webColors()
    val textColor = Modifier.color(ColorToken.PrimaryText.resolve(colors))
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(1.cssRem)
            .padding(topBottom = 1.cssRem, leftRight = 1.25.cssRem)
            .borderBottom(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colors))
            .textDecorationLine(TextDecorationLine.None)
            .hoverTransition("background-color")
    }
    link { textColor }
    visited { textColor }
    hover {
        textColor
            .backgroundColor(ColorToken.Divider.resolve(colors))
            .textDecorationLine(TextDecorationLine.None)
    }
}

@Composable
fun BusinessGuidesIndex() {
    Column(GuidesIndexStyle.toModifier()) {
        IndexHeader()
        GuideCatalog.business.forEach { ChapterGuides(it) }
    }
}

@Composable
fun ClientGuidesIndex() {
    Column(Modifier.gap(0.75.cssRem)) {
        Heading(
            SiteRes.strings.site_guides_clients_title.desc(),
            HeadingLevel.H1,
            HeadlineLargeTextStyle.toModifier(),
        )
        TextBlock(
            SiteRes.strings.site_guides_clients_coming_soon.desc(),
            LeadTextStyle
                .toModifier()
                .secondary(),
        )
        TextLink(
            SiteRes.strings.site_guides_contact_link.desc(),
            WebLocalization.localize(SiteNavigation.CONTACT_PATH),
            BodyLargeTextStyle
                .toModifier()
                .active(),
        )
    }
}

@Composable
private fun IndexHeader() {
    Column(GuidesIndexHeaderStyle.toModifier()) {
        Heading(
            SiteRes.strings.site_guides_title.desc(),
            HeadingLevel.H1,
            HeadlineLargeTextStyle.toModifier(),
        )
        TextBlock(
            SiteRes.strings.site_guides_business_lead.desc(),
            LeadTextStyle
                .toModifier()
                .secondary(),
        )
    }
}

@Composable
private fun ChapterGuides(chapter: GuideChapter) {
    Column(
        GuidesIndexHeaderStyle
            .toModifier()
            .id(chapter.id),
    ) {
        Heading(chapter.title, HeadingLevel.H2, HeadlineSmallTextStyle.toModifier())
        Column(GuideRowsStyle.toModifier()) {
            chapter.guides.forEach { GuideRow(it) }
        }
    }
}

@Composable
private fun GuideRow(guide: Guide) {
    Link(
        WebLocalization.localize(GuideAudience.BUSINESS.pathOf(guide)),
        variant = GuideRowLinkVariant,
    ) {
        Column(Modifier.flex("1 1 auto").gap(0.125.cssRem)) {
            Span(TitleMediumTextStyle.toModifier().toAttrs()) { Text(guide.title.localized()) }
            Span(
                BodyMediumTextStyle
                    .toModifier()
                    .secondary()
                    .toAttrs(),
            ) { Text(guide.summary.localized()) }
        }
        TintedIcon(DesignSystem.images.material_chevron_right, ColorToken.SecondaryText)
    }
}
