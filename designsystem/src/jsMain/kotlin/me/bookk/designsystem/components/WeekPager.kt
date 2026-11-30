package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.left
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.top
import com.varabyte.kobweb.compose.ui.modifiers.translateX
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.bookk.designsystem.uistate.WeekPages
import me.bookk.designsystem.uistate.WeekSwipe
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.HTMLElement

private const val SETTLE_DURATION_VARIABLE = "--bookkme-week-settle-duration"
private const val SETTLE_TIMING = "cubic-bezier(0.2, 0.8, 0.2, 1)"

val WeekPagerStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .position(Position.Relative)
        .styleModifier {
            property("overflow-x", "clip")
            property("touch-action", "pan-y")
            property("user-select", "none")
            property("-webkit-user-select", "none")
            property("overscroll-behavior-x", "contain")
        }
}

val WeekPagerTrackStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .position(Position.Relative)
        .styleModifier { property("will-change", "translate") }
}

val WeekPagerSettlingStyle = CssStyle {
    cssRule(MotionAllowed) {
        Modifier.styleModifier {
            property("transition", "translate var($SETTLE_DURATION_VARIABLE) $SETTLE_TIMING")
        }
    }
}

val WeekPagerNeighbourStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .position(Position.Absolute)
        .top(0.px)
}

@Composable
fun <T> WeekPager(
    weeks: WeekPages<T>,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    modifier: Modifier = Modifier,
    week: @Composable (List<T>) -> Unit,
) {
    var offset by remember { mutableDoubleStateOf(0.0) }
    var isSettling by remember { mutableStateOf(false) }
    var settleMillis by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val currentWeeks by rememberUpdatedState(weeks)
    val currentOnPreviousWeek by rememberUpdatedState(onPreviousWeek)
    val currentOnNextWeek by rememberUpdatedState(onNextWeek)
    val settle: (Double, Double) -> Unit = { width, velocity ->
        val swipe = WeekSwipe(currentWeeks)
        val target = swipe.settledOffset(
            offset.toFloat(),
            velocity.toFloat(),
            width.toFloat(),
        ).toDouble()
        settleMillis = swipe.settleMillis(offset.toFloat(), target.toFloat(), velocity.toFloat())
        isSettling = true
        offset = target
        scope.launch {
            if (!prefersReducedMotion()) delay(settleMillis.toLong())
            when {
                target < 0.0 -> currentOnNextWeek()
                target > 0.0 -> currentOnPreviousWeek()
            }
            offset = 0.0
            isSettling = false
        }
    }
    Div(
        WeekPagerStyle
            .toModifier()
            .then(modifier)
            .attrsModifier {
                ref { element ->
                    val gestures = WeekPagerGestures(
                        element = element.unsafeCast<HTMLElement>(),
                        isEnabled = { !isSettling },
                        onDrag = { translation, width ->
                            offset = WeekSwipe(currentWeeks).offset(
                                translation.toFloat(),
                                width.toFloat(),
                            ).toDouble()
                        },
                        onRelease = settle,
                    )
                    gestures.attach()
                    onDispose { gestures.detach() }
                }
            }
            .toAttrs(),
    ) {
        Div(
            WeekPagerTrackStyle
                .toModifier()
                .then(if (isSettling) WeekPagerSettlingStyle.toModifier() else Modifier)
                .styleModifier { property(SETTLE_DURATION_VARIABLE, "${settleMillis}ms") }
                .translateX(offset.px)
                .toAttrs(),
        ) {
            weeks.previous?.let { WeekNeighbour(position = -100) { week(it) } }
            week(weeks.current)
            weeks.next?.let { WeekNeighbour(position = 100) { week(it) } }
        }
    }
}

@Composable
private fun WeekNeighbour(position: Int, content: @Composable () -> Unit) {
    Div(
        WeekPagerNeighbourStyle
            .toModifier()
            .left(position.percent)
            .toAttrs {
                attr("inert", "")
                attr("aria-hidden", "true")
            },
    ) {
        content()
    }
}
