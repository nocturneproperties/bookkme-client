package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object GuideCatalog {
    val business = listOf(
        GuideChapter(
            "getting-started",
            SiteRes.strings.site_guides_chapter_getting_started.desc(),
            listOf(
                GettingStartedGuides.createAccount,
                GettingStartedGuides.signIn,
                GettingStartedGuides.yourFirstBusiness,
                GettingStartedGuides.setUpOnlineBooking,
            ),
        ),
        GuideChapter(
            "appointments",
            SiteRes.strings.site_guides_chapter_appointments.desc(),
            listOf(
                AppointmentGuides.checkCalendar,
                AppointmentGuides.createAppointment,
                AppointmentGuides.answerBookingRequests,
                AppointmentGuides.rescheduleAppointment,
                AppointmentGuides.editAppointment,
                AppointmentGuides.cancelAppointment,
                AppointmentGuides.completeAppointment,
                AppointmentGuides.markNoShow,
                AppointmentGuides.browseHistory,
                AppointmentGuides.setBookingRules,
            ),
        ),
        GuideChapter(
            "clients",
            SiteRes.strings.site_guides_chapter_clients.desc(),
            listOf(
                ClientGuides.addClient,
                ClientGuides.importClients,
                ClientGuides.editClient,
                ClientGuides.deleteClient,
            ),
        ),
        GuideChapter(
            "services",
            SiteRes.strings.site_guides_chapter_services.desc(),
            listOf(
                ServiceGuides.addService,
                ServiceGuides.editService,
            ),
        ),
        GuideChapter(
            "team",
            SiteRes.strings.site_guides_chapter_team.desc(),
            listOf(
                TeamGuides.inviteEmployee,
                TeamGuides.setUpEmployee,
                TeamGuides.suspendEmployee,
            ),
        ),
        GuideChapter(
            "business",
            SiteRes.strings.site_guides_chapter_business.desc(),
            listOf(
                BusinessGuides.editProfile,
                BusinessGuides.workHours,
                BusinessGuides.bookingLink,
                BusinessGuides.clientDataRetention,
                BusinessGuides.exportData,
                BusinessGuides.createBusiness,
                BusinessGuides.joinBusiness,
            ),
        ),
        GuideChapter(
            "account",
            SiteRes.strings.site_guides_chapter_account.desc(),
            listOf(
                AccountGuides.editProfile,
                AccountGuides.changeEmail,
                AccountGuides.managePasskeys,
                AccountGuides.notifications,
                AccountGuides.privacy,
                AccountGuides.exportPersonalData,
                AccountGuides.deleteAccount,
                AccountGuides.appearance,
            ),
        ),
    )

    val clients = listOf(
        GuideChapter(
            "getting-started",
            SiteRes.strings.site_guides_chapter_getting_started.desc(),
            listOf(
                ClientGettingStartedGuides.openBookingLink,
                ClientGettingStartedGuides.createAccount,
            ),
        ),
        GuideChapter(
            "booking",
            SiteRes.strings.site_guides_chapter_booking.desc(),
            listOf(
                ClientBookingGuides.bookVisit,
                ClientBookingGuides.bookAgain,
            ),
        ),
        GuideChapter(
            "bookings",
            SiteRes.strings.site_guides_chapter_your_bookings.desc(),
            listOf(
                ClientBookingsGuides.checkBookings,
                ClientBookingsGuides.withdrawRequest,
            ),
        ),
        GuideChapter(
            "account",
            SiteRes.strings.site_guides_chapter_account.desc(),
            listOf(
                ClientAccountGuides.bookingProfile,
                ClientAccountGuides.changeEmail,
                ClientAccountGuides.notifications,
            ),
        ),
        GuideChapter(
            "privacy",
            SiteRes.strings.site_guides_chapter_privacy.desc(),
            listOf(
                ClientPrivacyGuides.legalDocuments,
                ClientPrivacyGuides.exportPersonalData,
                ClientPrivacyGuides.deleteAccount,
            ),
        ),
    )

    fun chapters(audience: GuideAudience): List<GuideChapter> {
        return when (audience) {
            GuideAudience.BUSINESS -> business
            GuideAudience.CLIENTS -> clients
        }
    }

    fun findGuide(audience: GuideAudience, slug: String): Guide? {
        return chapters(audience)
            .flatMap { it.guides }
            .firstOrNull { it.slug == slug }
    }

    fun publishedGuides(audience: GuideAudience, slugs: List<String>): List<Guide> {
        return slugs.mapNotNull { findGuide(audience, it) }
    }

    fun chapterOf(audience: GuideAudience, guide: Guide): GuideChapter? {
        return chapters(audience).firstOrNull { it.contains(guide) }
    }
}
