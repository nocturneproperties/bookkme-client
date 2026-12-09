package me.bookk.site.landing.clients

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.TextOverflow
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxSize
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.textOverflow
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.AppGlobals
import com.varabyte.kobweb.core.isExporting
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.SectionContainer
import me.bookk.designsystem.components.SegmentedControl
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.SplitDisplayTextStyle
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.designsystem.uistate.RadioButtonState
import me.bookk.designsystem.uistate.WebRadioButtonState
import me.bookk.feature.booking.demo.BookingDemo
import me.bookk.site.landing.business.TryLink
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.CSSMediaQuery
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.em
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.rgba
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private const val DEMO_SHADOW_ALPHA = 0.1
private val RegularPhoneWidth = CSSMediaQuery.MediaFeature("min-width", 22.5.cssRem)

val ClientHeroStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .gap(2.5.cssRem)
            .padding(top = 3.cssRem, bottom = 4.cssRem)
    }
    Breakpoint.LG {
        Modifier
            .flexDirection(FlexDirection.Row)
            .gap(4.cssRem)
            .padding(top = 5.cssRem, bottom = 6.cssRem)
    }
}

val ClientHeroTextStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .gap(1.25.cssRem)
            .minWidth(0.px)
            .textAlign(TextAlign.Center)
    }
    Breakpoint.LG {
        Modifier
            .flexGrow(1.2)
            .flexShrink(1)
            .flexBasis(0.px)
            .alignItems(AlignItems.FlexStart)
            .textAlign(TextAlign.Start)
    }
}

val ClientHeroDemoStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .maxWidth(27.cssRem)
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Center)
            .gap(1.cssRem)
            .minWidth(0.px)
    }
    Breakpoint.LG {
        Modifier
            .flexGrow(1)
            .flexShrink(1)
            .flexBasis(0.px)
    }
}

val ClientDemoFrameStyle = CssStyle {
    base {
        val colors = colorMode.webColors()
        Modifier
            .fillMaxWidth()
            .height(52.cssRem)
            .borderRadius(1.75.cssRem)
            .overflow(Overflow.Hidden)
            .border(1.px, LineStyle.Solid, colors.divider)
            .backgroundColor(colors.background)
            .boxShadow(
                offsetY = 30.px,
                blurRadius = 70.px,
                color = rgba(0, 0, 0, DEMO_SHADOW_ALPHA),
            )
    }
    cssRule(RegularPhoneWidth) { Modifier.height(46.5.cssRem) }
    Breakpoint.LG { Modifier.height(48.cssRem) }
}

val ClientDemoAddressStyle = CssStyle.base {
    Modifier
        .minWidth(0.px)
        .margin(left = 0.25.cssRem)
        .gap(0.5.cssRem)
        .whiteSpace(WhiteSpace.NoWrap)
        .overflow(Overflow.Hidden)
        .textOverflow(TextOverflow.Ellipsis)
}

@Composable
fun ClientHero() {
    SectionContainer {
        Div(ClientHeroStyle.toModifier().toAttrs()) {
            Div(ClientHeroTextStyle.toModifier().toAttrs()) {
                Heading(
                    SiteRes.strings.site_clients_headline.desc(),
                    HeadingLevel.H1,
                    SplitDisplayTextStyle
                        .toModifier()
                        .whiteSpace(WhiteSpace.PreLine),
                )
                TextBlock(
                    SiteRes.strings.site_clients_subheadline.desc(),
                    LeadTextStyle
                        .toModifier()
                        .maxWidth(32.cssRem)
                        .margin(0.px)
                        .secondary(),
                )
            }
            Div(ClientHeroDemoStyle.toModifier().toAttrs()) {
                var kind by remember { mutableStateOf(ClientDemoKind.BEAUTY) }
                SegmentedControl(
                    SiteRes.strings.site_clients_demo_kinds.desc(),
                    demoKindSegments(kind) { kind = it },
                )
                ClientBookingDemo(kind.business())
                TextBlock(
                    SiteRes.strings.site_clients_demo_note.desc(),
                    BodyMediumTextStyle
                        .toModifier()
                        .margin(0.px)
                        .textAlign(TextAlign.Center)
                        .secondary(),
                )
            }
        }
    }
}

private fun demoKindSegments(
    selected: ClientDemoKind,
    onSelect: (ClientDemoKind) -> Unit,
): List<RadioButtonState> {
    return ClientDemoKind.entries.map { kind ->
        WebRadioButtonState(
            text = kind.label().desc(),
            isSelected = kind == selected,
            onClick = { onSelect(kind) },
        )
    }
}

@Composable
private fun ClientBookingDemo(business: ClientDemoBusiness) {
    Box(ClientDemoFrameStyle.toModifier()) {
        if (!AppGlobals.isExporting) {
            BookingDemo(
                sample = business.sample(),
                backLabel = SiteRes.strings.site_clients_demo_back.desc(),
                modifier = Modifier.fillMaxSize(),
            ) {
                DemoAddress(business.link)
            }
        }
    }
}

@Composable
private fun DemoAddress(link: StringResource) {
    Row(
        ClientDemoAddressStyle
            .toModifier()
            .then(BodyLargeTextStyle.toModifier()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TintedIcon(
            SiteRes.images.material_lock,
            ColorToken.SecondaryText,
            Modifier.size(1.em),
        )
        Span {
            Span(Modifier.secondary().toAttrs()) {
                Text(TryLink.prefix)
            }
            Span(
                Modifier
                    .fontWeight(FontWeight.SemiBold)
                    .active()
                    .toAttrs(),
            ) {
                Text(link.desc().localized())
            }
        }
    }
}
