package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignSelf
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexDirection
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.breakpoint.displayIfAtLeast
import com.varabyte.kobweb.silk.style.breakpoint.displayUntil
import com.varabyte.kobweb.silk.style.toModifier
import me.bookk.designsystem.components.StepNumber
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.dom.IntersectionObserver
import me.bookk.designsystem.dom.IntersectionObserverInit
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.HeadlineSmallTextStyle
import me.bookk.designsystem.theme.secondary
import me.bookk.site.landing.ComingSoonPhone
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.FlexDirection
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div

internal const val VIEWPORT_CENTER_LINE = "-50% 0px -50% 0px"
private const val PASSIVE_STEP_OPACITY = 0.3
private const val STICKY_PHONE_TOP = "max(4.5rem, calc(50vh - 22rem))"
private const val STICKY_PHONE_WIDTH = 20
private const val INLINE_PHONE_WIDTH = "min(100%, 18rem)"

val ScrollingStepsStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(4.cssRem)
}

val ScrollingStepListStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexShrink(1)
        .flexBasis(22.cssRem)
        .minWidth(0.px)
        .gap(1.cssRem)
}

val ScrollingStepStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Flex)
            .flexDirection(FlexDirection.Column)
            .gap(1.5.cssRem)
            .padding(top = 2.cssRem)
            .transition(Transition.of("opacity", 300.ms))
    }
    Breakpoint.MD {
        Modifier
            .justifyContent(JustifyContent.Center)
            .padding(topBottom = 1.75.cssRem)
    }
}

val PassiveScrollingStepStyle = CssStyle {
    Breakpoint.MD { Modifier.opacity(PASSIVE_STEP_OPACITY) }
}

val StickyPhoneColumnStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexShrink(1)
        .flexBasis(26.cssRem)
        .minWidth(0.px)
        .alignSelf(AlignSelf.Stretch)
}

val StickyPhoneStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .position(Position.Sticky)
        .styleModifier { property("top", STICKY_PHONE_TOP) }
}

@Composable
fun ScrollingSteps(steps: List<Step>, intro: @Composable () -> Unit) {
    var activeIndex by remember { mutableStateOf(0) }
    Row(ScrollingStepsStyle.toModifier()) {
        Column(ScrollingStepListStyle.toModifier()) {
            intro()
            steps.forEachIndexed { index, step ->
                ScrollingStep(index, step, index == activeIndex) { activeIndex = index }
            }
        }
        Box(
            StickyPhoneColumnStyle
                .toModifier()
                .displayIfAtLeast(Breakpoint.MD),
        ) {
            ComingSoonPhone(
                StickyPhoneStyle.toModifier(),
                Modifier.width(STICKY_PHONE_WIDTH.cssRem),
            )
        }
    }
}

@Composable
private fun ScrollingStep(index: Int, step: Step, isActive: Boolean, onReachCenter: () -> Unit) {
    val currentOnReachCenter by rememberUpdatedState(onReachCenter)
    Div(
        ScrollingStepStyle
            .toModifier()
            .then(if (isActive) Modifier else PassiveScrollingStepStyle.toModifier())
            .toAttrs {
                ref { element ->
                    val observer = centerLineObserver { currentOnReachCenter() }
                    observer.observe(element)
                    onDispose { observer.disconnect() }
                }
            },
    ) {
        StepText(index, step)
        ComingSoonPhone(
            Modifier
                .fillMaxWidth()
                .margin(bottom = 1.cssRem)
                .displayUntil(Breakpoint.MD),
            Modifier.styleModifier { property("width", INLINE_PHONE_WIDTH) },
        )
    }
}

@Composable
private fun StepText(index: Int, step: Step) {
    Row(Modifier.gap(1.cssRem), verticalAlignment = Alignment.Top) {
        StepNumber(index + 1)
        Column(Modifier.gap(0.5.cssRem)) {
            TextBlock(
                step.title,
                HeadlineSmallTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold),
            )
            TextBlock(
                step.description,
                BodyLargeTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
    }
}

internal fun centerLineObserver(
    rootMargin: String = VIEWPORT_CENTER_LINE,
    onReachCenter: () -> Unit,
): IntersectionObserver {
    val options = js("{}").unsafeCast<IntersectionObserverInit>()
    options.rootMargin = rootMargin
    return IntersectionObserver({ entries, _ ->
        if (entries.any { it.isIntersecting }) onReachCenter()
    }, options)
}
