package me.bookk.feature.business.presentation.screen.settings.state

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.schedule.ScheduleState

interface BusinessSettingsState {
    val appBar: AppBarState
    var logo: ImageDesc?
    var logoInitials: String
    var logoHint: StringDesc
    val changeLogo: ButtonState
    var isLogoPickerVisible: Boolean
    var onLogoPicked: (String) -> Unit
    val name: TextFieldState
    val description: TextFieldState
    val address: TextFieldState
    val location: TextFieldState
    val testLocation: ButtonState
    val phone: TextFieldState
    val telegram: TextFieldState
    val instagram: TextFieldState
    val viber: TextFieldState

    val schedule: ScheduleState

    val currency: SingleSelectFieldState<CurrencyUI>
    val clientDataRetentionMonths: TextFieldState

    val notifications: PresentationNotificationState
    val navigation: NavigationState<BusinessSettingsDestination>
}
