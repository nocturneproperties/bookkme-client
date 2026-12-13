package me.bookk.site.landing.business

import kotlinx.datetime.LocalDate
import me.bookk.site.landing.clients.ClientDemoKind
import me.bookk.site.landing.clients.ClientDemoPerson
import me.bookk.site.landing.clients.ClientDemoPrice
import me.bookk.site.landing.clients.business

class AnalyticsSample(
    val period: LocalDate,
    val previousPeriod: LocalDate,
    val periodEnd: LocalDate,
    val revenue: SampleRevenue,
    val team: SampleTeam,
    val clients: SampleClients,
)

class SampleRevenue(
    val onTrackFor: ClientDemoPrice,
    val moreThanBefore: ClientDemoPrice,
    val earned: ClientDemoPrice,
    val earnedFraction: Double,
    val bookedAhead: ClientDemoPrice,
    val bookedAheadFraction: Double,
    val bookedAheadAppointments: Int,
    val previous: ClientDemoPrice,
    val previousFraction: Double,
    val averageTicket: ClientDemoPrice,
    val averageTicketChange: ClientDemoPrice,
    val upsell: ClientDemoPrice,
    val upsellSharePercent: Int,
    val lost: ClientDemoPrice,
)

class SampleTeam(
    val people: List<ClientDemoPerson>,
    val topEarnerRevenue: ClientDemoPrice,
    val occupancyPercent: Int,
)

class SampleClients(
    val new: Int,
    val returningSharePercent: Int,
    val lost: Int,
)

fun analyticsSample(): AnalyticsSample {
    return AnalyticsSample(
        period = LocalDate(2026, 12, 1),
        previousPeriod = LocalDate(2026, 11, 1),
        periodEnd = LocalDate(2026, 12, 31),
        revenue = sampleRevenue(),
        team = SampleTeam(
            people = ClientDemoKind.BEAUTY.business().people,
            topEarnerRevenue = ClientDemoPrice(euros = 1920, hryvnias = 32600, zlotys = 4420),
            occupancyPercent = 71,
        ),
        clients = SampleClients(new = 9, returningSharePercent = 64, lost = 2),
    )
}

private fun sampleRevenue(): SampleRevenue {
    return SampleRevenue(
        onTrackFor = ClientDemoPrice(euros = 4860, hryvnias = 82600, zlotys = 11200),
        moreThanBefore = ClientDemoPrice(euros = 420, hryvnias = 7100, zlotys = 970),
        earned = ClientDemoPrice(euros = 3140, hryvnias = 53400, zlotys = 7240),
        earnedFraction = 0.587,
        bookedAhead = ClientDemoPrice(euros = 1720, hryvnias = 29200, zlotys = 3960),
        bookedAheadFraction = 0.322,
        bookedAheadAppointments = 31,
        previous = ClientDemoPrice(euros = 4440, hryvnias = 75500, zlotys = 10230),
        previousFraction = 0.83,
        averageTicket = ClientDemoPrice(euros = 54, hryvnias = 920, zlotys = 125),
        averageTicketChange = ClientDemoPrice(euros = 3, hryvnias = 50, zlotys = 7),
        upsell = ClientDemoPrice(euros = 260, hryvnias = 4400, zlotys = 600),
        upsellSharePercent = 18,
        lost = ClientDemoPrice(euros = 190, hryvnias = 3200, zlotys = 440),
    )
}
