package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics

private val LocalIsShown = compositionLocalOf { true }
private val NoClick: () -> Unit = {}

@Composable
internal fun Fading(
    isShown: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val fade by animateFloatAsState(if (isShown) 1f else 0f, analyticsMotion(), label = "fade")
    val isParentShown = LocalIsShown.current
    Box(
        modifier = modifier
            .graphicsLayer { alpha = fade }
            .then(if (isShown) Modifier else Modifier.clearAndSetSemantics {}),
    ) {
        CompositionLocalProvider(
            LocalIsShown provides (isShown && isParentShown),
            content = content,
        )
    }
}

@Composable
internal fun <T : Any> FadingSlot(
    value: T?,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val shown = rememberLatest(value)
    if (shown != null) {
        Fading(isShown = value != null, modifier = modifier) { content(shown) }
    }
}

@Composable
internal fun <T : Any> FadingSlots(items: List<T>, content: @Composable (T) -> Unit) {
    val peak = remember { Peak() }
    peak.count = maxOf(peak.count, items.size)
    repeat(peak.count) { index ->
        FadingSlot(items.getOrNull(index), content = content)
    }
}

@Composable
internal fun (() -> Unit).whenShown(): () -> Unit {
    return if (LocalIsShown.current) this else NoClick
}

private class Peak {
    var count = 0
}
