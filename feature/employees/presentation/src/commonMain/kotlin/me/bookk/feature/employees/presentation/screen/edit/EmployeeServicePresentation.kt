package me.bookk.feature.employees.presentation.screen.edit

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.uistate.PickerGroup
import me.bookk.designsystem.uistate.PickerPresentation
import me.bookk.designsystem.uistate.QuantitySelectPickerState
import me.bookk.designsystem.uistate.keepPicked
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.uuid.Uuid

data class EmployeeServicePresentation(
    override val pickerItemId: String,
    override val displayName: StringDesc,
    val duration: StringDesc,
    val price: String,
    val service: Service,
    override val group: PickerGroup?,
) : PickerPresentation() {

    constructor(service: Service) : this(
        pickerItemId = service.id.toString(),
        displayName = service.name.desc(),
        duration = service.duration.toStringDesc(),
        price = service.price.toString(),
        service = service,
        group = PickerGroup(service.group.id.toString(), service.group.name.desc()),
    )
}

fun QuantitySelectPickerState<EmployeeServicePresentation>.pickedServiceIds(): List<Uuid> {
    return selectedItems.map { it.item.service.id }
}

internal fun QuantitySelectPickerState<EmployeeServicePresentation>.keepPickedServices(
    serviceIds: List<Uuid>,
) {
    val optionsById = options.associateBy { it.service.id }
    keepPicked(serviceIds.mapNotNull { optionsById[it] })
}
