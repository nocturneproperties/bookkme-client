package me.bookk.feature.analytics.presentation.screen.clients

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsNoShowClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTopClient
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsDestinations.Client
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFormat
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsAccounts
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsAction
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsClientList
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsClientRow
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsComingBack
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsComparisonRow
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsFigure
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeadline
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeadlines
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsLegendItem
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsLostClients
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsNewClients
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsProgress
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSegment
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsStat
import kotlin.uuid.Uuid

internal class AnalyticsClientsRenderer(
    dateLocalizer: DateLocalizer,
) {
    private val dayFormat = dateLocalizer.strict(DAY_PATTERN, respectUserSettings = true)

    fun headlines(details: AnalyticsClientDetails): UIAnalyticsHeadlines {
        val current = details.figures.current
        val previous = details.figures.previous
        return UIAnalyticsHeadlines(
            listOf(
                countHeadline(
                    id = "new",
                    title = AnalyticsRes.strings.analytics_clients_new_title.desc(),
                    current = details.newClients,
                    previous = details.previousNewClients,
                    lowerIsBetter = false,
                ),
                notedHeadline(
                    id = "active",
                    title = AnalyticsRes.strings.analytics_clients_active.desc(),
                    value = current.active,
                    note = AnalyticsRes.strings.analytics_clients_active_note.desc(),
                ),
                countHeadline(
                    id = "lost",
                    title = AnalyticsRes.strings.analytics_clients_lost_title.desc(),
                    current = current.lost,
                    previous = previous.lost,
                    lowerIsBetter = true,
                ),
                notedHeadline(
                    id = "won_back",
                    title = AnalyticsRes.strings.analytics_clients_won_back.desc(),
                    value = current.wonBack,
                    note = AnalyticsRes.strings.analytics_clients_won_back_note.desc(),
                ),
            ),
        )
    }

    fun newClients(
        details: AnalyticsClientDetails,
        counts: AnalyticsClientCounts,
    ): UIAnalyticsNewClients {
        return UIAnalyticsNewClients(
            title = AnalyticsRes.strings.analytics_clients_new_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_new_clients_subtitle.desc(),
            segments = twoSegments(counts.newOnline, counts.newByTeam),
            legend = listOf(
                legendItem(
                    "online",
                    AnalyticsRes.strings.analytics_new_clients_online.desc(),
                    counts.newOnline.toString().desc(),
                    ONLINE_COLOR,
                ),
                legendItem(
                    "by_team",
                    AnalyticsRes.strings.analytics_new_clients_by_team.desc(),
                    counts.newByTeam.toString().desc(),
                    BY_TEAM_COLOR,
                ),
            ),
            firstVisits = UIAnalyticsStat(
                id = "first_visits",
                value = details.figures.current.firstVisits.toString().desc(),
                label = AnalyticsRes.strings.analytics_first_visits.desc(),
            ),
            summary = AnalyticsRes.strings.analytics_new_clients_description.format(
                counts.newOnline,
                counts.newByTeam,
            ),
        )
    }

    fun comingBack(totals: AnalyticsClientTotals): UIAnalyticsComingBack {
        return UIAnalyticsComingBack(
            title = AnalyticsRes.strings.analytics_coming_back_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_coming_back_subtitle.desc(),
            returning = progress(
                AnalyticsRes.strings.analytics_returning_visits_title.desc(),
                totals.returningVisits,
                totals.completedVisits,
            ),
            figures = listOf(
                figure(
                    "within_60_days",
                    AnalyticsFormat.percentOrMissing(totals.returnsWithin60DaysShare),
                    AnalyticsRes.strings.analytics_returned_within_60_days.desc(),
                ),
                figure(
                    "days_between_visits",
                    AnalyticsFormat.days(totals.medianDaysBetweenVisits),
                    AnalyticsRes.strings.analytics_days_between_visits.desc(),
                ),
            ),
        )
    }

    fun lostClients(
        details: AnalyticsClientDetails,
        onClientClick: (Client) -> Unit,
        onSeeAllClick: () -> Unit,
    ): UIAnalyticsLostClients {
        val totals = details.figures.current
        return UIAnalyticsLostClients(
            title = AnalyticsRes.strings.analytics_clients_lost_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_lost_subtitle.desc(),
            figures = listOf(
                figure(
                    "lost",
                    totals.lost.toString().desc(),
                    AnalyticsRes.strings.analytics_lost_in_period.desc(),
                ),
                figure(
                    "churn",
                    AnalyticsFormat.percentOrMissing(totals.churnRate),
                    AnalyticsRes.strings.analytics_churn_rate.desc(),
                ),
            ),
            clients = details.lostClients.map { lostClientRow(it, onClientClick) },
            seeAll = totals.lost.takeIf { it > 0 }?.let {
                UIAnalyticsAction(AnalyticsRes.strings.analytics_see_all.format(it), onSeeAllClick)
            },
        )
    }

    fun accounts(
        totals: AnalyticsClientTotals,
        counts: AnalyticsClientCounts,
    ): UIAnalyticsAccounts {
        val withAccount = counts.withAccount
        val withoutAccount = counts.withoutAccount
        return UIAnalyticsAccounts(
            title = AnalyticsRes.strings.analytics_accounts_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_accounts_subtitle.desc(),
            segments = twoSegments(withAccount, withoutAccount),
            legend = listOf(
                legendItem(
                    "with_account",
                    AnalyticsRes.strings.analytics_with_account.desc(),
                    countShare(withAccount, withAccount + withoutAccount),
                    ONLINE_COLOR,
                ),
                legendItem(
                    "without_account",
                    AnalyticsRes.strings.analytics_without_account.desc(),
                    countShare(withoutAccount, withAccount + withoutAccount),
                    BY_TEAM_COLOR,
                ),
            ),
            firstHeader = AnalyticsRes.strings.analytics_accounts_with.desc(),
            secondHeader = AnalyticsRes.strings.analytics_accounts_without.desc(),
            rows = accountRows(totals.withAccount, totals.withoutAccount),
            note = AnalyticsRes.strings.analytics_accounts_note.desc(),
            summary = AnalyticsRes.strings.analytics_accounts_description.format(
                withAccount,
                withoutAccount,
            ),
        )
    }

    fun topClients(
        clients: List<AnalyticsTopClient>,
        onClientClick: (Client) -> Unit,
    ): UIAnalyticsClientList? {
        if (clients.isEmpty()) return null

        return UIAnalyticsClientList(
            id = "top_clients",
            title = AnalyticsRes.strings.analytics_top_clients_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_top_clients_subtitle.desc(),
            clients = clients.map { topClientRow(it, onClientClick) },
        )
    }

    fun repeatedNoShows(
        clients: List<AnalyticsNoShowClient>,
        onClientClick: (Client) -> Unit,
    ): UIAnalyticsClientList? {
        if (clients.isEmpty()) return null

        return UIAnalyticsClientList(
            id = "no_shows",
            title = AnalyticsRes.strings.analytics_no_shows_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_no_shows_subtitle.desc(),
            clients = clients.map { noShowRow(it, onClientClick) },
        )
    }

    private fun countHeadline(
        id: String,
        title: StringDesc,
        current: Int,
        previous: Int,
        lowerIsBetter: Boolean,
    ): UIAnalyticsHeadline {
        return UIAnalyticsHeadline(
            id = id,
            title = title,
            value = current.toString().desc(),
            change = AnalyticsFormat.countChange(current, previous, lowerIsBetter),
            note = null,
        )
    }

    private fun notedHeadline(
        id: String,
        title: StringDesc,
        value: Int,
        note: StringDesc,
    ): UIAnalyticsHeadline {
        return UIAnalyticsHeadline(
            id = id,
            title = title,
            value = value.toString().desc(),
            change = null,
            note = note,
        )
    }

    private fun twoSegments(first: Int, second: Int): List<UIAnalyticsSegment> {
        return listOf(
            UIAnalyticsSegment("first", first.toFloat(), ONLINE_COLOR),
            UIAnalyticsSegment("second", second.toFloat(), BY_TEAM_COLOR),
        )
    }

    private fun legendItem(
        id: String,
        label: StringDesc,
        value: StringDesc,
        color: ColorToken,
    ): UIAnalyticsLegendItem {
        return UIAnalyticsLegendItem(id, label, value, color, isStriped = false)
    }

    private fun progress(label: StringDesc, part: Int, whole: Int): UIAnalyticsProgress {
        val fraction = if (whole > 0) part.toFloat() / whole else 0f
        return UIAnalyticsProgress(
            label = label,
            value = AnalyticsRes.strings.analytics_count_of.format(part, whole),
            fraction = fraction.coerceIn(0f, 1f),
        )
    }

    private fun figure(id: String, value: StringDesc, label: StringDesc): UIAnalyticsFigure {
        return UIAnalyticsFigure(
            id = id,
            value = value,
            label = label,
            note = null,
            valueColor = ColorToken.PrimaryText,
        )
    }

    private fun countShare(count: Int, total: Int): StringDesc {
        val share = if (total > 0) count.toDouble() / total else null
        return AnalyticsRes.strings.analytics_count_share.format(
            count,
            AnalyticsFormat.percentOrMissing(share),
        )
    }

    private fun accountRows(
        withAccount: AnalyticsAccountGroup,
        withoutAccount: AnalyticsAccountGroup,
    ): List<UIAnalyticsComparisonRow> {
        return listOf(
            UIAnalyticsComparisonRow(
                id = "no_show_rate",
                label = AnalyticsRes.strings.analytics_no_show_rate.desc(),
                first = AnalyticsFormat.percentOrMissing(withAccount.noShowRate),
                second = AnalyticsFormat.percentOrMissing(withoutAccount.noShowRate),
            ),
            UIAnalyticsComparisonRow(
                id = "visits_per_client",
                label = AnalyticsRes.strings.analytics_visits_per_client.desc(),
                first = visitsPerClient(withAccount),
                second = visitsPerClient(withoutAccount),
            ),
        )
    }

    private fun visitsPerClient(group: AnalyticsAccountGroup): StringDesc {
        return group.visitsPerClient?.let { AnalyticsFormat.decimal(it) } ?: AnalyticsFormat.missing
    }

    private fun lostClientRow(
        client: AnalyticsLostClient,
        onClientClick: (Client) -> Unit,
    ): UIAnalyticsClientRow {
        return clientRow(
            clientId = client.clientId,
            name = client.name,
            details = AnalyticsRes.strings.analytics_last_visit.format(
                dayFormat.format(client.lastVisit),
                client.visits,
            ),
            value = null,
            valueColor = ColorToken.PrimaryText,
            onClientClick = onClientClick,
        )
    }

    private fun topClientRow(
        client: AnalyticsTopClient,
        onClientClick: (Client) -> Unit,
    ): UIAnalyticsClientRow {
        val details = if (client.hasAccount) {
            AnalyticsRes.strings.analytics_client_visits_with_account
        } else {
            AnalyticsRes.strings.analytics_client_visits
        }
        return clientRow(
            clientId = client.clientId,
            name = client.name,
            details = details.format(client.visits),
            value = AnalyticsFormat.money(client.revenue),
            valueColor = ColorToken.PrimaryText,
            onClientClick = onClientClick,
        )
    }

    private fun noShowRow(
        client: AnalyticsNoShowClient,
        onClientClick: (Client) -> Unit,
    ): UIAnalyticsClientRow {
        return clientRow(
            clientId = client.clientId,
            name = client.name,
            details = AnalyticsRes.strings.analytics_last_no_show.format(
                dayFormat.format(client.lastNoShow),
            ),
            value = client.noShows.toString().desc(),
            valueColor = ColorToken.Error,
            onClientClick = onClientClick,
        )
    }

    private fun clientRow(
        clientId: Uuid,
        name: String?,
        details: StringDesc,
        value: StringDesc?,
        valueColor: ColorToken,
        onClientClick: (Client) -> Unit,
    ): UIAnalyticsClientRow {
        return UIAnalyticsClientRow(
            id = clientId.toString(),
            name = name?.desc(),
            details = details,
            value = value,
            valueColor = valueColor,
            onClick = { onClientClick(Client(clientId, name.orEmpty())) },
        )
    }

    private companion object {
        const val DAY_PATTERN = "d MMM"
        val ONLINE_COLOR = ColorToken.ChartBlue
        val BY_TEAM_COLOR = ColorToken.ChartOrange
    }
}
