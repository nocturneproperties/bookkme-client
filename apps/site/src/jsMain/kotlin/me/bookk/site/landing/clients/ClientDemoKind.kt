package me.bookk.site.landing.clients

import dev.icerock.moko.resources.StringResource
import me.bookk.site.resources.SiteRes
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

enum class ClientDemoKind {
    BEAUTY,
    LESSONS,
    FITNESS,
    HEALTH,
}

fun ClientDemoKind.label(): StringResource {
    return when (this) {
        ClientDemoKind.BEAUTY -> SiteRes.strings.site_clients_demo_kind_beauty
        ClientDemoKind.LESSONS -> SiteRes.strings.site_clients_demo_kind_lessons
        ClientDemoKind.FITNESS -> SiteRes.strings.site_clients_demo_kind_fitness
        ClientDemoKind.HEALTH -> SiteRes.strings.site_clients_demo_kind_health
    }
}

fun ClientDemoKind.business(): ClientDemoBusiness {
    return when (this) {
        ClientDemoKind.BEAUTY -> beautyBusiness()
        ClientDemoKind.LESSONS -> lessonsBusiness()
        ClientDemoKind.FITNESS -> fitnessBusiness()
        ClientDemoKind.HEALTH -> healthBusiness()
    }
}

val beautyHaircutPrice = ClientDemoPrice(euros = 35, hryvnias = 600, zlotys = 80)

private fun beautyBusiness(): ClientDemoBusiness {
    val strings = SiteRes.strings
    return ClientDemoBusiness(
        name = strings.site_telegram_sample_business,
        link = strings.site_clients_demo_beauty_link,
        groups = listOf(
            ClientDemoGroup(
                strings.site_clients_demo_beauty_group_hair,
                listOf(
                    ClientDemoService(
                        strings.site_clients_demo_beauty_service_haircut,
                        45.minutes,
                        beautyHaircutPrice,
                    ),
                    ClientDemoService(
                        strings.site_clients_demo_beauty_service_coloring,
                        2.hours,
                        ClientDemoPrice(euros = 80, hryvnias = 1800, zlotys = 250),
                    ),
                ),
            ),
            ClientDemoGroup(
                strings.site_clients_demo_beauty_group_beard,
                listOf(
                    ClientDemoService(
                        strings.site_clients_demo_beauty_service_beard_trim,
                        20.minutes,
                        ClientDemoPrice(euros = 15, hryvnias = 300, zlotys = 40),
                    ),
                ),
            ),
        ),
        people = listOf(
            ClientDemoPerson(
                strings.site_clients_demo_beauty_first_name,
                strings.site_clients_demo_beauty_first_last_name,
            ),
            ClientDemoPerson(
                strings.site_clients_demo_beauty_second_name,
                strings.site_clients_demo_beauty_second_last_name,
            ),
        ),
    )
}

private fun lessonsBusiness(): ClientDemoBusiness {
    val strings = SiteRes.strings
    return ClientDemoBusiness(
        name = strings.site_clients_demo_lessons_business,
        link = strings.site_clients_demo_lessons_link,
        groups = listOf(
            ClientDemoGroup(
                strings.site_clients_demo_lessons_group_lessons,
                listOf(
                    ClientDemoService(
                        strings.site_clients_demo_lessons_service_trial,
                        30.minutes,
                        ClientDemoPrice(euros = 10, hryvnias = 200, zlotys = 40),
                    ),
                    ClientDemoService(
                        strings.site_clients_demo_lessons_service_lesson,
                        1.hours,
                        ClientDemoPrice(euros = 25, hryvnias = 500, zlotys = 100),
                    ),
                ),
            ),
            ClientDemoGroup(
                strings.site_clients_demo_lessons_group_exams,
                listOf(
                    ClientDemoService(
                        strings.site_clients_demo_lessons_service_exam,
                        90.minutes,
                        ClientDemoPrice(euros = 35, hryvnias = 700, zlotys = 140),
                    ),
                ),
            ),
        ),
        people = listOf(
            ClientDemoPerson(
                strings.site_clients_demo_lessons_first_name,
                strings.site_clients_demo_lessons_first_last_name,
            ),
            ClientDemoPerson(
                strings.site_clients_demo_lessons_second_name,
                strings.site_clients_demo_lessons_second_last_name,
            ),
        ),
    )
}

private fun fitnessBusiness(): ClientDemoBusiness {
    val strings = SiteRes.strings
    return ClientDemoBusiness(
        name = strings.site_clients_demo_fitness_business,
        link = strings.site_clients_demo_fitness_link,
        groups = listOf(
            ClientDemoGroup(
                strings.site_clients_demo_fitness_group_training,
                listOf(
                    ClientDemoService(
                        strings.site_clients_demo_fitness_service_personal,
                        1.hours,
                        ClientDemoPrice(euros = 30, hryvnias = 700, zlotys = 150),
                    ),
                    ClientDemoService(
                        strings.site_clients_demo_fitness_service_stretching,
                        45.minutes,
                        ClientDemoPrice(euros = 20, hryvnias = 400, zlotys = 90),
                    ),
                ),
            ),
            ClientDemoGroup(
                strings.site_clients_demo_fitness_group_yoga,
                listOf(
                    ClientDemoService(
                        strings.site_clients_demo_fitness_service_yoga,
                        75.minutes,
                        ClientDemoPrice(euros = 18, hryvnias = 350, zlotys = 70),
                    ),
                ),
            ),
        ),
        people = listOf(
            ClientDemoPerson(
                strings.site_clients_demo_fitness_first_name,
                strings.site_clients_demo_fitness_first_last_name,
            ),
            ClientDemoPerson(
                strings.site_clients_demo_fitness_second_name,
                strings.site_clients_demo_fitness_second_last_name,
            ),
        ),
    )
}

private fun healthBusiness(): ClientDemoBusiness {
    val strings = SiteRes.strings
    return ClientDemoBusiness(
        name = strings.site_clients_demo_health_business,
        link = strings.site_clients_demo_health_link,
        groups = listOf(
            ClientDemoGroup(
                strings.site_clients_demo_health_group_consultations,
                listOf(
                    ClientDemoService(
                        strings.site_clients_demo_health_service_checkup,
                        30.minutes,
                        ClientDemoPrice(euros = 30, hryvnias = 500, zlotys = 150),
                    ),
                ),
            ),
            ClientDemoGroup(
                strings.site_clients_demo_health_group_hygiene,
                listOf(
                    ClientDemoService(
                        strings.site_clients_demo_health_service_cleaning,
                        45.minutes,
                        ClientDemoPrice(euros = 60, hryvnias = 1500, zlotys = 300),
                    ),
                    ClientDemoService(
                        strings.site_clients_demo_health_service_whitening,
                        1.hours,
                        ClientDemoPrice(euros = 150, hryvnias = 4000, zlotys = 800),
                    ),
                ),
            ),
        ),
        people = listOf(
            ClientDemoPerson(
                strings.site_clients_demo_health_first_name,
                strings.site_clients_demo_health_first_last_name,
            ),
            ClientDemoPerson(
                strings.site_clients_demo_health_second_name,
                strings.site_clients_demo_health_second_last_name,
            ),
        ),
    )
}
