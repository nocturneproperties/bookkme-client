package me.bookk.site.guides

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.borderTop
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.left
import com.varabyte.kobweb.compose.ui.modifiers.listStyle
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.pointerEvents
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textDecorationLine
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.components.forms.FilledInputVariant
import com.varabyte.kobweb.silk.components.forms.Input
import com.varabyte.kobweb.silk.components.forms.InputVars
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.LinkStyle
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.addVariant
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.common.PlaceholderColor
import com.varabyte.kobweb.silk.style.selectors.hover
import com.varabyte.kobweb.silk.style.selectors.link
import com.varabyte.kobweb.silk.style.selectors.visited
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.CardCornerRadius
import me.bookk.designsystem.components.IconTile
import me.bookk.designsystem.components.IconTileSize
import me.bookk.designsystem.components.StepNumber
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.components.hoverTransition
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.themed
import me.bookk.designsystem.theme.webColors
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ol
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private const val SUMMARY_LINES_ON_PHONE = 2

val GuideRowsStyle = CssStyle.base {
    Modifier
        .alignItems(AlignItems.Stretch)
        .borderRadius(CardCornerRadius)
        .overflow(Overflow.Hidden)
        .backgroundColor(colorMode.webColors().elevated)
}

val NumberedGuideRowsStyle = CssStyle.base {
    Modifier
        .margin(0.px)
        .padding(0.px)
        .listStyle(ListStyleType.None)
}

val GuideRowSummaryStyle = CssStyle {
    base {
        Modifier.styleModifier {
            property("display", "-webkit-box")
            property("-webkit-box-orient", "vertical")
            property("-webkit-line-clamp", "$SUMMARY_LINES_ON_PHONE")
            property("overflow", "hidden")
        }
    }
    Breakpoint.MD {
        Modifier.styleModifier {
            property("display", "block")
            property("-webkit-line-clamp", "none")
        }
    }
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

val GuideTileLinkVariant = LinkStyle.addVariant {
    val colors = colorMode.webColors()
    val textColor = Modifier.color(ColorToken.PrimaryText.resolve(colors))
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.FlexStart)
            .gap(0.5.cssRem)
            .padding(1.cssRem)
            .borderRadius(CardCornerRadius)
            .backgroundColor(ColorToken.Elevated.resolve(colors))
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

val ChapterCardGuideLinkVariant = LinkStyle.addVariant {
    val colors = colorMode.webColors()
    val textColor = Modifier.color(ColorToken.PrimaryText.resolve(colors))
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(0.5.cssRem)
            .minHeight(2.25.cssRem)
            .padding(topBottom = 0.4375.cssRem)
            .borderTop(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colors))
            .textDecorationLine(TextDecorationLine.None)
            .hoverTransition("color")
    }
    link { textColor }
    visited { textColor }
    hover {
        Modifier
            .color(ColorToken.ActionText.resolve(colors))
            .textDecorationLine(TextDecorationLine.None)
    }
}

val GuideSearchIconStyle = CssStyle.base {
    Modifier
        .position(Position.Absolute)
        .left(1.cssRem)
        .pointerEvents(PointerEvents.None)
}

@Composable
fun GuideRows(audience: GuideAudience, guides: List<Guide>) {
    Column(GuideRowsStyle.toModifier()) {
        guides.forEach { GuideRow(audience, it) }
    }
}

@Composable
fun NumberedGuideRows(audience: GuideAudience, guides: List<Guide>) {
    Ol(
        GuideRowsStyle
            .toModifier()
            .then(NumberedGuideRowsStyle.toModifier())
            .toAttrs(),
    ) {
        guides.forEachIndexed { index, guide ->
            Li { GuideRow(audience, guide, index + 1) }
        }
    }
}

@Composable
private fun GuideRow(audience: GuideAudience, guide: Guide, number: Int? = null) {
    Link(
        WebLocalization.localize(audience.pathOf(guide)),
        variant = GuideRowLinkVariant,
    ) {
        number?.let { StepNumber(it) }
        Column(Modifier.flex("1 1 auto").gap(0.125.cssRem)) {
            Span(TitleMediumTextStyle.toModifier().toAttrs()) { Text(guide.title.localized()) }
            Span(
                BodyMediumTextStyle
                    .toModifier()
                    .then(GuideRowSummaryStyle.toModifier())
                    .secondary()
                    .toAttrs(),
            ) { GuideRichSpans(guide.summary) }
        }
        TintedIcon(DesignSystem.images.material_chevron_right, ColorToken.SecondaryText)
    }
}

@Composable
fun ChapterCardGuideLink(title: StringDesc, path: String) {
    Link(path, variant = ChapterCardGuideLinkVariant) {
        Span(
            BodyLargeTextStyle
                .toModifier()
                .flex("1 1 auto")
                .toAttrs(),
        ) { Text(title.localized()) }
        TintedIcon(
            DesignSystem.images.material_chevron_right,
            ColorToken.SecondaryText,
            Modifier.size(1.cssRem),
        )
    }
}

@Composable
fun GuideTileLink(path: String, content: @Composable () -> Unit) {
    Link(path, variant = GuideTileLinkVariant) {
        content()
    }
}

@Composable
fun ChapterTile(icon: ImageResource, title: StringDesc, count: String?, path: String) {
    GuideTileLink(path) {
        IconTile(icon, size = IconTileSize.SMALL)
        Span(TitleMediumTextStyle.toModifier().toAttrs()) { Text(title.localized()) }
        count?.let {
            Span(
                BodyMediumTextStyle
                    .toModifier()
                    .secondary()
                    .toAttrs(),
            ) { Text(it) }
        }
    }
}

@Composable
fun GuideSearchField(query: String, onQueryChange: (String) -> Unit) {
    val placeholder = SiteRes.strings.site_guides_search_placeholder.desc().localized()
    Box(
        Modifier
            .fillMaxWidth()
            .position(Position.Relative),
        contentAlignment = Alignment.CenterStart,
    ) {
        Input(
            type = InputType.Search,
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .minHeight(3.5.cssRem)
                .setVariable(InputVars.Height, 3.5.cssRem)
                .setVariable(InputVars.FontSize, 1.0625.cssRem)
                .setVariable(InputVars.Padding, 1.cssRem)
                .setVariable(InputVars.BorderRadius, 1.cssRem)
                .setVariable(InputVars.FilledColor, ColorToken.Elevated.themed)
                .setVariable(InputVars.FilledHoverColor, ColorToken.Elevated.themed)
                .setVariable(InputVars.FilledFocusColor, ColorToken.Elevated.themed)
                .styleModifier { property("padding-left", "3rem") }
                .attrsModifier { attr("aria-label", placeholder) },
            variant = FilledInputVariant,
            placeholder = placeholder,
            placeholderColor = PlaceholderColor(ColorToken.HintText.themed),
            focusBorderColor = ColorToken.ActionText.themed,
        )
        TintedIcon(
            SiteRes.images.material_search,
            ColorToken.SecondaryText,
            GuideSearchIconStyle.toModifier(),
        )
    }
}
