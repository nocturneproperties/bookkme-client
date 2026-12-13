package me.bookk.feature.analytics.presentation.screen.figures

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import library.money.api.Money
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsServiceFigure
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeam
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTotals
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodLabels

internal class AnalyticsFiguresRenderer(
    dateLocalizer: DateLocalizer,
) {
    private val labels = AnalyticsPeriodLabels(dateLocalizer)
    private val dayFormat = dateLocalizer.strict(DAY_PATTERN, respectUserSettings = true)
    private val weekdayFormat = dateLocalizer.strict(WEEKDAY_PATTERN, respectUserSettings = true)

    fun headlines(figures: AnalyticsFigures, team: AnalyticsTeamContext?): UIAnalyticsHeadlines {
        val current = figures.current
        val previous = figures.previous
        return UIAnalyticsHeadlines(
            listOf(
                UIAnalyticsHeadline(
                    id = "revenue",
                    title = AnalyticsRes.strings.analytics_revenue.desc(),
                    value = AnalyticsFormat.money(current.earned),
                    change = AnalyticsFormat.moneyRatioChange(current.earned, previous.earned),
                    note = team?.revenueSharePercent?.let {
                        AnalyticsRes.strings.analytics_share_of_business.format(
                            AnalyticsFormat.wholePercent(it),
                        )
                    },
                ),
                UIAnalyticsHeadline(
                    id = "completed",
                    title = AnalyticsRes.strings.analytics_completed.desc(),
                    value = current.completed.toString().desc(),
                    change = AnalyticsFormat.countChange(
                        current.completed,
                        previous.completed,
                        lowerIsBetter = false,
                    ),
                    note = team?.averageCompleted?.let {
                        AnalyticsRes.strings.analytics_team_average.format(it.roundedText())
                    },
                ),
                UIAnalyticsHeadline(
                    id = "no_show_rate",
                    title = AnalyticsRes.strings.analytics_no_show_rate.desc(),
                    value = AnalyticsFormat.percentOrMissing(current.noShowRate),
                    change = AnalyticsFormat.pointsChange(
                        current.noShowRate,
                        previous.noShowRate,
                        lowerIsBetter = true,
                    ),
                    note = team?.let { teamNote(it.noShowRate) },
                ),
                UIAnalyticsHeadline(
                    id = "occupancy",
                    title = AnalyticsRes.strings.analytics_occupancy.desc(),
                    value = AnalyticsFormat.percentOrMissing(current.occupancy),
                    change = AnalyticsFormat.pointsChange(
                        current.occupancy,
                        previous.occupancy,
                        lowerIsBetter = false,
                    ),
                    note = team?.let { teamNote(it.occupancy) },
                ),
            ),
        )
    }

    fun revenue(figures: AnalyticsFigures): UIAnalyticsRevenue {
        val earned = figures.current.earned
        val ahead = figures.bookedAhead
        val total = figures.onTrackFor ?: earned
        val previous = figures.previous.earned
        val scale = maxOf(total.value, previous.value).coerceAtLeast(1) * BAR_HEADROOM
        val previousLabel = AnalyticsFormat.money(previous)
        return UIAnalyticsRevenue(
            title = revenueTitle(figures, total),
            subtitle = revenueSubtitle(figures, total),
            earnedFraction = (earned.value / scale).toFloat(),
            aheadFraction = ((ahead?.value?.value ?: 0L) / scale).toFloat(),
            marker = previous.takeIf { it.value > 0 }?.let {
                UIAnalyticsMarker(
                    fraction = (it.value / scale).toFloat(),
                    label = AnalyticsRes.strings.analytics_previous_marker.format(
                        labels.title(figures.period.previous(), figures.today),
                        previousLabel,
                    ),
                )
            },
            earned = earnedLegend(figures),
            bookedAhead = bookedAheadLegend(figures),
            figures = revenueFigures(figures),
            summary = AnalyticsRes.strings.analytics_revenue_description.format(
                AnalyticsFormat.money(earned),
                AnalyticsFormat.money(ahead?.value ?: Money(0L, earned.currencyType)),
                previousLabel,
            ),
        )
    }

    fun outcomes(totals: AnalyticsTotals, resolve: UIAnalyticsResolve?): UIAnalyticsOutcomes {
        val outcomes = listOf(
            Outcome(
                "completed",
                AnalyticsRes.strings.analytics_outcome_completed.desc(),
                totals.completed,
                ColorToken.ChartBlue,
            ),
            Outcome(
                "cancelled",
                AnalyticsRes.strings.analytics_outcome_cancelled.desc(),
                totals.cancelled,
                ColorToken.ChartOrange,
            ),
            Outcome(
                "no_show",
                AnalyticsRes.strings.analytics_outcome_no_show.desc(),
                totals.noShow,
                ColorToken.ChartPurple,
            ),
            Outcome(
                "unresolved",
                AnalyticsRes.strings.analytics_outcome_unresolved.desc(),
                totals.unresolved,
                ColorToken.ChartGray,
            ),
            Outcome(
                "scheduled",
                AnalyticsRes.strings.analytics_outcome_scheduled.desc(),
                totals.scheduled,
                ColorToken.ChartTeal,
            ),
        )
        return UIAnalyticsOutcomes(
            title = AnalyticsRes.strings.analytics_outcomes_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_outcomes_subtitle.format(totals.appointments),
            segments = outcomes.map { UIAnalyticsSegment(it.id, it.count.toFloat(), it.color) },
            legend = outcomes.filter { it.id != "scheduled" || it.count > 0 }.map {
                UIAnalyticsLegendItem(
                    it.id,
                    it.label,
                    it.count.toString().desc(),
                    it.color,
                    isStriped = false,
                )
            },
            figures = listOf(
                UIAnalyticsFigure(
                    id = "last_minute",
                    value = totals.lastMinuteCancellations.toString().desc(),
                    label = AnalyticsRes.strings.analytics_last_minute_cancellations.desc(),
                    note = null,
                    valueColor = ColorToken.PrimaryText,
                ),
                UIAnalyticsFigure(
                    id = "lead_time",
                    value = AnalyticsFormat.days(totals.medianLeadTimeDays),
                    label = AnalyticsRes.strings.analytics_lead_time.desc(),
                    note = null,
                    valueColor = ColorToken.PrimaryText,
                ),
            ),
            summary = AnalyticsRes.strings.analytics_outcomes_description.format(
                totals.completed,
                totals.cancelled,
                totals.noShow,
                totals.unresolved,
                totals.scheduled,
            ),
            resolve = resolve,
        )
    }

    fun online(figures: AnalyticsFigures): UIAnalyticsOnline {
        val share = figures.current.onlineShare ?: 0.0
        val requests = figures.requests
        val lines = if (requests == null) {
            listOf(AnalyticsRes.strings.analytics_requests_unavailable.desc())
        } else {
            listOfNotNull(
                AnalyticsRes.strings.analytics_requests.format(requests.created),
                requests.expired?.takeIf {
                    it > 0
                }?.let { AnalyticsRes.strings.analytics_requests_expired.format(it) },
            )
        }
        return UIAnalyticsOnline(
            title = AnalyticsRes.strings.analytics_online_title.desc(),
            share = share.toFloat(),
            shareText = AnalyticsFormat.percent(share),
            lines = lines,
            summary = AnalyticsRes.strings.analytics_online_description.format(
                AnalyticsFormat.percent(share),
            ),
        )
    }

    fun services(figures: AnalyticsFigures, isEmployee: Boolean): UIAnalyticsServices? {
        val booked = figures.services.filter { it.revenue.value > 0 }.take(TOP_SERVICES)
        if (booked.isEmpty() && figures.servicesNotBooked.isEmpty()) return null
        val subtitle = if (isEmployee) {
            AnalyticsRes.strings.analytics_services_subtitle_employee
        } else {
            AnalyticsRes.strings.analytics_services_subtitle
        }
        return UIAnalyticsServices(
            title = AnalyticsRes.strings.analytics_services_title.desc(),
            subtitle = subtitle.desc(),
            items = booked.mapIndexed { index, service -> serviceItem(index, service) },
            notBookedTitle = AnalyticsRes.strings.analytics_services_not_booked.desc(),
            notBooked = figures.servicesNotBooked.map {
                UIAnalyticsChip(it.id.toString(), it.name)
            },
        )
    }

    fun workingTime(figures: AnalyticsFigures): UIAnalyticsWorkingTime? {
        val working = figures.current.workingMinutes ?: return null
        val booked = figures.current.bookedMinutes
        val byWeekday = figures.appointmentsByWeekday
        val busiest = byWeekday.values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val firstDay = figures.today.startOfWeek()
        val weekdays = (0 until DAYS_IN_WEEK).map {
            firstDay.plus(it, DateTimeUnit.DAY)
        }.map { day ->
            val count = byWeekday[day.dayOfWeek] ?: 0
            UIAnalyticsWeekday(
                id = day.dayOfWeek.name,
                label = weekdayFormat.format(day),
                count = count.toString(),
                fraction = count.toFloat() / busiest,
            )
        }
        val bookedValue = AnalyticsRes.strings.analytics_hours_of.format(
            AnalyticsFormat.hours(booked),
            AnalyticsFormat.hours(working),
        )
        return UIAnalyticsWorkingTime(
            title = AnalyticsRes.strings.analytics_working_time_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_working_time_subtitle.desc(),
            bookedLabel = AnalyticsRes.strings.analytics_working_time_booked.desc(),
            bookedValue = bookedValue,
            fraction = (figures.current.occupancy ?: 0.0).coerceIn(0.0, 1.0).toFloat(),
            freeLeft = figures.freeMinutesLeft?.let {
                AnalyticsRes.strings.analytics_free_time_left.format(AnalyticsFormat.hours(it))
            },
            weekdaysTitle = AnalyticsRes.strings.analytics_by_weekday.desc(),
            weekdays = weekdays,
            summary = AnalyticsRes.strings.analytics_working_time_booked_description.format(
                bookedValue,
            ),
        )
    }

    fun teamSummary(team: AnalyticsTeam, onClick: () -> Unit): UIAnalyticsTeamSummary {
        val leader = team.members.firstOrNull { it.current.earned.value > 0 }
        val occupancies = team.members.mapNotNull { it.current.occupancy }
        val headline = leader?.let {
            AnalyticsRes.strings.analytics_team_leader.format(
                it.employee.shortName,
                AnalyticsFormat.money(it.current.earned),
            )
        } ?: AnalyticsRes.strings.analytics_team_no_revenue.desc()
        val details = if (occupancies.isEmpty()) {
            AnalyticsRes.strings.analytics_team_people.format(team.members.size)
        } else {
            AnalyticsRes.strings.analytics_team_people_occupancy.format(
                team.members.size,
                occupancyRange(occupancies.min(), occupancies.max()),
            )
        }
        return UIAnalyticsTeamSummary(
            title = AnalyticsRes.strings.analytics_team_title.desc(),
            initials = team.members.take(MAX_INITIALS).map {
                UIAnalyticsInitials(
                    it.employee.id.toString(),
                    it.employee.initials,
                    it.employee.color,
                )
            },
            headline = headline,
            details = details,
            onClick = onClick,
        )
    }

    fun clientsSummary(
        figures: AnalyticsClientFigures,
        newClients: Int,
        isEmployee: Boolean,
        onClick: () -> Unit,
    ): UIAnalyticsClientsSummary {
        val current = figures.current
        val title = if (isEmployee) {
            AnalyticsRes.strings.analytics_employee_clients_title
        } else {
            AnalyticsRes.strings.analytics_clients_title
        }
        return UIAnalyticsClientsSummary(
            title = title.desc(),
            stats = listOf(
                UIAnalyticsStat(
                    id = "new",
                    value = newClients.toString().desc(),
                    label = AnalyticsRes.strings.analytics_clients_new.desc(),
                ),
                UIAnalyticsStat(
                    id = "returning",
                    value = AnalyticsFormat.percentOrMissing(current.returningShare),
                    label = AnalyticsRes.strings.analytics_clients_returning.desc(),
                ),
                UIAnalyticsStat(
                    id = "lost",
                    value = current.lost.toString().desc(),
                    label = AnalyticsRes.strings.analytics_clients_lost.desc(),
                ),
            ),
            onClick = onClick,
        )
    }

    private fun revenueTitle(figures: AnalyticsFigures, total: Money): StringDesc {
        return if (figures.bookedAhead == null) {
            AnalyticsRes.strings.analytics_revenue_earned.format(AnalyticsFormat.money(total))
        } else {
            AnalyticsRes.strings.analytics_revenue_on_track.format(AnalyticsFormat.money(total))
        }
    }

    private fun revenueSubtitle(figures: AnalyticsFigures, total: Money): StringDesc {
        val comparison = AnalyticsFormat.comparison(total, figures.previous.earned)
            ?: AnalyticsRes.strings.analytics_nothing_before.desc()
        if (figures.bookedAhead == null) return comparison
        val byDate = AnalyticsRes.strings.analytics_by_date.format(
            dayFormat.format(figures.period.end),
        )
        return AnalyticsRes.strings.analytics_joined.format(byDate, comparison)
    }

    private fun earnedLegend(figures: AnalyticsFigures): UIAnalyticsLegendItem {
        return UIAnalyticsLegendItem(
            id = "earned",
            label = AnalyticsRes.strings.analytics_earned.desc(),
            value = AnalyticsFormat.money(figures.current.earned),
            color = ColorToken.ActionText,
            isStriped = false,
        )
    }

    private fun bookedAheadLegend(figures: AnalyticsFigures): UIAnalyticsLegendItem? {
        return figures.bookedAhead?.let {
            UIAnalyticsLegendItem(
                id = "ahead",
                label = AnalyticsRes.strings.analytics_booked_ahead.format(it.appointments),
                value = AnalyticsFormat.money(it.value),
                color = ColorToken.ActionText,
                isStriped = true,
            )
        }
    }

    private fun revenueFigures(figures: AnalyticsFigures): List<UIAnalyticsFigure> {
        val current = figures.current
        return listOf(
            UIAnalyticsFigure(
                id = "average_ticket",
                value =
                current.averageTicket?.let { AnalyticsFormat.money(it) }
                    ?: AnalyticsFormat.missing,
                label = AnalyticsRes.strings.analytics_average_ticket.desc(),
                note = AnalyticsFormat.moneyChange(
                    current.averageTicket,
                    figures.previous.averageTicket,
                ),
                valueColor = ColorToken.PrimaryText,
            ),
            UIAnalyticsFigure(
                id = "upsell",
                value = AnalyticsFormat.money(current.upsellValue),
                label = AnalyticsRes.strings.analytics_upsell.desc(),
                note = current.upsellShare?.let {
                    UIAnalyticsChange(
                        AnalyticsRes.strings.analytics_share_of_visits.format(
                            AnalyticsFormat.percent(it),
                        ),
                        ColorToken.SecondaryText,
                    )
                },
                valueColor = ColorToken.PrimaryText,
            ),
            UIAnalyticsFigure(
                id = "lost",
                value = AnalyticsFormat.money(current.lost),
                label = AnalyticsRes.strings.analytics_lost.desc(),
                note = null,
                valueColor = if (current.lost.value > 0) {
                    ColorToken.Error
                } else {
                    ColorToken.PrimaryText
                },
            ),
        )
    }

    private fun serviceItem(index: Int, service: AnalyticsServiceFigure): UIAnalyticsServiceItem {
        return UIAnalyticsServiceItem(
            id = service.serviceId.toString(),
            rank = (index + 1).toString(),
            name = service.name?.desc() ?: AnalyticsRes.strings.analytics_service_deleted.desc(),
            share = AnalyticsFormat.percent(service.share),
            fraction = service.share.toFloat(),
            details = AnalyticsRes.strings.analytics_service_details.format(
                service.completed,
                AnalyticsFormat.money(service.revenue),
            ),
            isFirst = index == 0,
        )
    }

    private fun teamNote(value: Double?): StringDesc? {
        return value?.let {
            AnalyticsRes.strings.analytics_team_value.format(AnalyticsFormat.percent(it))
        }
    }

    private fun occupancyRange(min: Double, max: Double): StringDesc {
        val low = AnalyticsFormat.percent(min)
        val high = AnalyticsFormat.percent(max)
        return if (low == high) low else AnalyticsRes.strings.analytics_range.format(low, high)
    }

    private fun Double.roundedText(): StringDesc {
        return kotlin.math.round(this).toInt().toString().desc()
    }

    private class Outcome(
        val id: String,
        val label: StringDesc,
        val count: Int,
        val color: ColorToken,
    )

    private companion object {
        const val DAY_PATTERN = "d MMMM"
        const val WEEKDAY_PATTERN = "EEE"
        const val BAR_HEADROOM = 1.15
        const val TOP_SERVICES = 3
        const val MAX_INITIALS = 4
        const val DAYS_IN_WEEK = 7
    }
}
