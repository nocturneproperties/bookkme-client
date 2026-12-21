package me.bookk.feature.settings.presentation.editprofile

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import library.validation.api.ValidateName
import library.validation.api.ValidateName.Result.Invalid.Length.isValid
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.resources.asPhone
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.validate
import me.bookk.feature.settings.domain.api.EditProfile
import me.bookk.feature.settings.domain.api.GetSettings
import me.bookk.feature.settings.domain.api.entity.SettingsProfile
import me.bookk.feature.settings.presentation.SettingsStateFactory

class EditProfileViewModel(
    private val getSettings: GetSettings,
    private val editProfile: EditProfile,
    private val validateName: ValidateName,
    private val audience: ProfileAudience,
    settingsStateFactory: SettingsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: EditProfileState = settingsStateFactory.createEditProfileState().setup()
    private val save: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_save.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.onConfirmButtonClick() },
    )

    private var savedName: String? = null
    private var savedPhone = ""

    private fun EditProfileState.setup() = apply {
        appBar.title = SettingsRes.strings.settings_edit_profile_title.desc()
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(EditProfileNavigationDestination.Back)
        }
        name.label = SettingsRes.strings.settings_edit_profile_full_name.desc()
        name.onTextChanged = weakVMClosure { vm, text -> vm.onNameTextChanged(text) }
        setupPhone()
        setupEmail()
    }

    private fun EditProfileState.setupPhone() {
        phone.label = SettingsRes.strings.settings_edit_profile_phone.desc()
        phone.inputType = InputType.PHONE
        phone.showPhoneHint()
        phone.onTextChanged = weakVMClosure { vm, text -> vm.onPhoneTextChanged(text) }
    }

    private fun EditProfileState.setupEmail() {
        email.label = SettingsRes.strings.settings_profile_email.desc()
        email.inputType = InputType.EMAIL
        email.readOnly = true
        email.supportingTextRes = SettingsRes.strings.settings_edit_profile_email_hint.desc()
        changeEmail.text = SettingsRes.strings.settings_edit_profile_change_email.desc()
        changeEmail.onClick = weakVMClosure {
            it.uiState.navigation.push(EditProfileNavigationDestination.ChangeEmail)
        }
    }

    override fun onViewPresented() {
        loadCurrentUserProfile()
    }

    private fun loadCurrentUserProfile() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getSettings() },
            onComplete = { renderProfile(it.profile) },
            onError = { uiState.notification.add(errorMapper.mapToNotification(it)) },
        )
    }

    private fun renderProfile(profile: SettingsProfile) {
        uiState.email.text = profile.email
        if (savedName != null) return
        val name = FullName.join(profile.firstName, profile.lastName)
        savedName = name
        savedPhone = profile.phone
        uiState.phone.text = profile.phone
        onNameTextChanged(name)
    }

    fun onNameTextChanged(text: String) {
        if (savedName == null) return
        uiState.name.text = text
        uiState.name.clearError()
        updateConfirmButton()
    }

    fun onPhoneTextChanged(text: String) {
        if (savedName == null) return
        uiState.phone.text = text.asPhone()
        uiState.phone.showPhoneHint()
        updateConfirmButton()
    }

    private fun TextFieldState.showPhoneHint() {
        clearError()
        supportingTextRes = audience.phoneHint.desc()
    }

    private fun onConfirmButtonClick() {
        val name = FullName.parse(uiState.name.text)
        if (!validate(name)) {
            updateConfirmButton()
            return
        }
        val text = uiState.name.text
        val phone = uiState.phone.text
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { save.startLoading() },
            call = {
                editProfile(firstName = name.firstName, lastName = name.lastName, phone = phone)
            },
            onComplete = {
                uiState.notification.add(PresentationNotification.SuccessHaptic)
                savedName = text
                savedPhone = phone
                uiState.navigation.push(EditProfileNavigationDestination.Back)
            },
            onError = ::onSaveError,
            onTerminate = {
                save.isLoading = false
                updateConfirmButton()
            },
        )
    }

    private fun validate(name: FullName): Boolean {
        return uiState.name.validate(
            SettingsRes.strings.settings_edit_profile_name_error.desc()
                .takeIf { !validateName(name.firstName).isValid },
        )
    }

    private fun onSaveError(error: Throwable) {
        when (error) {
            is EditProfile.Error.ContactAlreadyTaken -> {
                uiState.phone.showError(
                    SettingsRes.strings.settings_edit_profile_phone_taken_error.desc(),
                )
            }

            is EditProfile.Error.EmailChangeRequiresVerification -> {
                showErrorMessage(
                    SettingsRes.strings
                        .settings_edit_profile_email_verification_required_error.desc(),
                )
            }

            else -> {
                uiState.notification.add(error.notification())
            }
        }
    }

    private fun showErrorMessage(text: StringDesc) {
        uiState.notification.add(
            PresentationNotification.GlobalMessage(
                text = text,
                state = PresentationNotification.GlobalMessage.State.ERROR,
            ),
        )
    }

    private fun updateConfirmButton() {
        val isChanged = savedName != uiState.name.text || savedPhone != uiState.phone.text
        save.isEnabled =
            isChanged && uiState.name.isValid && uiState.phone.isValid
    }
}
