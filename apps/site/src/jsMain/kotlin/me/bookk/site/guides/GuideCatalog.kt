package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object GuideCatalog {
    val business = listOf(
        GuideChapter(
            "appointments",
            SiteRes.strings.site_guides_chapter_appointments.desc(),
            listOf(
                AppointmentGuides.createAppointment,
                AppointmentGuides.answerBookingRequests,
                AppointmentGuides.rescheduleAppointment,
                AppointmentGuides.cancelAppointment,
                AppointmentGuides.completeAppointment,
                AppointmentGuides.markNoShow,
                AppointmentGuides.browseHistory,
                AppointmentGuides.setBookingRules,
            ),
        ),
    )

    val clients = emptyList<GuideChapter>()

    fun chapters(audience: GuideAudience): List<GuideChapter> {
        return when (audience) {
            GuideAudience.BUSINESS -> business
            GuideAudience.CLIENTS -> clients
        }
    }

    fun findBusinessGuide(slug: String): Guide? {
        return business
            .flatMap { it.guides }
            .firstOrNull { it.slug == slug }
    }

    fun publishedBusinessGuides(slugs: List<String>): List<Guide> {
        return slugs.mapNotNull { findBusinessGuide(it) }
    }

    fun chapterOf(guide: Guide): GuideChapter? {
        return business.firstOrNull { chapter -> chapter.guides.any { it.slug == guide.slug } }
    }
}
