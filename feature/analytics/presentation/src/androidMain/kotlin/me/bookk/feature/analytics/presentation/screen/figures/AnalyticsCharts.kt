package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.resources.color.themed
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import kotlin.math.roundToInt

private const val STRIPE_ALPHA = 0.45f
private const val STRIPE_LIGHT_ALPHA = 0.25f
private const val FULL_CIRCLE = 360f
private const val START_ANGLE = -90f
private val SEGMENT_GAP = 2.dp

@Composable
internal fun SegmentedBar(
    segments: List<UIAnalyticsSegment>,
    description: StringDesc,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
) {
    val text = description.localized()
    val shape = MaterialTheme.shapes.extraSmall
    val fill = animateFloatAsState(
        if (segments.any { it.weight > 0f }) 1f else 0f,
        analyticsMotion(),
        label = "fill",
    )
    val shares = rememberSegmentTargets(segments).map { target ->
        key(target.segment.id) { target.segment.color.themed to animatedShare(target) }
    }
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics { contentDescription = text },
    ) {
        val total = shares.sumOf { it.second.value.toDouble() }.toFloat()
        if (total > 0f) {
            drawSegments(
                shares.map { (color, share) ->
                    color to share.value / total * fill.value
                },
                shape,
            )
        }
    }
}

@Composable
private fun animatedShare(target: SegmentTarget): Animatable<Float, AnimationVector1D> {
    val share = remember { Animatable(if (target.isFirstShown) target.share else 0f) }
    LaunchedEffect(target.share) { share.animateTo(target.share, analyticsMotion()) }
    return share
}

private fun DrawScope.drawSegments(fractions: List<Pair<Color, Float>>, shape: Shape) {
    val gap = SEGMENT_GAP.toPx()
    val filled = fractions.sumOf { it.second.toDouble() }.toFloat() * size.width
    val outline = shape.createOutline(Size(filled, size.height), layoutDirection, this)
    clipPath(Path().apply { addOutline(outline) }) {
        var start = 0f
        fractions.forEach { (color, fraction) ->
            val width = fraction * size.width
            val inset = minOf(gap, width / 2, filled - start - width).coerceAtLeast(0f)
            drawRect(color, Offset(start, 0f), Size(width - inset, size.height))
            start += width
        }
    }
}

@Composable
private fun rememberSegmentTargets(segments: List<UIAnalyticsSegment>): List<SegmentTarget> {
    val targets = remember { SegmentTargets() }
    return remember(segments) { targets.update(segments) }
}

private data class SegmentTarget(
    val segment: UIAnalyticsSegment,
    val share: Float,
    val isFirstShown: Boolean,
)

private class SegmentTargets {
    private var shown: List<SegmentTarget> = emptyList()

    fun update(segments: List<UIAnalyticsSegment>): List<SegmentTarget> {
        val total = segments.sumOf { it.weight.toDouble() }.toFloat()
        if (total > 0f) shown = merge(segments, total)
        return shown
    }

    private fun merge(segments: List<UIAnalyticsSegment>, total: Float): List<SegmentTarget> {
        val isFirstShown = shown.isEmpty()
        val visible = segments.filter { it.weight > 0f }
        val ids = visible.map { it.id }.toSet()
        val targets = visible.map {
            SegmentTarget(it, it.weight / total, isFirstShown)
        }.toMutableList()
        shown.forEachIndexed { index, target ->
            if (target.segment.id !in ids) {
                targets.add(index.coerceAtMost(targets.size), target.copy(share = 0f))
            }
        }
        return targets
    }
}

