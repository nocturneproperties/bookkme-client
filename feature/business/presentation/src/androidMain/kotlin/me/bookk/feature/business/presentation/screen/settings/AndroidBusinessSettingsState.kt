package me.bookk.feature.business.presentation.screen.settings

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidSingleSelectFieldState
import me.bookk.designsystem.uistate.AndroidTextFieldState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.schedule.AndroidScheduleState
import me.bookk.designsystem.uistate.schedule.ScheduleState
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsDestination
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsState
import me.bookk.feature.business.presentation.screen.settings.state.CurrencyUI

@Stable
internal class AndroidBusinessSettingsState : BusinessSettingsState {
    override val appBar: AppBarState = AndroidAppBarState()
    override var logo: ImageDesc? by mutableStateOf(null)
    override var logoInitials: String by mutableStateOf("")
    override var logoHint: StringDesc by mutableStateOf("".desc())
    override val changeLogo: ButtonState = AndroidButtonState()
    override var isLogoPickerVisible: Boolean by mutableStateOf(false)
    override var onLogoPicked: (String) -> Unit = {}
    override val name: TextFieldState = AndroidTextFieldState()
    override val description: TextFieldState = AndroidTextFieldState()
    override val address: TextFieldState = AndroidTextFieldState()
    override val location: TextFieldState = AndroidTextFieldState()
    override val testLocation: ButtonState = AndroidButtonState()
    override val phone: TextFieldState = AndroidTextFieldState()
    override val telegram: TextFieldState = AndroidTextFieldState()
    override val instagram: TextFieldState = AndroidTextFieldState()
    override val viber: TextFieldState = AndroidTextFieldState()
    override val schedule: ScheduleState = AndroidScheduleState()
    override val currency: SingleSelectFieldState<CurrencyUI> = AndroidSingleSelectFieldState()
    override val clientDataRetentionMonths: TextFieldState = AndroidTextFieldState()
    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override val navigation: NavigationState<BusinessSettingsDestination> = AndroidNavigationState()
}
