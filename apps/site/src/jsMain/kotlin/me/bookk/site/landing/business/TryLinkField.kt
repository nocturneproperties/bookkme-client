package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.outline
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import kotlinx.browser.window
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.IconButton
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.em
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.rgba
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private const val FIELD_SHADOW_ALPHA = 0.08

val TryLinkFieldStyle = CssStyle {
    base {
        val colors = colorMode.webColors()
        Modifier
            .width(100.percent)
            .maxWidth(54.cssRem)
            .margin(top = 1.5.cssRem)
            .padding(top = 0.5.cssRem, bottom = 0.5.cssRem, left = 1.cssRem, right = 0.5.cssRem)
            .gap(0.5.cssRem)
            .borderRadius(1.5.cssRem)
            .backgroundColor(colors.elevated)
            .boxShadow(
                offsetY = 20.px,
                blurRadius = 50.px,
                color = rgba(0, 0, 0, FIELD_SHADOW_ALPHA),
            )
            .outline(2.px, LineStyle.Solid, Colors.Transparent)
            .transition(Transition.of("outline-color", 150.ms))
    }
    cssRule(":focus-within") {
        Modifier.outline(
            2.px,
            LineStyle.Solid,
            ColorToken.ActionText.resolve(colorMode.webColors()),
        )
    }
    Breakpoint.MD { Modifier.margin(top = 2.cssRem) }
}

val TryLinkAddressStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Flex)
        .alignItems(AlignItems.Center)
        .flexGrow(1)
        .minWidth(0.px)
        .cursor(Cursor.Text)
}

val TryLinkInputStyle = CssStyle {
    base {
        Modifier
            .flexGrow(1)
            .minWidth(0.px)
            .width(100.percent)
            .padding(0.px)
            .border(0.px, LineStyle.None, Colors.Transparent)
            .outline(0.px, LineStyle.None, Colors.Transparent)
            .backgroundColor(Colors.Transparent)
            .color(colorMode.webColors().primaryText)
            .fontFamily("inherit")
            .fontSize(1.em)
    }
    cssRule("::placeholder") { Modifier.color(colorMode.webColors().hintText) }
}

val TryLinkButtonStyle = CssStyle.base {
    Modifier
        .size(2.5.cssRem)
        .flexShrink(0)
}

val TryLinkHintsStyle = CssStyle.base {
    Modifier
        .gap(0.5.cssRem, 1.5.cssRem)
        .flexWrap(FlexWrap.Wrap)
        .justifyContent(JustifyContent.Center)
        .margin(top = 0.25.cssRem)
}

@Composable
fun TryLinkField() {
    var link by remember { mutableStateOf("") }
    val url = TryLink.url(link)
    Row(TryLinkFieldStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        Label(
            attrs = TryLinkAddressStyle
                .toModifier()
                .then(LeadTextStyle.toModifier())
                .toAttrs(),
        ) {
            TintedIcon(
                SiteRes.images.material_lock,
                ColorToken.SecondaryText,
                Modifier
                    .size(1.em)
                    .margin(right = 0.5.cssRem),
            )
            Span(Modifier.whiteSpace(WhiteSpace.NoWrap).secondary().toAttrs()) {
                Text(TryLink.prefix)
            }
            TryLinkInput(link, onLinkChanged = {
                link = it
            }, onSubmit = { url?.let(::openBookingLink) })
        }
        IconButton(
            onClick = { url?.let(::openBookingLink) },
            description = SiteRes.strings.site_hero_link_open.desc(),
            modifier = TryLinkButtonStyle.toModifier(),
            enabled = url != null,
        ) {
            TintedIcon(
                DesignSystem.images.material_open_in_new,
                ColorToken.ActionText,
                Modifier.size(1.5.cssRem),
            )
        }
    }
    TryLinkHints()
}

@Composable
private fun TryLinkInput(link: String, onLinkChanged: (String) -> Unit, onSubmit: () -> Unit) {
    val hint = SiteRes.strings.site_hero_link_hint.desc().localized()
    val label = SiteRes.strings.site_hero_link_label.desc().localized()
    Input(
        InputType.Text,
        TryLinkInputStyle.toModifier().toAttrs {
            value(link)
            placeholder(hint)
            attr("aria-label", label)
            attr("autocapitalize", "none")
            attr("autocomplete", "off")
            attr("autocorrect", "off")
            attr("spellcheck", "false")
            attr("enterkeyhint", "go")
            onInput { event ->
                val typed = TryLink.typed(event.value)
                if (typed != event.value) event.target.value = typed
                onLinkChanged(typed)
            }
            onKeyDown { event ->
                if (event.key == "Enter") onSubmit()
            }
        },
    )
}

@Composable
private fun TryLinkHints() {
    Row(TryLinkHintsStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        TextBlock(
            SiteRes.strings.site_hero_link_where.desc(),
            BodyMediumTextStyle
                .toModifier()
                .secondary(),
        )
        Row(Modifier.gap(0.5.cssRem), verticalAlignment = Alignment.CenterVertically) {
            TintedIcon(
                DesignSystem.images.telegram,
                ColorToken.SecondaryText,
                Modifier.size(1.125.cssRem),
            )
            TextBlock(
                SiteRes.strings.site_hero_link_telegram.desc(),
                BodyMediumTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
    }
}

private fun openBookingLink(url: String) {
    window.open(url, "_blank", "noopener")
}
