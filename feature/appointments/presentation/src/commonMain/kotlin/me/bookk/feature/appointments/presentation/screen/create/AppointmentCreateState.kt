package me.bookk.feature.appointments.presentation.screen.create

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.DatePickerFieldState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PickerGroup
import me.bookk.designsystem.uistate.PickerPresentation
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.QuantitySelectPickerState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.TimePickerFieldState
import me.bookk.designsystem.uistate.keepPicked
import me.bookk.feature.appointments.domain.api.entity.AppointmentOptions
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import kotlin.uuid.Uuid

interface AppointmentCreateState {
    val appBar: AppBarState

    val clientField: TextFieldState
    var isClientPickerVisible: Boolean
    var onClientFieldClick: () -> Unit
    var onClientPicked: (Uuid) -> Unit
    val servicePicker: QuantitySelectPickerState<ServicePickerPresentation>
    var onServicesPicked: (List<Uuid>) -> Unit
    var subtotalLabel: StringDesc
    var subtotalPrice: String
    val datePicker: DatePickerFieldState
    val timePicker: TimePickerFieldState
    val note: TextFieldState

    val create: ButtonState

    val notifications: PresentationNotificationState
    val navigation: NavigationState<AppointmentCreateDestination>
}

data class ServicePickerPresentation(
    override val pickerItemId: String,
    override val displayName: StringDesc,
    val duration: StringDesc,
    val price: String,
    val item: ServiceSnapshot,
    override val group: PickerGroup? = null,
) : PickerPresentation() {

    constructor(service: ServiceSnapshot, groupName: String? = null) : this(
        pickerItemId = service.id.toString(),
        displayName = service.name.desc(),
        duration = service.duration.toString().desc(),
        price = service.price.toString(),
        item = service,
        group = groupName?.let { PickerGroup(service.groupId.toString(), it.desc()) },
    )

    companion object {
        fun stub() = ServicePickerPresentation(
            pickerItemId = "test" + Uuid.random().toString(),
            displayName = "Haircut".desc(),
            duration = "30 min".desc(),
            price = "$20",
            item = ServiceSnapshot.stub(),
        )
    }
}

fun QuantitySelectPickerState<ServicePickerPresentation>.pickedServiceIds(): List<Uuid> {
    return selectedItems.map { it.item.item.id }
}

internal fun QuantitySelectPickerState<ServicePickerPresentation>.keepPickedServices(
    serviceIds: List<Uuid>,
) {
    val optionsById = options.associateBy { it.item.id }
    keepPicked(serviceIds.mapNotNull { optionsById[it] })
}

internal fun AppointmentOptions.servicePickerOptions(): List<ServicePickerPresentation> {
    return services.map { ServicePickerPresentation(it, groupNames[it.groupId]) }
}
