package me.bookk.feature.analytics.presentation.screen.figures

import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.feature.analytics.domain.api.entity.AnalyticsEmployee
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeam
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.uuid.Uuid

internal data class AnalyticsTeamContext(
    val revenueSharePercent: Int?,
    val averageCompleted: Double?,
    val noShowRate: Double?,
    val occupancy: Double?,
) {
    companion object {
        fun of(team: AnalyticsTeam, employeeId: Uuid): AnalyticsTeamContext {
            return AnalyticsTeamContext(
                revenueSharePercent = team.revenueSharePercents()[employeeId],
                averageCompleted = team.averageCompleted,
                noShowRate = team.total.noShowRate,
                occupancy = team.total.occupancy,
            )
        }
    }
}

private const val PERCENT = 100

internal fun AnalyticsTeam.revenueSharePercents(): Map<Uuid, Int> {
    val exact = members.associate { it.employee.id to it.revenueShare * PERCENT }
    val rounded = exact.mapValues { floor(it.value).toInt() }
    val missing = exact.values.sum().roundToInt() - rounded.values.sum()
    val raised = exact.keys
        .sortedByDescending { exact.getValue(it) - rounded.getValue(it) }
        .take(missing)
        .toSet()
    return rounded.mapValues { (id, percent) -> if (id in raised) percent + 1 else percent }
}

private val memberColors = listOf(
    ColorToken.ChartBlue,
    ColorToken.ChartOrange,
    ColorToken.ChartPurple,
    ColorToken.ChartTeal,
    ColorToken.ChartPink,
)

internal val AnalyticsEmployee.color: ColorToken
    get() {
        return memberColors[position % memberColors.size]
    }

internal val AnalyticsEmployee.shortName: String
    get() {
        val initial = lastName.firstOrNull()?.let { " $it." }.orEmpty()
        return "$name$initial"
    }

internal val AnalyticsEmployee.initials: String
    get() {
        return listOfNotNull(
            name.firstOrNull(),
            lastName.firstOrNull(),
        ).joinToString("").uppercase()
    }

internal val AnalyticsEmployee.fullName: String
    get() {
        return "$name $lastName".trim()
    }
