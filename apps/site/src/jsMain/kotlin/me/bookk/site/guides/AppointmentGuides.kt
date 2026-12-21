package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

object AppointmentGuides {
    val checkCalendar = Guide(
        slug = GuideSlugs.CHECK_CALENDAR,
        title = SiteRes.strings.site_guide_check_calendar_title.desc(),
        summary = SiteRes.strings.site_guide_check_calendar_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_check_calendar_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointments.desc(),
                    startControls = listOf(
                        ScreenControl.Label(SiteRes.strings.site_guides_control_requests.desc()),
                    ),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_date_range),
                        ScreenControl.Icon(DesignSystem.images.material_add),
                    ),
                    instruction = SiteRes.strings.site_guide_check_calendar_where_screen.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_check_calendar_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING),
        steps = listOf(
            SiteRes.strings.site_guide_check_calendar_step_1.desc(),
            SiteRes.strings.site_guide_check_calendar_step_2.desc(),
            SiteRes.strings.site_guide_check_calendar_step_3.desc(),
            SiteRes.strings.site_guide_check_calendar_step_4.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_check_calendar_tip_1.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_create_appointment_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointments.desc(),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_date_range),
                        ScreenControl.Icon(DesignSystem.images.material_add, isTapped = true),
                    ),
                    instruction = SiteRes.strings.site_guide_create_appointment_where_screen.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_create_appointment_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_create_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING, GuideSlugs.ADD_CLIENT),
        steps = listOf(
            SiteRes.strings.site_guide_create_appointment_step_1.desc(),
            SiteRes.strings.site_guide_create_appointment_step_2.desc(),
            SiteRes.strings.site_guide_create_appointment_step_3.desc(),
            SiteRes.strings.site_guide_create_appointment_step_4.desc(),
            SiteRes.strings.site_guide_create_appointment_step_5.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_create_appointment_tip_1.desc(),
            SiteRes.strings.site_guide_create_appointment_tip_2.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_answer_booking_requests_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointments.desc(),
                    startControls = listOf(
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_requests.desc(),
                            isTapped = true,
                        ),
                    ),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_date_range),
                        ScreenControl.Icon(DesignSystem.images.material_add),
                    ),
                    instruction =
                    SiteRes.strings.site_guide_answer_booking_requests_where_screen.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_answer_booking_requests_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING),
        steps = listOf(
            SiteRes.strings.site_guide_answer_booking_requests_step_1.desc(),
            SiteRes.strings.site_guide_answer_booking_requests_step_2.desc(),
            SiteRes.strings.site_guide_answer_booking_requests_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_answer_booking_requests_tip_1.desc(),
            SiteRes.strings.site_guide_answer_booking_requests_tip_2.desc(),
            SiteRes.strings.site_guide_answer_booking_requests_tip_3.desc(),
            SiteRes.strings.site_guide_answer_booking_requests_tip_4.desc(),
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

    val rescheduleAppointment = Guide(
        slug = GuideSlugs.RESCHEDULE_APPOINTMENT,
        title = SiteRes.strings.site_guide_reschedule_appointment_title.desc(),
        summary = SiteRes.strings.site_guide_reschedule_appointment_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_reschedule_appointment_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointments.desc(),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_date_range),
                        ScreenControl.Icon(DesignSystem.images.material_add),
                    ),
                    instruction =
                    SiteRes.strings.site_guide_reschedule_appointment_where_list.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointment.desc(),
                    contentControls = listOf(
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_reschedule.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction =
                    SiteRes.strings.site_guide_reschedule_appointment_where_details.desc(),
                ),
            ),
            hiddenControlNote =
            SiteRes.strings.site_guide_reschedule_appointment_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_reschedule_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            SiteRes.strings.site_guide_reschedule_appointment_step_1.desc(),
            SiteRes.strings.site_guide_reschedule_appointment_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_reschedule_appointment_tip_1.desc(),
            SiteRes.strings.site_guide_reschedule_appointment_tip_2.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_reschedule_appointment_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointments.desc(),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_date_range),
                        ScreenControl.Icon(DesignSystem.images.material_add),
                    ),
                    instruction = SiteRes.strings.site_guide_edit_appointment_where_list.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointment.desc(),
                    endControls = listOf(
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_edit.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction =
                    SiteRes.strings.site_guide_edit_appointment_where_details.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_edit_appointment_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_edit_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            SiteRes.strings.site_guide_edit_appointment_step_1.desc(),
            SiteRes.strings.site_guide_edit_appointment_step_2.desc(),
            SiteRes.strings.site_guide_edit_appointment_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_edit_appointment_tip_1.desc(),
            SiteRes.strings.site_guide_edit_appointment_tip_2.desc(),
            SiteRes.strings.site_guide_edit_appointment_tip_3.desc(),
            SiteRes.strings.site_guide_edit_appointment_tip_4.desc(),
        ),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_cancel_appointment_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointments.desc(),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_date_range),
                        ScreenControl.Icon(DesignSystem.images.material_add),
                    ),
                    instruction = SiteRes.strings.site_guide_cancel_appointment_where_list.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointment.desc(),
                    endControls = listOf(
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_edit.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction =
                    SiteRes.strings.site_guide_cancel_appointment_where_details.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_edit_appointment.desc(),
                    bottomControls = listOf(
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_cancel_appointment.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_cancel_appointment_where_edit.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_cancel_appointment_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_cancel_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            SiteRes.strings.site_guide_cancel_appointment_step_1.desc(),
            SiteRes.strings.site_guide_cancel_appointment_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_cancel_appointment_tip_1.desc(),
            SiteRes.strings.site_guide_cancel_appointment_tip_2.desc(),
            SiteRes.strings.site_guide_cancel_appointment_tip_3.desc(),
            SiteRes.strings.site_guide_cancel_appointment_tip_4.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_complete_appointment_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointments.desc(),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_date_range),
                        ScreenControl.Icon(DesignSystem.images.material_add),
                    ),
                    instruction =
                    SiteRes.strings.site_guide_complete_appointment_where_list.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointment.desc(),
                    bottomControls = listOf(
                        ScreenControl.Button(
                            SiteRes.strings.site_guides_control_complete.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction =
                    SiteRes.strings.site_guide_complete_appointment_where_details.desc(),
                ),
            ),
            hiddenControlNote =
            SiteRes.strings.site_guide_complete_appointment_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_complete_appointment_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            SiteRes.strings.site_guide_complete_appointment_step_1.desc(),
            SiteRes.strings.site_guide_complete_appointment_step_2.desc(),
            SiteRes.strings.site_guide_complete_appointment_step_3.desc(),
            SiteRes.strings.site_guide_complete_appointment_step_4.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_complete_appointment_tip_1.desc(),
            SiteRes.strings.site_guide_complete_appointment_tip_2.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_mark_no_show_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointments.desc(),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_date_range),
                        ScreenControl.Icon(DesignSystem.images.material_add),
                    ),
                    instruction = SiteRes.strings.site_guide_mark_no_show_where_list.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_appointment.desc(),
                    contentControls = listOf(
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_no_show.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_mark_no_show_where_details.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_mark_no_show_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_mark_no_show_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_APPOINTMENT),
        steps = listOf(
            SiteRes.strings.site_guide_mark_no_show_step_1.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_mark_no_show_tip_1.desc(),
            SiteRes.strings.site_guide_mark_no_show_tip_2.desc(),
            SiteRes.strings.site_guide_mark_no_show_tip_3.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_browse_history_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_business.desc(),
                    section = ScreenSection(
                        title = SiteRes.strings.site_guides_section_appointments.desc(),
                        rows = listOf(
                            ScreenRow(
                                DesignSystem.images.material_history,
                                SiteRes.strings.site_guides_row_history.desc(),
                                isTapped = true,
                            ),
                            ScreenRow(
                                DesignSystem.images.material_settings,
                                SiteRes.strings.site_guides_row_settings.desc(),
                            ),
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_browse_history_where_screen.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_browse_history_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_browse_history_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING),
        steps = listOf(
            SiteRes.strings.site_guide_browse_history_step_1.desc(),
            SiteRes.strings.site_guide_browse_history_step_2.desc(),
            SiteRes.strings.site_guide_browse_history_step_3.desc(),
            SiteRes.strings.site_guide_browse_history_step_4.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_browse_history_tip_1.desc(),
            SiteRes.strings.site_guide_browse_history_tip_2.desc(),
            SiteRes.strings.site_guide_browse_history_tip_3.desc(),
            SiteRes.strings.site_guide_browse_history_tip_4.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_booking_rules_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_business.desc(),
                    section = ScreenSection(
                        title = SiteRes.strings.site_guides_section_appointments.desc(),
                        rows = listOf(
                            ScreenRow(
                                DesignSystem.images.material_history,
                                SiteRes.strings.site_guides_row_history.desc(),
                            ),
                            ScreenRow(
                                DesignSystem.images.material_settings,
                                SiteRes.strings.site_guides_row_settings.desc(),
                                isTapped = true,
                            ),
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_booking_rules_where_screen.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_booking_rules_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_booking_rules_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.SET_UP_ONLINE_BOOKING),
        steps = listOf(
            SiteRes.strings.site_guide_booking_rules_step_1.desc(),
            SiteRes.strings.site_guide_booking_rules_step_2.desc(),
            SiteRes.strings.site_guide_booking_rules_step_pause.desc(),
            SiteRes.strings.site_guide_booking_rules_step_limit.desc(),
            SiteRes.strings.site_guide_booking_rules_step_3.desc(),
            SiteRes.strings.site_guide_booking_rules_step_reminders.desc(),
            SiteRes.strings.site_guide_booking_rules_step_4.desc(),
            SiteRes.strings.site_guide_booking_rules_step_5.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_booking_rules_tip_1.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_2.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_3.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_pause.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_resume.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_limit.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_4.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_reminders.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_5.desc(),
            SiteRes.strings.site_guide_booking_rules_tip_6.desc(),
        ),
        problems = emptyList(),
    )
}