@Composable
internal fun RevenueBar(revenue: UIAnalyticsRevenue, modifier: Modifier = Modifier) {
    val description = revenue.summary.localized()
    val earnedColor = LocalColors.current.actionText
    val trackColor = LocalColors.current.background
    val markerColor = LocalColors.current.primaryText
    val earnedFraction by animateFloatAsState(
        revenue.earnedFraction,
        analyticsMotion(),
        label = "earned",
    )
    val aheadFraction by animateFloatAsState(
        revenue.aheadFraction,
        analyticsMotion(),
        label = "ahead",
    )
    val marker = rememberLatest(revenue.marker)
    val markerFraction by animateFloatAsState(
        marker?.fraction ?: 0f,
        analyticsMotion(),
        label = "marker",
    )
    val markerAlpha by animateFloatAsState(
        if (revenue.marker == null) 0f else 1f,
        analyticsMotion(),
        label = "marker alpha",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
        ) {
            val top = 8.dp.toPx()
            val barHeight = 18.dp.toPx()
            val earnedEnd = size.width * earnedFraction.coerceAtLeast(0f)
            val aheadEnd = earnedEnd + size.width * aheadFraction.coerceAtLeast(0f)
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, top),
                size = Size(size.width, barHeight),
                cornerRadius = CornerRadius(5.dp.toPx()),
            )
            val filled = Path().apply {
                addRoundRect(
                    RoundRect(0f, top, aheadEnd, top + barHeight, CornerRadius(5.dp.toPx())),
                )
            }
            clipPath(filled) {
                drawRect(
                    color = earnedColor.copy(alpha = STRIPE_LIGHT_ALPHA),
                    topLeft = Offset(earnedEnd, top),
                    size = Size(aheadEnd - earnedEnd, barHeight),
                )
                drawStripes(
                    earnedColor.copy(alpha = STRIPE_ALPHA),
                    earnedEnd,
                    top,
                    aheadEnd,
                    barHeight,
                )
                drawRect(
                    color = earnedColor,
                    topLeft = Offset(0f, top),
                    size = Size(earnedEnd, barHeight),
                )
            }
            val markerX = size.width * markerFraction
            drawLine(
                markerColor.copy(alpha = markerAlpha),
                Offset(markerX, 0f),
                Offset(markerX, size.height),
                strokeWidth = 2.dp.toPx(),
            )
        }
        MarkerLabel(
            label = marker?.label,
            fraction = markerFraction,
            modifier = Modifier.alpha(markerAlpha),
        )
    }
}

@Composable
internal fun <T : Any> rememberLatest(value: T?): T? {
    val latest = remember { Latest<T>() }
    if (value != null) latest.value = value
    return latest.value
}

private class Latest<T : Any> {
    var value: T? = null
}

private fun DrawScope.drawStripes(
    color: Color,
    start: Float,
    top: Float,
    end: Float,
    height: Float,
) {
    val step = 8.dp.toPx()
    var x = start - height
    while (x < end) {
        drawLine(
            color = color,
            start = Offset(x, top + height),
            end = Offset(x + height, top),
            strokeWidth = 3.dp.toPx(),
        )
        x += step
    }
}

@Composable
private fun MarkerLabel(label: StringDesc?, fraction: Float, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier
            .padding(top = 2.dp)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints.copy(minWidth = 0))
                val width = constraints.maxWidth
                layout(width, placeable.height) {
                    val centered = (width * fraction - placeable.width / 2f).roundToInt()
                    placeable.place(centered.coerceIn(0, maxOf(width - placeable.width, 0)), 0)
                }
            },
        text = label?.localized().orEmpty(),
        style = MaterialTheme.typography.labelSmall.primary(),
        maxLines = 1,
    )
}

@Composable
internal fun ShareRing(
    fraction: Float,
    text: StringDesc,
    description: StringDesc,
    modifier: Modifier = Modifier,
) {
    val trackColor = LocalColors.current.background
    val color = LocalColors.current.actionText
    val label = description.localized()
    val sweep by animateFloatAsState(fraction, analyticsMotion(), label = "share")
    Box(
        modifier = modifier
            .size(92.dp)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(92.dp)) {
            val stroke = 10.dp.toPx()
            drawCircle(
                color = trackColor,
                style = Stroke(stroke),
                radius =
                (size.minDimension - stroke) / 2,
            )
            drawArc(
                color = color,
                startAngle = START_ANGLE,
                sweepAngle = FULL_CIRCLE * sweep.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        AnimatedContent(
            targetState = text,
            transitionSpec = {
                fadeIn(analyticsMotion()) togetherWith fadeOut(analyticsMotion()) using null
            },
            label = "share text",
        ) {
            Text(
                text = it.localized(),
                style = MaterialTheme.typography.titleLarge.primary(),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
internal fun ProgressLine(fraction: Float, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val shownFraction by animateFloatAsState(
        fraction.coerceIn(0f, 1f),
        analyticsMotion(),
        label = "progress",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(LocalColors.current.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(shownFraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(height / 2))
                .background(LocalColors.current.actionText),
        )
    }
}

@Composable
internal fun Swatch(color: Color, isStriped: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (isStriped) color.copy(alpha = STRIPE_ALPHA) else color),
    )
}

@Composable
internal fun WeekdayBars(weekdays: List<UIAnalyticsWeekday>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        weekdays.forEach {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
            ) {
                Text(text = it.count, style = MaterialTheme.typography.labelSmall.primary())
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height((56 * it.fraction).dp.coerceAtLeast(2.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .background(LocalColors.current.actionText),
                )
                Text(text = it.label, style = MaterialTheme.typography.labelSmall.primary())
            }
        }
    }
}
