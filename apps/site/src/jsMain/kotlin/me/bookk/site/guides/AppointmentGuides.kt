package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object AppointmentGuides {
    val checkCalendar = Guide(
        slug = GuideSlugs.CHECK_CALENDAR,
        title = SiteRes.strings.site_guide_check_calendar_title.desc(),
        summary = SiteRes.strings.site_guide_check_calendar_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_check_calendar_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_check_calendar_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_check_calendar_where_screen.desc(),
                GuideScreen.Screenshot("appointments-bar"),
                note = SiteRes.strings.site_guide_check_calendar_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_check_calendar_step_1.desc(),
                GuideScreen.Screenshot("calendar-day"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_check_calendar_step_2.desc(),
                GuideScreen.Screenshot("calendar-swipe"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_check_calendar_step_3.desc(),
                GuideScreen.Screenshot("calendar-pick-date"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_check_calendar_step_4.desc(),
                GuideScreen.Screenshot("appointments-row"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_check_calendar_tip_2.desc(),
            SiteRes.strings.site_guide_check_calendar_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_check_calendar_problem_permission.desc(),
                SiteRes.strings.site_guide_check_calendar_problem_permission_fix.desc(),
            ),
        ),
    )

    val createAppointment = Guide(
        slug = GuideSlugs.CREATE_APPOINTMENT,
        title = SiteRes.strings.site_guide_create_appointment_title.desc(),
        summary = SiteRes.strings.site_guide_create_appointment_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_create_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING, GuideSlugs.ADD_CLIENT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_create_appointment_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_appointment_where_screen.desc(),
                GuideScreen.Screenshot("appointments-new"),
                note = SiteRes.strings.site_guide_create_appointment_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_appointment_step_1.desc(),
                GuideScreen.Screenshot("create-client"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_appointment_step_2.desc(),
                GuideScreen.Screenshot("create-services"),
                note = SiteRes.strings.site_guide_create_appointment_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_appointment_step_3.desc(),
                GuideScreen.Screenshot("create-date-time"),
                note = SiteRes.strings.site_guide_create_appointment_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_appointment_step_4.desc(),
                GuideScreen.Screenshot("create-note"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_appointment_step_5.desc(),
                GuideScreen.Screenshot("create-submit"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_create_appointment_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_create_appointment_problem_overlap.desc(),
                SiteRes.strings.site_guide_create_appointment_problem_overlap_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_create_appointment_problem_forbidden.desc(),
                SiteRes.strings.site_guide_create_appointment_problem_forbidden_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_create_appointment_problem_prices.desc(),
                SiteRes.strings.site_guide_create_appointment_problem_prices_fix.desc(),
            ),
        ),
    )

    val answerBookingRequests = Guide(
        slug = GuideSlugs.ANSWER_BOOKING_REQUESTS,
        title = SiteRes.strings.site_guide_answer_booking_requests_title.desc(),
        summary = SiteRes.strings.site_guide_answer_booking_requests_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_answer_booking_requests_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_answer_booking_requests_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_answer_booking_requests_where_screen.desc(),
                GuideScreen.Screenshot("appointments-requests"),
                note = SiteRes.strings.site_guide_answer_booking_requests_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_answer_booking_requests_step_1.desc(),
                GuideScreen.Screenshot("request-card"),
                note = SiteRes.strings.site_guide_answer_booking_requests_tip_4.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_answer_booking_requests_step_2.desc(),
                GuideScreen.Screenshot("requests-approve"),
                note = SiteRes.strings.site_guide_answer_booking_requests_tip_5.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_answer_booking_requests_step_3.desc(),
                GuideScreen.Screenshot("requests-decline"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_answer_booking_requests_step_4.desc(),
                GuideScreen.Screenshot("requests-blocked"),
                note = SiteRes.strings.site_guide_answer_booking_requests_step_4_note.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_answer_booking_requests_tip_2.desc(),
            SiteRes.strings.site_guide_answer_booking_requests_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_answer_booking_requests_problem_overlap.desc(),
                SiteRes.strings.site_guide_answer_booking_requests_problem_overlap_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_answer_booking_requests_problem_forbidden.desc(),
                SiteRes.strings.site_guide_answer_booking_requests_problem_forbidden_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_answer_booking_requests_problem_hours.desc(),
                SiteRes.strings.site_guide_answer_booking_requests_problem_hours_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_answer_booking_requests_problem_past.desc(),
                SiteRes.strings.site_guide_answer_booking_requests_problem_past_fix.desc(),
            ),
        ),
    )

    val changeBookingRequest = Guide(
        slug = GuideSlugs.CHANGE_BOOKING_REQUEST,
        title = SiteRes.strings.site_guide_change_booking_request_title.desc(),
        summary = SiteRes.strings.site_guide_change_booking_request_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_change_booking_request_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.ANSWER_BOOKING_REQUESTS),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_change_booking_request_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_change_booking_request_where_screen.desc(),
                GuideScreen.Screenshot("appointments-requests"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_change_booking_request_where_card.desc(),
                GuideScreen.Screenshot("request-card"),
                note = SiteRes.strings.site_guide_change_booking_request_where_note.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_change_booking_request_step_1.desc(),
                GuideScreen.Screenshot("request-services"),
                note = SiteRes.strings.site_guide_change_booking_request_step_1_note.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_change_booking_request_step_2.desc(),
                GuideScreen.Screenshot("request-details"),
                note = SiteRes.strings.site_guide_change_booking_request_step_2_note.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_change_booking_request_step_3.desc(),
                GuideScreen.Screenshot("request-approve"),
                note = SiteRes.strings.site_guide_change_booking_request_step_3_note.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_change_booking_request_tip_1.desc(),
            SiteRes.strings.site_guide_change_booking_request_tip_2.desc(),
            SiteRes.strings.site_guide_change_booking_request_tip_3.desc(),
            SiteRes.strings.site_guide_change_booking_request_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_change_booking_request_problem_blocked.desc(),
                SiteRes.strings.site_guide_change_booking_request_problem_blocked_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_change_booking_request_problem_taken.desc(),
                SiteRes.strings.site_guide_change_booking_request_problem_taken_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_change_booking_request_problem_hours.desc(),
                SiteRes.strings.site_guide_change_booking_request_problem_hours_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_change_booking_request_problem_leaving.desc(),
                SiteRes.strings.site_guide_change_booking_request_problem_leaving_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_change_booking_request_problem_handled.desc(),
                SiteRes.strings.site_guide_change_booking_request_problem_handled_fix.desc(),
            ),
        ),
    )

    val rescheduleAppointment = Guide(
        slug = GuideSlugs.RESCHEDULE_APPOINTMENT,
        title = SiteRes.strings.site_guide_reschedule_appointment_title.desc(),
        summary = SiteRes.strings.site_guide_reschedule_appointment_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_reschedule_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_reschedule_appointment_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_reschedule_appointment_where_list.desc(),
                GuideScreen.Screenshot("appointments-row"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_reschedule_appointment_where_details.desc(),
                GuideScreen.Screenshot("appointment-reschedule"),
                note = SiteRes.strings.site_guide_reschedule_appointment_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_reschedule_appointment_step_1.desc(),
                GuideScreen.Screenshot("reschedule-date"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_reschedule_appointment_step_2.desc(),
                GuideScreen.Screenshot("reschedule-time"),
                note = SiteRes.strings.site_guide_reschedule_appointment_tip_2.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_reschedule_appointment_tip_1.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_reschedule_appointment_problem_overlap.desc(),
                SiteRes.strings.site_guide_reschedule_appointment_problem_overlap_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_reschedule_appointment_problem_forbidden.desc(),
                SiteRes.strings.site_guide_reschedule_appointment_problem_forbidden_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_reschedule_appointment_problem_employee.desc(),
                SiteRes.strings.site_guide_reschedule_appointment_problem_employee_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_reschedule_appointment_problem_past.desc(),
                SiteRes.strings.site_guide_reschedule_appointment_problem_past_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_reschedule_appointment_problem_changed.desc(),
                SiteRes.strings.site_guide_reschedule_appointment_problem_changed_fix.desc(),
            ),
        ),
    )

    val editAppointment = Guide(
        slug = GuideSlugs.EDIT_APPOINTMENT,
        title = SiteRes.strings.site_guide_edit_appointment_title.desc(),
        summary = SiteRes.strings.site_guide_edit_appointment_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_edit_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_reschedule_appointment_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_appointment_where_list.desc(),
                GuideScreen.Screenshot("appointments-row"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_appointment_where_details.desc(),
                GuideScreen.Screenshot("appointment-edit"),
                note = SiteRes.strings.site_guide_edit_appointment_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_appointment_step_1.desc(),
                GuideScreen.Screenshot("edit-services"),
                note = SiteRes.strings.site_guide_edit_appointment_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_appointment_step_2.desc(),
                GuideScreen.Screenshot("edit-details"),
                note = SiteRes.strings.site_guide_edit_appointment_tip_4.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_appointment_step_3.desc(),
                GuideScreen.Screenshot("edit-save"),
                note = SiteRes.strings.site_guide_edit_appointment_tip_2.desc(),
            ),
        ),
        goodToKnow = emptyList(),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_edit_appointment_problem_overlap.desc(),
                SiteRes.strings.site_guide_edit_appointment_problem_overlap_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_appointment_problem_forbidden.desc(),
                SiteRes.strings.site_guide_edit_appointment_problem_forbidden_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_appointment_problem_employee.desc(),
                SiteRes.strings.site_guide_edit_appointment_problem_employee_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_appointment_problem_past.desc(),
                SiteRes.strings.site_guide_edit_appointment_problem_past_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_appointment_problem_suspended.desc(),
                SiteRes.strings.site_guide_edit_appointment_problem_suspended_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_appointment_problem_services.desc(),
                SiteRes.strings.site_guide_edit_appointment_problem_services_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_appointment_problem_closed.desc(),
                SiteRes.strings.site_guide_edit_appointment_problem_closed_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_appointment_problem_changed.desc(),
                SiteRes.strings.site_guide_edit_appointment_problem_changed_fix.desc(),
            ),
        ),
    )

    val cancelAppointment = Guide(
        slug = GuideSlugs.CANCEL_APPOINTMENT,
        title = SiteRes.strings.site_guide_cancel_appointment_title.desc(),
        summary = SiteRes.strings.site_guide_cancel_appointment_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_cancel_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_cancel_appointment_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_cancel_appointment_where_list.desc(),
                GuideScreen.Screenshot("appointments-row"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_cancel_appointment_where_details.desc(),
                GuideScreen.Screenshot("appointment-edit"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_cancel_appointment_where_edit.desc(),
                GuideScreen.Screenshot("edit-appointment-cancel"),
                note = SiteRes.strings.site_guide_cancel_appointment_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_cancel_appointment_step_1.desc(),
                GuideScreen.Screenshot("cancel-reason"),
                note = SiteRes.strings.site_guide_cancel_appointment_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_cancel_appointment_step_2.desc(),
                GuideScreen.Screenshot("cancel-confirm"),
                note = SiteRes.strings.site_guide_cancel_appointment_tip_4.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_cancel_appointment_tip_1.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_cancel_appointment_problem_closed.desc(),
                SiteRes.strings.site_guide_cancel_appointment_problem_closed_fix.desc(),
            ),
        ),
    )

    val completeAppointment = Guide(
        slug = GuideSlugs.COMPLETE_APPOINTMENT,
        title = SiteRes.strings.site_guide_complete_appointment_title.desc(),
        summary = SiteRes.strings.site_guide_complete_appointment_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_complete_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_complete_appointment_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_complete_appointment_where_list.desc(),
                GuideScreen.Screenshot("appointments-row"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_complete_appointment_where_details.desc(),
                GuideScreen.Screenshot("appointment-complete"),
                note = SiteRes.strings.site_guide_complete_appointment_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_complete_appointment_step_1.desc(),
                GuideScreen.Screenshot("complete-services"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_complete_appointment_step_2.desc(),
                GuideScreen.Screenshot("complete-price"),
                note = SiteRes.strings.site_guide_complete_appointment_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_complete_appointment_step_3.desc(),
                GuideScreen.Screenshot("complete-note"),
                note = SiteRes.strings.site_guide_complete_appointment_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_complete_appointment_step_4.desc(),
                GuideScreen.Screenshot("complete-submit"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_complete_appointment_tip_3.desc(),
            SiteRes.strings.site_guide_complete_appointment_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_complete_appointment_problem_price.desc(),
                SiteRes.strings.site_guide_complete_appointment_problem_price_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_complete_appointment_problem_note.desc(),
                SiteRes.strings.site_guide_complete_appointment_problem_note_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_complete_appointment_problem_service.desc(),
                SiteRes.strings.site_guide_complete_appointment_problem_service_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_complete_appointment_problem_not_started.desc(),
                SiteRes.strings.site_guide_complete_appointment_problem_not_started_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_complete_appointment_problem_closed.desc(),
                SiteRes.strings.site_guide_complete_appointment_problem_closed_fix.desc(),
            ),
        ),
    )

    val markNoShow = Guide(
        slug = GuideSlugs.MARK_NO_SHOW,
        title = SiteRes.strings.site_guide_mark_no_show_title.desc(),
        summary = SiteRes.strings.site_guide_mark_no_show_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_mark_no_show_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_mark_no_show_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_mark_no_show_where_list.desc(),
                GuideScreen.Screenshot("appointments-row"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_mark_no_show_where_details.desc(),
                GuideScreen.Screenshot("appointment-no-show"),
                note = SiteRes.strings.site_guide_mark_no_show_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_mark_no_show_step_1.desc(),
                GuideScreen.Screenshot("no-show-confirm"),
                note = SiteRes.strings.site_guide_mark_no_show_tip_1.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_mark_no_show_tip_2.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_mark_no_show_problem_not_started.desc(),
                SiteRes.strings.site_guide_mark_no_show_problem_not_started_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_mark_no_show_problem_closed.desc(),
                SiteRes.strings.site_guide_mark_no_show_problem_closed_fix.desc(),
            ),
        ),
    )

    val browseHistory = Guide(
        slug = GuideSlugs.BROWSE_HISTORY,
        title = SiteRes.strings.site_guide_browse_history_title.desc(),
        summary = SiteRes.strings.site_guide_browse_history_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_browse_history_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_browse_history_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_browse_history_where_screen.desc(),
                GuideScreen.Screenshot("appointments-history"),
                note = SiteRes.strings.site_guide_browse_history_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_browse_history_step_1.desc(),
                GuideScreen.Screenshot("history-search"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_browse_history_step_2.desc(),
                GuideScreen.Screenshot("history-status"),
                note = SiteRes.strings.site_guide_browse_history_tip_4.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_browse_history_step_3.desc(),
                GuideScreen.Screenshot("history-clear"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_browse_history_step_4.desc(),
                GuideScreen.Screenshot("history-open"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_browse_history_tip_1.desc(),
            SiteRes.strings.site_guide_browse_history_tip_3.desc(),
            SiteRes.strings.site_guide_browse_history_tip_5.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_browse_history_problem_filtered.desc(),
                SiteRes.strings.site_guide_browse_history_problem_filtered_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_browse_history_problem_empty.desc(),
                SiteRes.strings.site_guide_browse_history_problem_empty_fix.desc(),
            ),
        ),
    )

    val setBookingRules = Guide(
        slug = GuideSlugs.SET_BOOKING_RULES,
        title = SiteRes.strings.site_guide_booking_rules_title.desc(),
        summary = SiteRes.strings.site_guide_booking_rules_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_booking_rules_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_where_screen.desc(),
                GuideScreen.Screenshot("appointments-settings"),
                note = SiteRes.strings.site_guide_booking_rules_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_1.desc(),
                GuideScreen.Screenshot("rules-auto-approve"),
                note = SiteRes.strings.site_guide_booking_rules_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_limit.desc(),
                GuideScreen.Screenshot("rules-window"),
                note = SiteRes.strings.site_guide_booking_rules_tip_limit.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_notice.desc(),
                GuideScreen.Screenshot("rules-notice"),
                note = SiteRes.strings.site_guide_booking_rules_tip_notice.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_pause.desc(),
                GuideScreen.Screenshot("rules-pause"),
                note = SiteRes.strings.site_guide_booking_rules_tip_pause.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_4.desc(),
                GuideScreen.Screenshot("rules-note"),
                note = SiteRes.strings.site_guide_booking_rules_tip_5.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_3.desc(),
                GuideScreen.Screenshot("rules-buffer"),
                note = SiteRes.strings.site_guide_booking_rules_tip_4.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_2.desc(),
                GuideScreen.Screenshot("rules-auto-complete"),
                note = SiteRes.strings.site_guide_booking_rules_tip_3.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_reminders.desc(),
                GuideScreen.Screenshot("rules-reminders"),
                note = SiteRes.strings.site_guide_booking_rules_tip_reminders.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_rules_step_5.desc(),
                GuideScreen.Screenshot("rules-save"),
                note = SiteRes.strings.site_guide_booking_rules_tip_6.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_booking_rules_tip_resume.desc(),
        ),
        problems = emptyList(),
    )
}
