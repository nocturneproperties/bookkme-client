package me.bookk.site.landing.business

import dev.icerock.moko.resources.StringResource
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import me.bookk.site.landing.clients.ClientDemoGroup
import me.bookk.site.landing.clients.ClientDemoKind
import me.bookk.site.landing.clients.ClientDemoPerson
import me.bookk.site.landing.clients.ClientDemoService
import me.bookk.site.landing.clients.business
import me.bookk.site.resources.SiteRes

enum class FeaturePreview {
    APPOINTMENTS,
    REQUESTS,
    CLIENTS,
    SERVICES,
    TEAM,
    BUSINESSES,
}

class SampleAppointment(
    val time: LocalTime,
    val client: ClientDemoPerson,
    val service: ClientDemoService,
)

class SampleRequest(
    val client: ClientDemoPerson,
    val start: LocalDateTime,
    val service: ClientDemoService,
)

class FeatureSamples(
    val week: List<LocalDate>,
    val selectedDay: LocalDate,
    val appointments: List<SampleAppointment>,
    val request: SampleRequest,
    val clients: List<ClientDemoPerson>,
    val serviceGroups: List<ClientDemoGroup>,
    val team: List<ClientDemoPerson>,
    val businesses: List<StringResource>,
    val createBusiness: StringResource,
    val joinBusiness: StringResource,
)

private const val DAYS_IN_WEEK = 7
private const val SELECTED_DAY_INDEX = 3

fun featureSamples(): FeatureSamples {
    val strings = SiteRes.strings
    val studio = ClientDemoKind.BEAUTY.business()
    val hair = studio.groups.first().services
    val beard = studio.groups.last().services
    val clients = listOf(
        ClientDemoPerson(
            strings.site_clients_demo_lessons_first_name,
            strings.site_clients_demo_lessons_first_last_name,
        ),
        ClientDemoPerson(
            strings.site_clients_demo_fitness_first_name,
            strings.site_clients_demo_fitness_first_last_name,
        ),
        ClientDemoPerson(
            strings.site_clients_demo_health_first_name,
            strings.site_clients_demo_health_first_last_name,
        ),
        ClientDemoPerson(
            strings.site_clients_demo_health_second_name,
            strings.site_clients_demo_health_second_last_name,
        ),
    )
    val monday = LocalDate(2026, 11, 16)
    val week = List(DAYS_IN_WEEK) { monday.plus(DatePeriod(days = it)) }
    val selectedDay = week[SELECTED_DAY_INDEX]
    return FeatureSamples(
        week = week,
        selectedDay = selectedDay,
        appointments = listOf(
            SampleAppointment(LocalTime(10, 0), clients[1], hair.first()),
            SampleAppointment(LocalTime(12, 30), clients[2], hair.last()),
        ),
        request = SampleRequest(clients[3], selectedDay.atTime(15, 30), beard.first()),
        clients = clients,
        serviceGroups = studio.groups,
        team = studio.people,
        businesses = listOf(studio.name, strings.site_clients_demo_fitness_business),
        createBusiness = strings.site_guides_row_create_business,
        joinBusiness = strings.site_guides_row_join_business,
    )
}
