package me.bookk.site.guides

import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

enum class ClientSettingsRow(
    val icon: ImageResource,
    val text: StringResource,
) {
    NOTIFICATIONS(
        DesignSystem.images.material_notifications,
        SiteRes.strings.site_guides_row_notifications,
    ),
    PRIVACY(DesignSystem.images.material_shield, SiteRes.strings.site_guides_row_privacy),
    EXPORT_MY_DATA(
        DesignSystem.images.material_download,
        SiteRes.strings.site_guides_row_export_my_data,
    ),
    CONTACT_US(DesignSystem.images.material_email, SiteRes.strings.site_guides_row_contact_us),
    TERMS_OF_USE(
        DesignSystem.images.material_description,
        SiteRes.strings.site_guides_row_terms_of_use,
    ),
    PRIVACY_POLICY(
        DesignSystem.images.material_policy,
        SiteRes.strings.site_guides_row_privacy_policy,
    ),
    DELETE_ACCOUNT(
        DesignSystem.images.material_delete,
        SiteRes.strings.site_guides_row_delete_account,
    ),
    ;

    fun neighbourhood(): List<ClientSettingsRow> {
        return entries.neighbourhoodOf(ordinal)
    }
}

object ClientAppScreens {
    fun bookingLink(instruction: StringDesc, note: StringDesc? = null): GuideStep {
        val screen = GuideScreen.Sketch(
            title = SiteRes.strings.site_telegram_sample_business.desc(),
            section = ScreenSection(
                title = null,
                rows = listOf(
                    ScreenRow(
                        DesignSystem.images.material_link,
                        SiteRes.strings.site_guides_client_row_link_example.desc(),
                        isTapped = true,
                    ),
                ),
            ),
        )
        return GuideStep(instruction, screen, note)
    }

    fun homeSettings(): GuideStep {
        return GuideStep(
            SiteRes.strings.site_guides_client_where_settings.desc(),
            home(isSettingsTapped = true),
        )
    }

    fun homeUpcomingBooking(instruction: StringDesc, note: StringDesc? = null): GuideStep {
        val screen = home(
            section = ScreenSection(
                title = SiteRes.strings.site_guides_client_section_upcoming.desc(),
                rows = listOf(
                    ScreenRow(
                        SiteRes.images.material_event_available,
                        SiteRes.strings.site_guides_client_row_booking_example.desc(),
                        isTapped = true,
                    ),
                ),
            ),
        )
        return GuideStep(instruction, screen, note)
    }

    fun homeAllBookings(instruction: StringDesc): GuideStep {
        val screen = home(
            contentControls = listOf(
                ScreenControl.Label(
                    SiteRes.strings.site_guides_client_control_more.desc(),
                    isTapped = true,
                ),
            ),
        )
        return GuideStep(instruction, screen)
    }

    fun homeBookAgain(instruction: StringDesc, note: StringDesc? = null): GuideStep {
        val screen = home(
            section = ScreenSection(
                title = SiteRes.strings.site_guides_client_section_book_again.desc(),
                rows = listOf(
                    ScreenRow(
                        SiteRes.images.material_storefront,
                        SiteRes.strings.site_telegram_sample_business.desc(),
                        isTapped = true,
                    ),
                ),
            ),
        )
        return GuideStep(instruction, screen, note)
    }

    fun requestDetails(instruction: StringDesc, note: StringDesc? = null): GuideStep {
        val screen = GuideScreen.Sketch(
            title = SiteRes.strings.site_telegram_sample_business.desc(),
            titleAlignment = SketchAlignment.START,
            bottomControls = listOf(
                ScreenControl.Button(
                    SiteRes.strings.site_guides_client_control_withdraw.desc(),
                    isTapped = true,
                ),
            ),
        )
        return GuideStep(instruction, screen, note)
    }

    fun bookingProfileEmail(instruction: StringDesc, note: StringDesc? = null): GuideStep {
        val screen = GuideScreen.Sketch(
            title = SiteRes.strings.site_guides_client_screen_booking_profile.desc(),
            titleAlignment = SketchAlignment.START,
            contentControls = listOf(
                ScreenControl.Label(
                    SiteRes.strings.site_guides_client_control_change.desc(),
                    isTapped = true,
                ),
            ),
        )
        return GuideStep(instruction, screen, note)
    }

    fun settingsProfile(instruction: StringDesc): GuideStep {
        val screen = GuideScreen.Sketch(
            title = SiteRes.strings.site_guides_row_client_example_1.desc(),
            contentControls = listOf(
                ScreenControl.Label(
                    SiteRes.strings.site_guides_client_control_edit_booking_profile.desc(),
                    isTapped = true,
                ),
            ),
            contentAlignment = SketchAlignment.CENTER,
        )
        return GuideStep(instruction, screen)
    }

    fun settingsRow(tapped: ClientSettingsRow, instruction: StringDesc): GuideStep {
        val screen = GuideScreen.Sketch(
            title = SiteRes.strings.site_guides_row_client_example_1.desc(),
            section = ScreenSection(
                title = null,
                rows = tapped.neighbourhood().map {
                    ScreenRow(it.icon, it.text.desc(), isTapped = it == tapped)
                },
            ),
        )
        return GuideStep(instruction, screen)
    }

    private fun home(
        isSettingsTapped: Boolean = false,
        contentControls: List<ScreenControl> = emptyList(),
        section: ScreenSection? = null,
    ): GuideScreen {
        return GuideScreen.Sketch(
            title = SiteRes.strings.site_guides_client_screen_home.desc(),
            titleAlignment = SketchAlignment.START,
            endControls = listOf(
                ScreenControl.Icon(
                    DesignSystem.images.material_settings,
                    isTapped = isSettingsTapped,
                ),
            ),
            contentControls = contentControls,
            section = section,
        )
    }
}
