package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

object GuideCatalog {
    val business = listOf(
        GuideChapter(
            id = "getting-started",
            title = SiteRes.strings.site_guides_chapter_getting_started.desc(),
            description = SiteRes.strings.site_guides_chapter_getting_started_description.desc(),
            icon = SiteRes.images.material_rocket_launch,
            guides = listOf(
                GettingStartedGuides.tryDemo,
                GettingStartedGuides.keepDemo,
                GettingStartedGuides.createAccount,
                GettingStartedGuides.signIn,
                GettingStartedGuides.yourFirstBusiness,
                GettingStartedGuides.setUpOnlineBooking,
            ),
        ),
        GuideChapter(
            id = "appointments",
            title = SiteRes.strings.site_guides_chapter_appointments.desc(),
            description = SiteRes.strings.site_guides_chapter_appointments_description.desc(),
            icon = SiteRes.images.material_calendar_today,
            guides = listOf(
                AppointmentGuides.checkCalendar,
                AppointmentGuides.createAppointment,
                AppointmentGuides.answerBookingRequests,
                AppointmentGuides.changeBookingRequest,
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
            id = "clients",
            title = SiteRes.strings.site_guides_chapter_clients.desc(),
            description = SiteRes.strings.site_guides_chapter_clients_description.desc(),
            icon = DesignSystem.images.material_people,
            guides = listOf(
                ClientGuides.addClient,
                ClientGuides.importClients,
                ClientGuides.editClient,
                ClientGuides.suspendClient,
                ClientGuides.deleteClient,
            ),
        ),
        GuideChapter(
            id = "services",
            title = SiteRes.strings.site_guides_chapter_services.desc(),
            description = SiteRes.strings.site_guides_chapter_services_description.desc(),
            icon = DesignSystem.images.material_category,
            guides = listOf(
                ServiceGuides.addService,
                ServiceGuides.editService,
            ),
        ),
        GuideChapter(
            id = "team",
            title = SiteRes.strings.site_guides_chapter_team.desc(),
            description = SiteRes.strings.site_guides_chapter_team_description.desc(),
            icon = DesignSystem.images.material_badge,
            guides = listOf(
                TeamGuides.inviteEmployee,
                TeamGuides.setUpEmployee,
                TeamGuides.suspendEmployee,
            ),
        ),
        GuideChapter(
            id = "business",
            title = SiteRes.strings.site_guides_chapter_business.desc(),
            description = SiteRes.strings.site_guides_chapter_business_description.desc(),
            icon = SiteRes.images.material_storefront,
            guides = listOf(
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
            id = "account",
            title = SiteRes.strings.site_guides_chapter_account.desc(),
            description = SiteRes.strings.site_guides_chapter_account_description.desc(),
            icon = DesignSystem.images.material_settings,
            guides = listOf(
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
            id = "getting-started",
            title = SiteRes.strings.site_guides_chapter_getting_started.desc(),
            description =
            SiteRes.strings.site_guides_chapter_client_getting_started_description.desc(),
            icon = SiteRes.images.material_rocket_launch,
            guides = listOf(
                ClientGettingStartedGuides.openBookingLink,
                ClientGettingStartedGuides.createAccount,
            ),
        ),
        GuideChapter(
            id = "booking",
            title = SiteRes.strings.site_guides_chapter_booking.desc(),
            description = SiteRes.strings.site_guides_chapter_booking_description.desc(),
            icon = SiteRes.images.material_event_available,
            guides = listOf(
                ClientBookingGuides.bookVisit,
                ClientBookingGuides.bookAgain,
            ),
        ),
        GuideChapter(
            id = "bookings",
            title = SiteRes.strings.site_guides_chapter_your_bookings.desc(),
            description = SiteRes.strings.site_guides_chapter_your_bookings_description.desc(),
            icon = SiteRes.images.material_event_note,
            guides = listOf(
                ClientBookingsGuides.checkBookings,
                ClientBookingsGuides.withdrawRequest,
            ),
        ),
        GuideChapter(
            id = "account",
            title = SiteRes.strings.site_guides_chapter_account.desc(),
            description = SiteRes.strings.site_guides_chapter_client_account_description.desc(),
            icon = SiteRes.images.material_person,
            guides = listOf(
                ClientAccountGuides.bookingProfile,
                ClientAccountGuides.changeEmail,
                ClientAccountGuides.notifications,
            ),
        ),
        GuideChapter(
            id = "privacy",
            title = SiteRes.strings.site_guides_chapter_privacy.desc(),
            description = SiteRes.strings.site_guides_chapter_privacy_description.desc(),
            icon = DesignSystem.images.material_shield,
            guides = listOf(
                ClientPrivacyGuides.legalDocuments,
                ClientPrivacyGuides.exportPersonalData,
                ClientPrivacyGuides.deleteAccount,
            ),
        ),
    )

    private val businessEverydayTasks = listOf(
        EverydayTask(AppointmentGuides.createAppointment, SiteRes.images.material_edit_calendar),
        EverydayTask(AppointmentGuides.answerBookingRequests, DesignSystem.images.material_inbox),
        EverydayTask(AppointmentGuides.rescheduleAppointment, SiteRes.images.material_update),
        EverydayTask(ClientGuides.addClient, SiteRes.images.material_person_add),
        EverydayTask(BusinessGuides.workHours, DesignSystem.images.material_schedule),
        EverydayTask(BusinessGuides.bookingLink, DesignSystem.images.material_link),
    )

    private val clientEverydayTasks = listOf(
        EverydayTask(ClientBookingGuides.bookVisit, SiteRes.images.material_event_available),
        EverydayTask(ClientBookingGuides.bookAgain, SiteRes.images.material_replay),
        EverydayTask(ClientBookingsGuides.checkBookings, SiteRes.images.material_event_note),
        EverydayTask(ClientBookingsGuides.withdrawRequest, SiteRes.images.material_undo),
    )

    fun chapters(audience: GuideAudience): List<GuideChapter> {
        return when (audience) {
            GuideAudience.BUSINESS -> business
            GuideAudience.CLIENTS -> clients
        }
    }

    fun everydayTasks(audience: GuideAudience): List<EverydayTask> {
        return when (audience) {
            GuideAudience.BUSINESS -> businessEverydayTasks
            GuideAudience.CLIENTS -> clientEverydayTasks
        }
    }

    fun findChapter(audience: GuideAudience, id: String): GuideChapter? {
        return chapters(audience).firstOrNull { it.id == id }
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
