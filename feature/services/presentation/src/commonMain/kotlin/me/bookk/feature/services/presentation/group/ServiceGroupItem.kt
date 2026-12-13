package me.bookk.feature.services.presentation.group

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup

data class ServiceGroupItem(
    val id: String,
    val name: String,
    val serviceCount: StringDesc,
    val onItemClick: () -> Unit,
    val onRenameClick: (() -> Unit)?,
    val onDeleteClick: (() -> Unit)?,
)

internal fun ServiceGroup.item(
    serviceCount: Int,
    onItemClick: () -> Unit,
    onRenameClick: (() -> Unit)?,
    onDeleteClick: (() -> Unit)?,
): ServiceGroupItem {
    return ServiceGroupItem(
        id = id.toString(),
        name = name,
        serviceCount = serviceCountText(serviceCount),
        onItemClick = onItemClick,
        onRenameClick = onRenameClick,
        onDeleteClick = onDeleteClick,
    )
}

private fun serviceCountText(serviceCount: Int): StringDesc {
    if (serviceCount == 0) return ServicesRes.strings.services_group_no_services.desc()

    return ServicesRes.strings.services_group_services_count.format(serviceCount)
}
