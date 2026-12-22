package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flex
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.hover
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span

private const val DISCLOSURE_MOTION_MS = 250

val DisclosureCardStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .boxSizing(BoxSizing.BorderBox)
        .padding(leftRight = 1.cssRem)
        .borderRadius(CardCornerRadius)
        .backgroundColor(colorMode.webColors().elevated)
}

val DisclosureItemStyle = CssStyle {
    base {
        Modifier
            .padding(topBottom = 0.875.cssRem)
            .borderBottom(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colorMode.webColors()))
    }
    cssRule(":last-child") {
        Modifier.borderBottom(
            0.px,
            LineStyle.None,
            ColorToken.Divider.resolve(colorMode.webColors()),
        )
    }
}

val DisclosureSummaryStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(0.75.cssRem)
            .padding(0.px)
            .border(0.px, LineStyle.None, Colors.Transparent)
            .backgroundColor(Colors.Transparent)
            .color(ColorToken.PrimaryText.resolve(colorMode.webColors()))
            .fontFamily("inherit")
            .fontWeight(FontWeight.SemiBold)
            .textAlign(TextAlign.Start)
            .cursor(Cursor.Pointer)
            .hoverTransition("color")
    }
    hover {
        Modifier.color(ColorToken.ActionText.resolve(colorMode.webColors()))
    }
}

val DisclosureChevronStyle = CssStyle {
    base {
        Modifier.size(1.25.cssRem)
    }
    cssRule(MotionAllowed) {
        Modifier.transition(Transition.of("rotate", DISCLOSURE_MOTION_MS.ms, DecelerateTiming))
    }
}

val DisclosureRevealStyle = CssStyle {
    base {
        Modifier.display(DisplayStyle.Grid)
    }
    cssRule(MotionAllowed) {
        Modifier.transition(
            Transition.group(
                listOf("grid-template-rows", "opacity"),
                DISCLOSURE_MOTION_MS.ms,
                DecelerateTiming,
            ),
        )
    }
}

val DisclosureClipStyle = CssStyle.base {
    Modifier
        .minHeight(0.px)
        .overflow(Overflow.Hidden)
}

@Composable
fun <T> DisclosureCard(
    items: List<T>,
    modifier: Modifier = Modifier,
    summary: @Composable (T) -> Unit,
    details: @Composable (T) -> Unit,
) {
    Div(
        DisclosureCardStyle
            .toModifier()
            .then(modifier)
            .toAttrs(),
    ) {
        items.forEach { item ->
            Disclosure(
                modifier = DisclosureItemStyle.toModifier(),
                summaryModifier = DisclosureSummaryStyle
                    .toModifier()
                    .then(BodyLargeTextStyle.toModifier()),
                summary = { summary(item) },
            ) {
                Div(
                    BodyLargeTextStyle
                        .toModifier()
                        .padding(top = 0.5.cssRem)
                        .toAttrs(),
                ) {
                    details(item)
                }
            }
        }
    }
}

@Composable
fun Disclosure(
    isInitiallyOpen: Boolean = false,
    modifier: Modifier = Modifier,
    summaryModifier: Modifier = Modifier,
    summary: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    var isOpen by remember { mutableStateOf(isInitiallyOpen) }
    Div(modifier.toAttrs()) {
        Button(
            DisclosureSummaryStyle
                .toModifier()
                .then(summaryModifier)
                .attrsModifier { attr("aria-expanded", isOpen.toString()) }
                .toAttrs { onClick { isOpen = !isOpen } },
        ) {
            Span(Modifier.flex("1 1 auto").toAttrs()) { summary() }
            DisclosureChevron(isOpen)
        }
        DisclosureReveal(isOpen, content)
    }
}

@Composable
private fun DisclosureChevron(isOpen: Boolean) {
    TintedIcon(
        DesignSystem.images.material_chevron_right,
        ColorToken.SecondaryText,
        DisclosureChevronStyle
            .toModifier()
            .styleModifier { property("rotate", if (isOpen) "90deg" else "0deg") },
    )
}

@Composable
private fun DisclosureReveal(isOpen: Boolean, content: @Composable () -> Unit) {
    Div(
        DisclosureRevealStyle
            .toModifier()
            .opacity(if (isOpen) 1 else 0)
            .styleModifier { property("grid-template-rows", if (isOpen) "1fr" else "0fr") }
            .then(if (isOpen) Modifier else Modifier.attrsModifier { attr("inert", "") })
            .toAttrs(),
    ) {
        Div(DisclosureClipStyle.toModifier().toAttrs()) {
            content()
        }
    }
}

@Composable
fun DisclosureCard(
    modifier: Modifier = Modifier,
    summary: @Composable () -> Unit,
    details: @Composable () -> Unit,
) {
    DisclosureCard(listOf(Unit), modifier, { summary() }, { details() })
}
