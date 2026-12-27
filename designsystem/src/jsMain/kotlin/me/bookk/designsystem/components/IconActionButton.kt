package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.css.functions.brightness
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.filter
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.scale
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

private const val LABEL_HOVER_OPACITY = 0.85

private val IconButtonBase = Modifier
    .display(DisplayStyle.Flex)
    .alignItems(AlignItems.Center)
    .border(0.px, LineStyle.None, Colors.Transparent)
    .fontFamily("inherit")
    .cursor(Cursor.Pointer)
    .transition(
        Transition.of("filter", BUTTON_TRANSITION_MS.ms),
        Transition.of("opacity", BUTTON_TRANSITION_MS.ms),
        Transition.of("scale", BUTTON_TRANSITION_MS.ms),
    )

val IconActionButtonStyle = CssStyle {
    base {
        val colors = colorMode.webColors()
        IconButtonBase
            .fillMaxWidth()
            .minHeight(2.75.cssRem)
            .justifyContent(JustifyContent.Center)
            .gap(0.5.cssRem)
            .padding(topBottom = 0.5.cssRem, leftRight = 1.cssRem)
            .borderRadius(0.75.cssRem)
            .backgroundColor(colors.buttonActive)
            .color(colors.onAction)
            .fontSize(1.cssRem)
            .fontWeight(FontWeight.SemiBold)
    }
    cssRule(":hover") { Modifier.filter(brightness(BUTTON_HOVER_BRIGHTNESS)) }
    cssRule(":active") { Modifier.scale(BUTTON_PRESSED_SCALE) }
}

val IconLabelButtonStyle = CssStyle {
    base {
        IconButtonBase
            .flexDirection(FlexDirection.Column)
            .flexShrink(0)
            .minWidth(2.75.cssRem)
            .gap(0.25.cssRem)
            .padding(0.px)
            .backgroundColor(Colors.Transparent)
            .color(colorMode.webColors().secondaryText)
            .fontSize(0.75.cssRem)
            .lineHeight(1.3)
            .whiteSpace(WhiteSpace.NoWrap)
    }
    cssRule(":hover") { Modifier.opacity(LABEL_HOVER_OPACITY) }
    cssRule(":active") { Modifier.scale(BUTTON_PRESSED_SCALE) }
}

@Composable
fun IconActionButton(
    text: StringDesc,
    icon: ImageDesc,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        IconActionButtonStyle
            .toModifier()
            .then(modifier)
            .toAttrs { onClick { onClick() } },
    ) {
        TintedIcon(icon, ColorToken.OnAction, Modifier.size(1.25.cssRem))
        Span { Text(text.localized()) }
    }
}

@Composable
fun IconLabelButton(
    label: StringDesc,
    icon: ImageDesc,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        IconLabelButtonStyle
            .toModifier()
            .then(modifier)
            .toAttrs { onClick { onClick() } },
    ) {
        IconTile(icon, Modifier.borderRadius(50.percent))
        Span { Text(label.localized()) }
    }
}
