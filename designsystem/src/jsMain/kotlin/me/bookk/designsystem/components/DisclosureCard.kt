package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.ElementBuilder
import org.jetbrains.compose.web.dom.TagElement
import org.w3c.dom.HTMLElement

private val DetailsElement = ElementBuilder.createBuilder<HTMLElement>("details")
private val SummaryElement = ElementBuilder.createBuilder<HTMLElement>("summary")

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

val DisclosureSummaryStyle = CssStyle.base {
    Modifier
        .cursor(Cursor.Pointer)
        .fontWeight(FontWeight.SemiBold)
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
                        .margin(top = 0.5.cssRem)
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
    val open = if (isInitiallyOpen) Modifier.attrsModifier { attr("open", "") } else Modifier
    TagElement(
        DetailsElement,
        modifier
            .then(open)
            .toAttrs(),
    ) {
        TagElement(SummaryElement, summaryModifier.toAttrs()) {
            summary()
        }
        content()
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
