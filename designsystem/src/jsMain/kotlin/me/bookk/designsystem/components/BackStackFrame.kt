package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.left
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.onAnimationEnd
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.top
import com.varabyte.kobweb.compose.ui.modifiers.zIndex
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.core.presentation.LocalViewModelStore
import me.bookk.core.presentation.navigation.BackStack
import me.bookk.core.presentation.navigation.BackStackEntry
import me.bookk.core.presentation.navigation.LocalIsCurrentScreen
import me.bookk.designsystem.theme.webColors
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div

val ScreenFrameStyle = CssStyle.base {
    Modifier
        .position(Position.Relative)
        .fillMaxWidth()
        .overflow(Overflow.Hidden)
}

val ScreenFrameLayerStyle = CssStyle {
    base {
        Modifier
            .position(Position.Absolute)
            .top(0.px)
            .left(0.px)
            .size(100.percent)
            .styleModifier {
                property("overflow-y", "auto")
                property("scrollbar-width", "none")
            }
            .backgroundColor(colorMode.webColors().background)
    }
    cssRule("::-webkit-scrollbar") { Modifier.display(DisplayStyle.None) }
}

val ScreenFrameContentStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .minHeight(100.percent)
}

@Composable
fun <R : Any> BackStackFrame(
    stack: BackStack<R>,
    modifier: Modifier = Modifier,
    content: @Composable (R) -> Unit,
) {
    FinishTransition(stack, stack.transition)
    Div(
        ScreenFrameStyle
            .toModifier()
            .then(modifier)
            .toAttrs(),
    ) {
        stack.visibleEntries.forEach { entry ->
            key(entry) {
                FrameLayer(stack, entry, content)
            }
        }
    }
}

@Composable
private fun <R : Any> FrameLayer(
    stack: BackStack<R>,
    entry: BackStackEntry<R>,
    content: @Composable (R) -> Unit,
) {
    val isCurrent = entry === stack.currentEntry
    Div(
        ScreenFrameLayerStyle
            .toModifier()
            .then(stack.frameMotion(entry))
            .then(if (isCurrent) Modifier else Modifier.attrsModifier { attr("inert", "") })
            .toAttrs {
                ref { layer ->
                    layer.scrollTop = entry.scrollTop
                    onDispose { entry.scrollTop = layer.scrollTop }
                }
            },
    ) {
        Column(
            ScreenFrameContentStyle.toModifier(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CompositionLocalProvider(
                LocalViewModelStore provides entry.viewModelStore,
                LocalIsCurrentScreen provides isCurrent,
            ) {
                content(entry.route)
            }
        }
    }
}

@Composable
private fun <R : Any> BackStack<R>.frameMotion(entry: BackStackEntry<R>): Modifier {
    val transition = transition
    return if (transition == null) {
        Modifier
    } else {
        val motion = if (entry === transition.to) {
            enteringScreenStyle(transition.direction)
        } else {
            leavingScreenStyle(transition.direction)
        }
        val layerOrder = if (entry === transition.upperEntry) {
            Modifier
                .zIndex(1)
                .onAnimationEnd { if (it.isOwnAnimation()) finish(transition) }
        } else {
            Modifier
        }
        motion
            .toModifier()
            .then(layerOrder)
    }
}
