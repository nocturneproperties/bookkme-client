package me.bookk.feature.dashboard.presentation.screen.clienthome

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import me.bookk.android.feature.dashboard.resources.DashboardRes
import me.bookk.core.config.ClientAppUrl
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.feature.appointments.domain.api.entity.SavedBusiness

internal class SavedBusinessItems(
    dateLocalizer: DateLocalizer,
    private val clientAppUrl: ClientAppUrl,
) {
    private val visitFormatter = dateLocalizer.forStyle(DateStyle.D_MMM_YYYY_RELATIVE)

    fun item(business: SavedBusiness, onClick: () -> Unit): SavedBusinessItem {
        return SavedBusinessItem(
            id = business.id.toString(),
            name = business.name,
            initials = initialsOf(business.name),
            logoUrl = business.logoPath?.let { "${clientAppUrl.value}$it" },
            subtitle = subtitle(business),
            onClick = onClick,
        )
    }

    private fun initialsOf(name: String): String {
        return name.split(' ')
            .filter { it.isNotBlank() }
            .take(INITIALS_COUNT)
            .joinToString("") { it.first().uppercase() }
    }

    private fun subtitle(business: SavedBusiness): StringDesc {
        val lastVisitAt = business.lastVisitAt
        return when {
            !business.isEnabled -> {
                DashboardRes.strings.dashboard_client_home_not_taking_bookings.desc()
            }

            lastVisitAt == null -> {
                DashboardRes.strings.dashboard_client_home_no_visits.desc()
            }

            else -> {
                val visitDate = lastVisitAt.toLocalDateTime(TimeZone.currentSystemDefault()).date
                DashboardRes.strings.dashboard_client_home_last_visit.format(
                    visitFormatter.format(visitDate),
                )
            }
        }
    }

    private companion object {
        const val INITIALS_COUNT = 2
    }
}
