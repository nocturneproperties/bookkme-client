package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.functions.brightness
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.alignSelf
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.borderTop
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.filter
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textDecorationLine
import com.varabyte.kobweb.compose.ui.modifiers.transition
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
import dev.icerock.moko.resources.format
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.themed
import me.bookk.designsystem.theme.webColors
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.AlignSelf
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Nav
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private const val UP_NEXT_HOVER_BRIGHTNESS = 0.92
private const val UP_NEXT_TRANSITION_MS = 150

val GuideNeighboursStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Flex)
        .flexDirection(FlexDirection.Column)
        .gap(0.75.cssRem)
        .padding(top = 1.5.cssRem)
        .borderTop(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colorMode.webColors()))
}

val UpNextLinkVariant = LinkStyle.addVariant {
    val colors = colorMode.webColors()
    val textColor = Modifier.color(ColorToken.OnAction.resolve(colors))
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(1.cssRem)
            .padding(topBottom = 1.25.cssRem, leftRight = 1.5.cssRem)
            .borderRadius(1.cssRem)
            .backgroundColor(ColorToken.ButtonActive.resolve(colors))
            .textDecorationLine(TextDecorationLine.None)
            .transition(Transition.of("filter", UP_NEXT_TRANSITION_MS.ms))
    }
    link { textColor }
    visited { textColor }
    hover {
        textColor
            .textDecorationLine(TextDecorationLine.None)
            .filter(brightness(UP_NEXT_HOVER_BRIGHTNESS))
    }
}

val PreviousGuideLinkVariant = LinkStyle.addVariant {
    val colors = colorMode.webColors()
    val textColor = Modifier.color(ColorToken.SecondaryText.resolve(colors))
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(0.375.cssRem)
            .minHeight(2.75.cssRem)
            .textDecorationLine(TextDecorationLine.None)
    }
    link { textColor }
    visited { textColor }
    hover { Modifier.color(ColorToken.ActionText.resolve(colors)) }
}

@Composable
fun GuideNeighboursNav(neighbours: GuideNeighbours) {
    if (neighbours.next != null || neighbours.previous != null) {
        val label = SiteRes.strings.site_guides_more.desc().localized()
        Nav(
            GuideNeighboursStyle
                .toModifier()
                .attrsModifier { attr("aria-label", label) }
                .toAttrs(),
        ) {
            neighbours.next?.let { UpNextLink(it) }
            neighbours.previous?.let { PreviousGuideLink(it) }
        }
    }
}

@Composable
private fun UpNextLink(guide: Guide) {
    Link(
        WebLocalization.localize(GuideAudience.BUSINESS.pathOf(guide)),
        variant = UpNextLinkVariant,
    ) {
        Column(Modifier.flex("1 1 auto").gap(0.125.cssRem)) {
            Span(
                BodyMediumTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold)
                    .toAttrs(),
            ) { Text(SiteRes.strings.site_guides_up_next.desc().localized()) }
            Span(HeadlineSmallTextStyle.toModifier().toAttrs()) { Text(guide.title.localized()) }
        }
        Box(
            Modifier
                .size(2.75.cssRem)
                .borderRadius(50.percent)
                .backgroundColor(ColorToken.OnAction.themed),
            contentAlignment = Alignment.Center,
        ) {
            TintedIcon(DesignSystem.images.material_chevron_right, ColorToken.ButtonActive)
        }
    }
}

@Composable
private fun PreviousGuideLink(guide: Guide) {
    Link(
        WebLocalization.localize(GuideAudience.BUSINESS.pathOf(guide)),
        Modifier.alignSelf(AlignSelf.FlexStart),
        variant = PreviousGuideLinkVariant,
    ) {
        TintedIcon(DesignSystem.images.material_chevron_left, ColorToken.SecondaryText)
        Span(BodyMediumTextStyle.toModifier().toAttrs()) {
            Text(SiteRes.strings.site_guides_previous.format(guide.title.localized()).localized())
        }
    }
}
