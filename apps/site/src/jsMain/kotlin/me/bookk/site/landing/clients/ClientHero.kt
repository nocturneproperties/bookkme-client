package me.bookk.site.landing.clients

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.SectionContainer
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.SplitDisplayTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div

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
    Breakpoint.LG {
        Modifier
            .flexGrow(1)
            .flexShrink(1)
            .flexBasis(0.px)
    }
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
            BookingDemoPanel(ClientHeroDemoStyle.toModifier())
        }
    }
}
