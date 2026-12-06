package me.bookk.feature.services.presentation.service

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.PickerPresentation
import me.bookk.feature.services.domain.api.service.entity.ServiceEmployee

data class ServiceEmployeeOption(
    val domain: ServiceEmployee,
) : PickerPresentation() {
    override val pickerItemId: String = domain.id.toString()
    override val displayName: StringDesc = domain.fullName.desc()
    val label: StringDesc? = domain.label?.desc()
}
