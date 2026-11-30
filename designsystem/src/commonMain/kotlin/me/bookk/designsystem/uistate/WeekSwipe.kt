package me.bookk.designsystem.uistate

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

class WeekSwipe(
    private val hasPreviousWeek: Boolean,
    private val hasNextWeek: Boolean,
) {

    constructor(weeks: WeekPages<*>) : this(
        hasPreviousWeek = weeks.previous != null,
        hasNextWeek = weeks.next != null,
    )

    fun offset(translation: Float, width: Float): Float {
        val towardsMissingWeek = (translation > 0f && !hasPreviousWeek) ||
            (translation < 0f && !hasNextWeek)
        val moved = if (towardsMissingWeek) translation * EDGE_RESISTANCE else translation
        return moved.coerceIn(-width, width)
    }

    fun settledOffset(offset: Float, velocity: Float, width: Float): Float {
        return when {
            hasNextWeek && settlesAway(-offset, -velocity, width) -> -width
            hasPreviousWeek && settlesAway(offset, velocity, width) -> width
            else -> 0f
        }
    }

    fun settleMillis(offset: Float, target: Float, velocity: Float): Int {
        val distance = target - offset
        if (distance == 0f) return 0
        val speedTowardsTarget = velocity * distance.sign
        if (speedTowardsTarget <= 0f) return MAX_SETTLE_MILLIS
        val millis = EASE_OUT_INITIAL_SLOPE * abs(distance) / speedTowardsTarget * MILLIS_PER_SECOND
        return millis.roundToInt().coerceIn(MIN_SETTLE_MILLIS, MAX_SETTLE_MILLIS)
    }

    private fun settlesAway(offset: Float, velocity: Float, width: Float): Boolean {
        val flick = width * FLICK_WIDTHS_PER_SECOND
        val isFlicked = velocity > flick
        val isDraggedFar = offset > width * COMMIT_FRACTION && velocity >= -flick
        return offset > 0f && (isFlicked || isDraggedFar)
    }

    private companion object {
        const val EDGE_RESISTANCE = 0.3f
        const val COMMIT_FRACTION = 0.25f
        const val FLICK_WIDTHS_PER_SECOND = 1.5f
        const val EASE_OUT_INITIAL_SLOPE = 4f
        const val MILLIS_PER_SECOND = 1000f
        const val MIN_SETTLE_MILLIS = 150
        const val MAX_SETTLE_MILLIS = 400
    }
}
