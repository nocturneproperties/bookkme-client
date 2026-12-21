package me.bookk.feature.clients.presentation.create

import dev.icerock.moko.resources.desc.desc
import library.validation.api.ValidateEmail
import library.validation.api.ValidateEmail.Result.Invalid.Format.isValid
import library.validation.api.ValidateName
import library.validation.api.ValidateName.Result.Invalid.Length.isValid
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.clients.resources.ClientsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.clients.domain.api.CreateClient
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.presentation.ClientsStateFactory
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class CreateClientViewModel(
    @InjectedParam private val businessId: Uuid,
    @InjectedParam private val searchText: String,
    private val createClient: CreateClient,
    private val validateName: ValidateName,
    private val validateEmail: ValidateEmail,
    stateFactory: ClientsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: CreateClientState = stateFactory.createClientState().setup()
    private val create: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_create.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.onSubmit() },
    )

    init {
        fillFromSearch(searchText.trim())
    }

    private fun fillFromSearch(text: String) {
        when {
            text.isEmpty() -> Unit
            text.isPhoneNumber() -> onPhoneChanged(text)
            else -> fillName(text)
        }
    }

    private fun fillName(text: String) {
        val name = text.substringBefore(' ')
        onNameChanged(name)
        onLastNameChanged(text.removePrefix(name).trim())
    }

    private fun String.isPhoneNumber(): Boolean {
        return any { it.isDigit() } && all { it.isDigit() || it in PHONE_SEPARATORS }
    }

    private fun onNameChanged(text: String) {
        uiState.name.text = text
        uiState.name.isValid = validateName(text).isValid
        invalidateButton()
    }

    private fun onLastNameChanged(text: String) {
        uiState.lastName.text = text
        invalidateButton()
    }

    private fun onPhoneChanged(text: String) {
        uiState.phone.text = text.filter { it.isDigit() || it == '+' }
        uiState.phone.isValid = text.isEmpty() || text.length > 4
        invalidateButton()
    }

    private fun onEmailChanged(text: String) {
        uiState.email.text = text
        uiState.email.clearError()
        uiState.email.isValid = text.isEmpty() || validateEmail(text).isValid
        invalidateButton()
    }

    private fun onTelegramChanged(text: String) {
        uiState.telegram.text = text
        invalidateButton()
    }

    private fun onSubmit() {
        val client = Client.Detached(
            id = Uuid.random(),
            name = uiState.name.text,
            lastName = uiState.lastName.text,
            phone = uiState.phone.text,
            email = uiState.email.text,
            businessId = businessId,
            telegramUsername = uiState.telegram.text,
        )
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { create.startLoading() },
            call = { createClient(client) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.navigation.push(CreateClientDestination.Details(it.id, it.fullName))
            },
            onError = {
                when (it) {
                    is CreateClient.Error.EmailTaken -> {
                        uiState.email.showError(ClientsRes.strings.clients_email_taken_error.desc())
                    }

                    is CreateClient.Error.ClientsLimitReached -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                ClientsRes.strings.clients_create_limit_reached_error.desc(),
                            ),
                        )
                    }

                    else -> {
                        uiState.notifications.add(errorMapper.mapToNotification(it))
                    }
                }
            },
            onTerminate = { create.stopLoading(enable = isFormValid()) },
        )
    }

    private fun invalidateButton() {
        create.isEnabled = isFormValid()
    }

    private fun isFormValid(): Boolean {
        return uiState.name.isValid &&
            uiState.phone.isValid &&
            uiState.email.isValid &&
            hasContact()
    }

    private fun hasContact(): Boolean {
        return listOf(uiState.phone, uiState.email, uiState.telegram).any { it.text.isNotBlank() }
    }

    private fun CreateClientState.setup(): CreateClientState {
        appBar.size = TopBarSize.SMALL
        appBar.title = ClientsRes.strings.clients_create_title.desc()
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(CreateClientDestination.Back)
        }
        name.isValid = false
        name.label = ClientsRes.strings.clients_create_name.desc()
        name.placeholder = ClientsRes.strings.clients_create_name_placeholder.desc()
        name.inputType = InputType.TEXT
        name.onTextChanged = weakVMClosure { vm, text -> vm.onNameChanged(text) }
        lastName.isValid = true
        lastName.label = ClientsRes.strings.clients_create_last_name.desc()
        lastName.placeholder = ClientsRes.strings.clients_optional_placeholder.desc()
        lastName.inputType = InputType.TEXT
        lastName.onTextChanged = weakVMClosure { vm, text -> vm.onLastNameChanged(text) }
        phone.isValid = true
        phone.label = ClientsRes.strings.clients_create_phone.desc()
        phone.placeholder = ClientsRes.strings.clients_optional_placeholder.desc()
        phone.inputType = InputType.PHONE
        phone.onTextChanged = weakVMClosure { vm, text -> vm.onPhoneChanged(text) }
        email.isValid = true
        email.label = ClientsRes.strings.clients_create_email.desc()
        email.placeholder = ClientsRes.strings.clients_optional_placeholder.desc()
        email.inputType = InputType.EMAIL
        email.onTextChanged = weakVMClosure { vm, text -> vm.onEmailChanged(text) }
        contactFooter = ClientsRes.strings.clients_contact_footer.desc()
        telegram.isValid = true
        telegram.label = ClientsRes.strings.clients_details_telegram.desc()
        telegram.placeholder = ClientsRes.strings.clients_edit_telegram_placeholder.desc()
        telegram.inputType = InputType.ASCII
        telegram.onTextChanged = weakVMClosure { vm, text -> vm.onTelegramChanged(text) }

        return this
    }

    private companion object {
        const val PHONE_SEPARATORS = "+ -()"
    }
}
