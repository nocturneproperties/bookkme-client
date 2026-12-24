package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.TransitionTimingFunction
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.alignItems
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.designsystem.components.MotionAllowed
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.rgba
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Text

private const val PASS_SHADOW_ALPHA = 0.08
private const val PASS_REVEAL_MS = 350

private class WalletPassPosition(
    val isStacked: Boolean,
    val isLast: Boolean,
)

val WalletPassStyle = CssStyle.base {
    val colors = colorMode.webColors()
    Modifier
        .fillMaxWidth()
        .position(Position.Relative)
        .borderRadius(1.375.cssRem)
        .border(1.px, LineStyle.Solid, colors.divider)
        .backgroundColor(colors.elevated)
        .color(colors.primaryText)
        .boxShadow(offsetY = (-6).px, blurRadius = 16.px, color = rgba(0, 0, 0, PASS_SHADOW_ALPHA))
}

val StackedWalletPassStyle = CssStyle.base {
    Modifier.margin(top = (-1.125).cssRem)
}

val WalletPassRevealStyle = CssStyle {
    base {
        Modifier.display(DisplayStyle.Grid)
    }
    cssRule(MotionAllowed) {
        Modifier.transition(
            Transition.group(
                listOf("grid-template-rows", "opacity"),
                PASS_REVEAL_MS.ms,
                TransitionTimingFunction.cubicBezier(0.2, 0.8, 0.2, 1.0),
            ),
        )
    }
}

val WalletPassClipStyle = CssStyle.base {
    Modifier
        .minHeight(0.px)
        .overflow(Overflow.Hidden)
}

val WalletPassButtonStyle = CssStyle {
    base {
        Modifier
            .fillMaxWidth()
            .minHeight(4.cssRem)
            .padding(1.125.cssRem)
            .display(DisplayStyle.Flex)
            .alignItems(AlignItems.Center)
            .gap(0.75.cssRem)
            .border(0.px, LineStyle.None, Colors.Transparent)
            .backgroundColor(Colors.Transparent)
            .styleModifier { property("color", "inherit") }
            .fontFamily("inherit")
            .fontSize(1.125.cssRem)
            .fontWeight(FontWeight.Bold)
            .textAlign(TextAlign.Start)
            .cursor(Cursor.Pointer)
    }
    cssRule("[aria-expanded=\"false\"]::after") {
        Modifier
            .position(Position.Absolute)
            .styleModifier {
                property("content", "\"\"")
                property("inset", "0")
            }
    }
}

val WalletPassBodyStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.875.cssRem)
}

@Composable
fun FeatureWallet(features: List<ShowcaseFeature>, modifier: Modifier) {
    var openIndex by remember { mutableStateOf(0) }
    Column(modifier.fillMaxWidth()) {
        features.forEachIndexed { index, feature ->
            WalletPass(
                feature,
                isOpen = index == openIndex,
                position = WalletPassPosition(
                    isStacked = index > 0,
                    isLast =
                    index == features.lastIndex,
                ),
            ) {
                openIndex = index
            }
        }
    }
}

@Composable
private fun WalletPass(
    feature: ShowcaseFeature,
    isOpen: Boolean,
    position: WalletPassPosition,
    onOpen: () -> Unit,
) {
    val stacked = if (position.isStacked) StackedWalletPassStyle.toModifier() else Modifier
    Column(
        WalletPassStyle
            .toModifier()
            .then(stacked),
    ) {
        H3(
            Modifier
                .fillMaxWidth()
                .margin(0.px)
                .toAttrs(),
        ) {
            Button(
                WalletPassButtonStyle
                    .toModifier()
                    .attrsModifier { attr("aria-expanded", isOpen.toString()) }
                    .toAttrs { onClick { onOpen() } },
            ) {
                TintedIcon(feature.icon, ColorToken.ActionText)
                Text(feature.title.localized())
            }
        }
        WalletPassReveal(isOpen) {
            WalletPassBody(feature, position.isLast)
        }
    }
}

@Composable
private fun WalletPassReveal(isOpen: Boolean, content: @Composable () -> Unit) {
    Box(
        WalletPassRevealStyle
            .toModifier()
            .opacity(if (isOpen) 1 else 0)
            .styleModifier { property("grid-template-rows", if (isOpen) "1fr" else "0fr") }
            .then(if (isOpen) Modifier else Modifier.attrsModifier { attr("inert", "") }),
    ) {
        Column(WalletPassClipStyle.toModifier()) {
            content()
        }
    }
}

@Composable
private fun WalletPassBody(feature: ShowcaseFeature, isLast: Boolean) {
    val bottom = if (isLast) 1.25.cssRem else 2.375.cssRem
    Column(
        WalletPassBodyStyle
            .toModifier()
            .padding(left = 1.125.cssRem, right = 1.125.cssRem, bottom = bottom),
    ) {
        TextBlock(
            feature.description,
            BodyLargeTextStyle
                .toModifier()
                .secondary(),
        )
        CroppedFeatureScreen(feature)
    }
}
