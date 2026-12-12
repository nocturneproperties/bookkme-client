package me.bookk.feature.analytics.presentation.screen.figures

import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.feature.analytics.domain.api.entity.AnalyticsEmployee
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeam
import kotlin.uuid.Uuid

internal data class AnalyticsTeamContext(
    val revenueShare: Double?,
    val averageCompleted: Double?,
    val noShowRate: Double?,
    val occupancy: Double?,
) {
    companion object {
        fun of(team: AnalyticsTeam, employeeId: Uuid): AnalyticsTeamContext {
            return AnalyticsTeamContext(
                revenueShare = team.members.firstOrNull {
                    it.employee.id == employeeId
                }?.revenueShare,
                averageCompleted = team.averageCompleted,
                noShowRate = team.total.noShowRate,
                occupancy = team.total.occupancy,
            )
        }
    }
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
