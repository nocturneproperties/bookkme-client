package me.bookk.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import me.bookk.designsystem.uistate.WeekPages
import me.bookk.designsystem.uistate.WeekSwipe
import kotlin.math.roundToInt

private val SettleSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

@Composable
fun <T> WeekPager(
    weeks: WeekPages<T>,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    modifier: Modifier = Modifier,
    week: @Composable (List<T>) -> Unit,
) {
    val settleOffset = remember { Animatable(0f) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var translation by remember { mutableFloatStateOf(0f) }
    var isSettling by remember { mutableStateOf(false) }
    var width by remember { mutableIntStateOf(0) }
    val currentWeeks by rememberUpdatedState(weeks)
    val currentOnPreviousWeek by rememberUpdatedState(onPreviousWeek)
    val currentOnNextWeek by rememberUpdatedState(onNextWeek)
    val draggableState = rememberDraggableState { delta ->
        if (!isSettling) {
            translation += delta
            dragOffset = WeekSwipe(currentWeeks).offset(translation, width.toFloat())
        }
    }
    val offset = { if (isSettling) settleOffset.value else dragOffset }
    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { width = it.width }
            .draggable(
                state = draggableState,
                orientation = Orientation.Horizontal,
                onDragStarted = { translation = 0f },
                onDragStopped = { velocity ->
                    if (!isSettling) {
                        val target = WeekSwipe(currentWeeks).settledOffset(
                            dragOffset,
                            velocity,
                            width.toFloat(),
                        )
                        settleOffset.snapTo(dragOffset)
                        isSettling = true
                        settleOffset.animateTo(target, SettleSpec, initialVelocity = velocity)
                        when {
                            target < 0f -> currentOnNextWeek()
                            target > 0f -> currentOnPreviousWeek()
                        }
                        dragOffset = 0f
                        isSettling = false
                    }
                },
            ),
    ) {
        weeks.previous?.let { WeekPage(page = -1, offset = offset) { week(it) } }
        WeekPage(page = 0, offset = offset) { week(weeks.current) }
        weeks.next?.let { WeekPage(page = 1, offset = offset) { week(it) } }
    }
}

@Composable
private fun WeekPage(page: Int, offset: () -> Float, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) {
                placeable.place((offset() + page * placeable.width).roundToInt(), 0)
            }
        },
    ) {
        content()
    }
}
