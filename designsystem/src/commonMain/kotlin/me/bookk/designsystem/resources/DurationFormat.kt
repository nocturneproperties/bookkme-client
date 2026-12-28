package me.bookk.designsystem.resources

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.format
import me.bookk.android.designsystem.resources.DesignSystem
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

private const val MINUTES_IN_HOUR = 60

fun Duration.toStringDesc(): StringDesc {
    val hours = inWholeHours.toInt()
    val minutes = (inWholeMinutes % MINUTES_IN_HOUR).toInt()
    return when {
        hours == 0 -> DesignSystem.strings.common_duration_minutes.format(minutes)
        minutes == 0 -> DesignSystem.strings.common_duration_hours.format(hours)
        else -> DesignSystem.strings.common_duration_hours_minutes.format(hours, minutes)
    }
}

fun Duration.toStringDescWithDays(): StringDesc {
    val days = inWholeDays.toInt()
    val rest = this - days.days
    return when {
        days == 0 -> toStringDesc()
        rest == Duration.ZERO -> DesignSystem.strings.common_duration_days.format(days)
        else -> DesignSystem.strings.common_duration_days_and_rest.format(days, rest.toStringDesc())
    }
}
