package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.TransitionTimingFunction
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.letterSpacing
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.webColors
import me.bookk.designsystem.uistate.RadioButtonState
import org.jetbrains.compose.web.attributes.disabled
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.em
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

val SegmentedControlStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Flex)
        .flexWrap(FlexWrap.Wrap)
        .gap(0.25.cssRem, 1.25.cssRem)
        .maxWidth(100.percent)
}

val SegmentButtonStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .alignItems(AlignItems.Stretch)
            .gap(0.25.cssRem)
            .padding(topBottom = 0.25.cssRem, leftRight = 0.px)
            .border(0.px, LineStyle.None, Colors.Transparent)
            .backgroundColor(Colors.Transparent)
            .color(ColorToken.SecondaryText.resolve(colorMode.webColors()))
            .fontFamily("inherit")
            .fontSize(1.375.cssRem)
            .lineHeight(1.75.cssRem)
            .fontWeight(FontWeight.ExtraBold)
            .letterSpacing((-0.01).em)
            .textAlign(TextAlign.Start)
            .whiteSpace(WhiteSpace.NoWrap)
            .cursor(Cursor.Pointer)
    }
    cssRule("[aria-selected=\"true\"]") {
        Modifier.color(ColorToken.PrimaryText.resolve(colorMode.webColors()))
    }
    cssRule(":disabled") {
        Modifier.cursor(Cursor.Default)
    }
}

val SegmentUnderlineStyle = CssStyle.base {
    Modifier
        .height(3.px)
        .borderRadius(3.px)
        .backgroundColor(ColorToken.ActionText.resolve(colorMode.webColors()))
}

@Composable
fun SegmentedControl(
    label: StringDesc,
    segments: List<RadioButtonState>,
    modifier: Modifier = Modifier,
) {
    val groupLabel = label.localized()
    Div(
        SegmentedControlStyle
            .toModifier()
            .attrsModifier {
                attr("role", "tablist")
                attr("aria-label", groupLabel)
            }
            .then(modifier)
            .toAttrs(),
    ) {
        segments.forEach { Segment(it) }
    }
}

@Composable
private fun Segment(state: RadioButtonState) {
    Button(
        SegmentButtonStyle
            .toModifier()
            .transition(
                Transition.of("color", switchTransitionDuration(), TransitionTimingFunction.Ease),
            )
            .attrsModifier {
                attr("role", "tab")
                attr("aria-selected", state.isSelected.toString())
            }
            .toAttrs {
                if (!state.isEnabled) disabled()
                onClick { state.onClick?.invoke() }
            },
    ) {
        Span { Text(state.text.localized()) }
        SegmentUnderline(state.isSelected)
    }
}

@Composable
private fun SegmentUnderline(isSelected: Boolean) {
    val duration = switchTransitionDuration()
    Span(
        SegmentUnderlineStyle
            .toModifier()
            .opacity(if (isSelected) 1 else 0)
            .styleModifier { property("scale", if (isSelected) "1" else "0 1") }
            .transition(
                Transition.of("opacity", duration, TransitionTimingFunction.Ease),
                Transition.of("scale", duration, TransitionTimingFunction.Ease),
            )
            .attrsModifier { attr("aria-hidden", "true") }
            .toAttrs(),
    )
}
