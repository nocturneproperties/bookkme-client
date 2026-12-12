package me.bookk.designsystem.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import kotlin.math.roundToInt

@Composable
fun HidingAppBarScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val behavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(behavior.nestedScrollConnection),
        topBar = { HidingTopBar(behavior.state, topBar) },
        content = content,
    )
}

@Composable
private fun HidingTopBar(state: TopAppBarState, content: @Composable () -> Unit) {
    Layout(content = content, modifier = Modifier.clipToBounds()) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
        val width = placeables.maxOfOrNull { it.width } ?: 0
        val height = placeables.maxOfOrNull { it.height } ?: 0
        val limit = -height.toFloat()
        if (state.heightOffsetLimit != limit) {
            state.heightOffsetLimit = limit
        }
        val offset = state.heightOffset.roundToInt().coerceIn(-height, 0)
        layout(width, height + offset) {
            placeables.forEach { it.place(0, offset) }
        }
    }
}
